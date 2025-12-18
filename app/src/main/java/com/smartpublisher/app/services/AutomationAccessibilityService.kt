package com.smartpublisher.app.services

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.smartpublisher.app.automation.AutomationEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * خدمة Accessibility Service للنقر والتحكم التلقائي
 */
class AutomationAccessibilityService : AccessibilityService() {

    private lateinit var automationEngine: AutomationEngine
    private val scope = CoroutineScope(Dispatchers.Main)

    companion object {
        var instance: AutomationAccessibilityService? = null
            private set

        fun isEnabled(): Boolean {
            return instance != null
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        automationEngine = AutomationEngine(this)
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // معالجة الأحداث
        when (event?.eventType) {
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> {
                // نافذة جديدة فُتحت
                scope.launch {
                    automationEngine.handlePopups()
                }
            }
        }
    }

    override fun onInterrupt() {
        // معالجة المقاطعات
    }

    override fun onDestroy() {
        super.onDestroy()
        instance = null
    }

    /**
     * النقر على نقطة محددة
     */
    fun click(x: Float, y: Float) {
        scope.launch {
            automationEngine.performClick(x, y)
        }
    }

    /**
     * التمرير
     */
    fun swipe(startX: Float, startY: Float, endX: Float, endY: Float) {
        scope.launch {
            automationEngine.performSwipe(startX, startY, endX, endY)
        }
    }

    /**
     * إدراج نص
     */
    fun setText(text: String) {
        scope.launch {
            val root = rootInActiveWindow ?: return@launch
            automationEngine.insertText(root, text)
        }
    }

    /**
     * البحث عن عنصر بالنص والنقر عليه
     */
    fun findAndClick(text: String) {
        scope.launch {
            val node = automationEngine.findNodeByText(text)
            automationEngine.clickNode(node)
        }
    }

    /**
     * الانتظار لظهور عنصر
     */
    fun waitFor(text: String, timeoutMs: Long = 10000) {
        scope.launch {
            automationEngine.waitForElement(text, timeoutMs)
        }
    }
}
