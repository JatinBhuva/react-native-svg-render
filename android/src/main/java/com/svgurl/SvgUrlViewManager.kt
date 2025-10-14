package com.svgurl

import com.facebook.react.module.annotations.ReactModule
import com.facebook.react.uimanager.SimpleViewManager
import com.facebook.react.uimanager.ThemedReactContext
import com.facebook.react.uimanager.ViewManagerDelegate
import com.facebook.react.uimanager.annotations.ReactProp
import com.facebook.react.viewmanagers.SvgUrlViewManagerInterface
import com.facebook.react.viewmanagers.SvgUrlViewManagerDelegate

@ReactModule(name = SvgUrlViewManager.NAME)
class SvgUrlViewManager : SimpleViewManager<SvgUrlView>(),
  SvgUrlViewManagerInterface<SvgUrlView> {

  private val delegate: ViewManagerDelegate<SvgUrlView> = SvgUrlViewManagerDelegate(this)

  override fun getDelegate(): ViewManagerDelegate<SvgUrlView> = delegate

  override fun getName() = NAME

  override fun createViewInstance(reactContext: ThemedReactContext): SvgUrlView {
    return SvgUrlView(reactContext)
  }

  // === React Props ===
  @ReactProp(name = "uri")
  override fun setUri(view: SvgUrlView, uri: String?) {
    uri?.let { view.setUri(it) }
  }

  @ReactProp(name = "width")
  override fun setWidth(view: SvgUrlView, width: Int) {
    view.setWidthProp(width)
  }

  @ReactProp(name = "height")
  override fun setHeight(view: SvgUrlView, height: Int) {
    view.setHeightProp(height)
  }

  companion object {
    const val NAME = "SvgUrlView"
  }
}
