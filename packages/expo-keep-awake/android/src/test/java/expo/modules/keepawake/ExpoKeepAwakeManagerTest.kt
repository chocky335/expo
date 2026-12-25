package expo.modules.keepawake

import android.app.Activity
import android.view.WindowManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class ExpoKeepAwakeManagerTest {
  private var currentActivity: Activity? = null
  private val manager = ExpoKeepAwakeManager { currentActivity }

  private val Activity.keepsScreenOn: Boolean
    get() = window.attributes.flags and WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON != 0

  @Before
  fun setUp() {
    Dispatchers.setMain(UnconfinedTestDispatcher())
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun `keeps the screen on until the last tag is released`() = runTest {
    val activity = createActivity().also { currentActivity = it }

    manager.activate("a")
    manager.activate("b")
    manager.deactivate("a")
    assertTrue(activity.keepsScreenOn)

    manager.deactivate("b")
    assertFalse(activity.keepsScreenOn)
  }

  @Test
  fun `keeps a new activity on after a tag is released without an activity`() = runTest {
    currentActivity = createActivity()
    manager.activate("video")

    currentActivity = null
    manager.deactivate("video")
    assertFalse(manager.isActivated)

    val reopened = createActivity().also { currentActivity = it }
    manager.activate("video")
    assertTrue(reopened.keepsScreenOn)
  }

  private fun createActivity() = Robolectric.buildActivity(Activity::class.java).create().get()
}
