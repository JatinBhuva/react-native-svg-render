package com.svgurl

import android.graphics.Color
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
  private val mDelegate: ViewManagerDelegate<SvgUrlView>

  init {
    mDelegate = SvgUrlViewManagerDelegate(this)
  }

  override fun getDelegate(): ViewManagerDelegate<SvgUrlView>? {
    return mDelegate
  }

  override fun getName(): String {
    return NAME
  }

  public override fun createViewInstance(context: ThemedReactContext): SvgUrlView {
    return SvgUrlView(context)
  }

  @ReactProp(name = "color")
  override fun setColor(view: SvgUrlView?, color: String?) {
    view?.setBackgroundColor(Color.parseColor(color))
  }

  companion object {
    const val NAME = "SvgUrlView"
  }
}
