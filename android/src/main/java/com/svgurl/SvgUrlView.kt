package com.svgurl

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.drawable.PictureDrawable
import androidx.appcompat.widget.AppCompatImageView
import com.caverock.androidsvg.SVG
import kotlinx.coroutines.*
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import android.util.LruCache
import android.view.ViewGroup.LayoutParams

class SvgUrlView(context: Context) : AppCompatImageView(context) {

  companion object {
    private val memoryCache = object : LruCache<String, PictureDrawable>(50) {}

    private fun getCacheDir(context: Context): File {
      val dir = File(context.cacheDir, "svg_cache")
      if (!dir.exists()) dir.mkdirs()
      return dir
    }

    private fun getCacheFile(context: Context, url: String): File {
      val hash = url.md5()
      return File(getCacheDir(context), "$hash.svg")
    }

    private fun String.md5(): String {
      val bytes = MessageDigest.getInstance("MD5").digest(toByteArray())
      return bytes.joinToString("") { "%02x".format(it) }
    }
  }

  private var currentJob: Job? = null
  private val bitmapScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
  private var placeholderJob: Job? = null
  private var failedPlaceholderJob: Job? = null

  fun setUrl(url: String) {
    currentJob?.cancel()
    isSvgLoaded = false
    lastLoadFailed = false
    currentJob = CoroutineScope(Dispatchers.IO).launch {
      try {
        // Memory cache first
        memoryCache.get(url)?.let { cached ->
          withContext(Dispatchers.Main) {
            setLayerType(LAYER_TYPE_SOFTWARE, null)
            scaleType = ScaleType.FIT_CENTER
            setImageDrawable(cached)
            stopSkeleton()
          }
          return@launch
        }

        val cacheFile = getCacheFile(context, url)
        val inputStream = if (cacheFile.exists()) {
          cacheFile.inputStream()
        } else {
          val bytes = URL(url).openStream().readBytes()
          FileOutputStream(cacheFile).use { it.write(bytes) }
          cacheFile.inputStream()
        }

        val svg = SVG.getFromInputStream(inputStream)
        val drawable = PictureDrawable(svg.renderToPicture())
        memoryCache.put(url, drawable)

        withContext(Dispatchers.Main) {
          setLayerType(LAYER_TYPE_SOFTWARE, null)
          scaleType = ScaleType.FIT_CENTER
          setImageDrawable(drawable)
          isSvgLoaded = true
          stopSkeleton()
        }
      } catch (e: Exception) {
        e.printStackTrace()
        withContext(Dispatchers.Main) {
          showFailurePlaceholder()
          stopSkeleton()
        }
      }
    }
    updatePlaceholderIfNeeded()
    startSkeleton()
  }

  fun setWidthProp(width: Int) {
    layoutParams = layoutParams ?: LayoutParams(width, LayoutParams.WRAP_CONTENT)
    layoutParams.width = width
    requestLayout()
  }

  fun setHeightProp(height: Int) {
    layoutParams = layoutParams ?: LayoutParams(LayoutParams.WRAP_CONTENT, height)
    layoutParams.height = height
    requestLayout()
  }

  override fun onDetachedFromWindow() {
    super.onDetachedFromWindow()
    currentJob?.cancel()
    placeholderJob?.cancel()
    failedPlaceholderJob?.cancel()
    bitmapScope.cancel()
    stopSkeleton()
  }

  public fun setShowSkeleton(show: Boolean) {
    showSkeleton = show
    if (showSkeleton && !isSvgLoaded) {
      startSkeleton()
    } else {
      stopSkeleton()
    }
  }

  public fun setPlaceholder(uri: String?) {
    placeholderJob?.cancel()
    placeholderUri = uri
    placeholderBitmap = null
    if (uri == null) {
      updatePlaceholderIfNeeded()
      return
    }
    placeholderJob = bitmapScope.launch {
      val bmp = decodeBitmap(uri)
      withContext(Dispatchers.Main) {
        if (placeholderUri != uri) return@withContext
        placeholderBitmap = bmp
        updatePlaceholderIfNeeded()
      }
    }
  }

  public fun setFailedPlaceholder(uri: String?) {
    failedPlaceholderJob?.cancel()
    failedPlaceholderUri = uri
    failedPlaceholderBitmap = null
    if (uri == null) return
    failedPlaceholderJob = bitmapScope.launch {
      val bmp = decodeBitmap(uri)
      withContext(Dispatchers.Main) {
        if (failedPlaceholderUri != uri) return@withContext
        failedPlaceholderBitmap = bmp
        if (!isSvgLoaded && lastLoadFailed) {
          showFailurePlaceholder()
        }
      }
    }
  }

  private fun updatePlaceholderIfNeeded() {
    if (isSvgLoaded) return
    placeholderBitmap?.let {
      setLayerType(LAYER_TYPE_SOFTWARE, null)
      scaleType = ScaleType.FIT_CENTER
      setImageBitmap(it)
    }
  }

  private fun showFailurePlaceholder() {
    lastLoadFailed = true
    setLayerType(LAYER_TYPE_SOFTWARE, null)
    scaleType = ScaleType.FIT_CENTER
    failedPlaceholderBitmap?.let {
      setImageBitmap(it)
    } ?: setImageDrawable(null)
  }

  private fun startSkeleton() {
        if (!showSkeleton) return
    if (skeletonAnimator?.isRunning == true) return
    skeletonAnimator = ValueAnimator.ofArgb(
      Color.parseColor("#dddbdb"),
      Color.parseColor("#cfcfcf"),
      Color.parseColor("#e2e2e2")
    ).apply {
      duration = 900
      repeatMode = ValueAnimator.REVERSE
      repeatCount = ValueAnimator.INFINITE
      addUpdateListener { setBackgroundColor(it.animatedValue as Int) }
      start()
    }
  }

  private fun stopSkeleton() {
    skeletonAnimator?.cancel()
    skeletonAnimator = null
    setBackgroundColor(Color.TRANSPARENT)
  }

  private suspend fun decodeBitmap(uri: String): Bitmap? {
    return try {
      if (uri.startsWith("http")) {
        val connection = URL(uri).openConnection() as HttpURLConnection
        connection.connect()
        val bitmap = connection.inputStream.use { BitmapFactory.decodeStream(it) }
        connection.disconnect()
        bitmap
      } else {
        val resId = resources.getIdentifier(uri, "drawable", context.packageName)
        if (resId != 0) BitmapFactory.decodeResource(resources, resId) else null
      }
    } catch (e: Exception) {
      null
    }
  }

  private var placeholderUri: String? = null
  private var failedPlaceholderUri: String? = null
  private var placeholderBitmap: Bitmap? = null
  private var failedPlaceholderBitmap: Bitmap? = null
  private var showSkeleton = true
  private var isSvgLoaded = false
  private var lastLoadFailed = false
  private var skeletonAnimator: ValueAnimator? = null
}
