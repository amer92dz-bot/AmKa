package com.amka.ubayusuf.chatheads

import android.os.Bundle
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner

/**
 * Custom lifecycle, saved-state, and ViewModelStore owner for hosting a ComposeView
 * inside a foreground Service overlay window using Application context (never Activity context).
 */
class OverlayLifecycleOwner : LifecycleOwner, SavedStateRegistryOwner, ViewModelStoreOwner {

  private val lifecycleRegistry = LifecycleRegistry(this)
  private val savedStateRegistryController = SavedStateRegistryController.create(this)
  private val store = ViewModelStore()
  private var created = false
  private var destroyed = false

  override val lifecycle: Lifecycle
    get() = lifecycleRegistry

  override val savedStateRegistry: SavedStateRegistry
    get() = savedStateRegistryController.savedStateRegistry

  override val viewModelStore: ViewModelStore
    get() = store

  fun onCreate(savedState: Bundle? = null) {
    if (created || destroyed) return
    created = true
    savedStateRegistryController.performAttach()
    savedStateRegistryController.performRestore(savedState)
    lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
  }

  fun onStart() {
    if (destroyed) return
    if (!created) onCreate()
    if (!lifecycleRegistry.currentState.isAtLeast(Lifecycle.State.STARTED)) {
      lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
    }
  }

  fun onResume() {
    if (destroyed) return
    if (!created) onCreate()
    onStart()
    if (!lifecycleRegistry.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
      lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
    }
  }

  fun onPause() {
    if (destroyed) return
    if (lifecycleRegistry.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
      lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
    }
  }

  fun onStop() {
    if (destroyed) return
    onPause()
    if (lifecycleRegistry.currentState.isAtLeast(Lifecycle.State.STARTED)) {
      lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
    }
  }

  fun onDestroy() {
    if (destroyed) return
    if (!created) {
      destroyed = true
      store.clear()
      return
    }
    onStop()
    lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
    store.clear()
    destroyed = true
  }
}
