package com.example.data

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.model.CpuBenchmarkResult
import com.example.model.MemoryBenchmarkResult
import com.example.model.StorageBenchmarkResult
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import kotlin.math.PI
import kotlin.math.sin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext

class SystemTestRunner(private val context: Context) {

  suspend fun runCpuBenchmark(): CpuBenchmarkResult =
    withContext(Dispatchers.Default) {
      val singleLimit = 120_000
      val t0 = System.nanoTime()
      val singleCount = countPrimes(2, singleLimit)
      val singleMs = ((System.nanoTime() - t0) / 1_000_000L).coerceAtLeast(1L)

      val cores = Runtime.getRuntime().availableProcessors().coerceIn(1, 8)
      val perCoreLimit = 120_000
      val t1 = System.nanoTime()
      val multiTotal = coroutineScope {
        (0 until cores)
          .map { async(Dispatchers.Default) { countPrimes(2, perCoreLimit) } }
          .awaitAll()
          .sum()
      }
      val multiMs = ((System.nanoTime() - t1) / 1_000_000L).coerceAtLeast(1L)
      val totalOps = (perCoreLimit.toDouble() * cores) * 24.0
      val mops = (totalOps / (multiMs / 1000.0)) / 1_000_000.0

      CpuBenchmarkResult(
        primesVerified = maxOf(singleCount, multiTotal),
        singleCoreMs = singleMs,
        multiCoreMs = multiMs,
        multiCoreMops = mops,
      )
    }

  suspend fun runMemoryBenchmark(memoryClassMb: Int): MemoryBenchmarkResult =
    withContext(Dispatchers.Default) {
      val sizeMb = if (memoryClassMb <= 64) 4 else 12
      val byteCount = sizeMb * 1024 * 1024
      val src = ByteArray(byteCount)
      val dst = ByteArray(byteCount)

      val wStart = System.nanoTime()
      for (pass in 0 until 4) {
        val fill = (pass + 17).toByte()
        var i = 0
        while (i < byteCount) {
          src[i] = fill
          i += 1
        }
      }
      val wSec = ((System.nanoTime() - wStart).coerceAtLeast(1_000_000L)) / 1_000_000_000.0
      val writeMbps = (sizeMb * 4.0) / wSec

      val cStart = System.nanoTime()
      repeat(6) { System.arraycopy(src, 0, dst, 0, byteCount) }
      val cSec = ((System.nanoTime() - cStart).coerceAtLeast(1_000_000L)) / 1_000_000_000.0
      val copyMbps = (sizeMb * 6.0) / cSec

      MemoryBenchmarkResult(
        bufferMb = sizeMb,
        writeBandwidthMbps = writeMbps,
        copyBandwidthMbps = copyMbps,
      )
    }

  suspend fun runStorageBenchmark(): StorageBenchmarkResult =
    withContext(Dispatchers.IO) {
      val fileMb = 8
      val chunkSize = 64 * 1024
      val chunks = (fileMb * 1024 * 1024) / chunkSize
      val payload = ByteArray(chunkSize) { (it and 0x7F).toByte() }
      val tempFile = File(context.cacheDir, "devicepulse_io_bench.tmp")

      try {
        val wStart = System.nanoTime()
        FileOutputStream(tempFile).use { fos ->
          repeat(chunks) { fos.write(payload) }
          fos.fd.sync()
        }
        val wSec = ((System.nanoTime() - wStart).coerceAtLeast(1_000_000L)) / 1_000_000_000.0
        val writeMbps = fileMb.toDouble() / wSec

        val readBuf = ByteArray(chunkSize)
        val rStart = System.nanoTime()
        FileInputStream(tempFile).use { fis ->
          while (fis.read(readBuf) > 0) {
            // Drain stream sequentially
          }
        }
        val rSec = ((System.nanoTime() - rStart).coerceAtLeast(1_000_000L)) / 1_000_000_000.0
        val readMbps = fileMb.toDouble() / rSec

        StorageBenchmarkResult(
          fileMb = fileMb,
          writeMbps = writeMbps,
          readMbps = readMbps,
        )
      } finally {
        if (tempFile.exists()) {
          tempFile.delete()
        }
      }
    }

  fun testVibration(): Boolean {
    return try {
      val vib =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
          val mgr = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
          mgr?.defaultVibrator
        } else {
          @Suppress("DEPRECATION")
          context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
      if (vib == null || !vib.hasVibrator()) return false
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        vib.vibrate(VibrationEffect.createOneShot(140L, VibrationEffect.DEFAULT_AMPLITUDE))
      } else {
        @Suppress("DEPRECATION")
        vib.vibrate(140L)
      }
      true
    } catch (_: Exception) {
      false
    }
  }

  suspend fun testAudioTone(): Boolean =
    withContext(Dispatchers.Default) {
      val sampleRate = 22050
      val numSamples = sampleRate / 2 // 0.5s chime
      val samples = ShortArray(numSamples)
      for (i in 0 until numSamples) {
        val env =
          when {
            i < sampleRate / 20 -> i.toDouble() / (sampleRate / 20)
            i > numSamples - sampleRate / 10 -> (numSamples - i).toDouble() / (sampleRate / 10)
            else -> 1.0
          }
        val wave = sin(2.0 * PI * 440.0 * i / sampleRate) * 0.45 * env
        samples[i] = (wave * Short.MAX_VALUE).toInt().toShort()
      }

      var track: AudioTrack? = null
      try {
        val bufBytes = numSamples * 2
        track =
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            AudioTrack.Builder()
              .setAudioAttributes(
                AudioAttributes.Builder()
                  .setUsage(AudioAttributes.USAGE_MEDIA)
                  .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                  .build()
              )
              .setAudioFormat(
                AudioFormat.Builder()
                  .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                  .setSampleRate(sampleRate)
                  .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                  .build()
              )
              .setBufferSizeInBytes(bufBytes)
              .setTransferMode(AudioTrack.MODE_STATIC)
              .build()
          } else {
            @Suppress("DEPRECATION")
            AudioTrack(
              AudioManager.STREAM_MUSIC,
              sampleRate,
              AudioFormat.CHANNEL_OUT_MONO,
              AudioFormat.ENCODING_PCM_16BIT,
              bufBytes,
              AudioTrack.MODE_STATIC,
            )
          }
        track.write(samples, 0, samples.size)
        track.play()
        Thread.sleep(520L)
        true
      } catch (_: Exception) {
        false
      } finally {
        try {
          track?.stop()
          track?.release()
        } catch (_: Exception) {
        }
      }
    }

  private fun countPrimes(start: Int, end: Int): Int {
    var count = 0
    var n = start.coerceAtLeast(2)
    while (n <= end) {
      var prime = true
      var d = 2
      while (d * d <= n) {
        if (n % d == 0) {
          prime = false
          break
        }
        d++
      }
      if (prime) count++
      n++
    }
    return count
  }
}
