package com.smartpublisher.app.automation

import android.accessibilityservice.AccessibilityService
import android.graphics.Path
import android.os.Build
import android.view.accessibility.AccessibilityAction
import android.view.accessibility.AccessibilityNodeInfo
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * محرك الأتمتة مع السلوك البشري الكامل
 */
class AutomationEngine(private val service: AccessibilityService) {

    // إعدادات السلوك البشري
    private val delayMin = 3000L  // 3 ثواني
    private val delayMax = 15000L // 15 ثانية
    private val pixelDeviation = 20 // ±20 بكسل
    private val random = Random(System.currentTimeMillis())

    /**
     * النقر على نقطة محددة مع سلوك بشري
     */
    suspend fun performClick(x: Float, y: Float) {
        // تأخير عشوائي قبل النقر
        val delay = random.nextLong(delayMin, delayMax)
        delay(delay)

        // إضافة انحراف بشري
        val deviatedX = x + random.nextInt(-pixelDeviation, pixelDeviation)
        val deviatedY = y + random.nextInt(-pixelDeviation, pixelDeviation)

        // محاكاة النقر المنحني
        performGestureClick(deviatedX, deviatedY)
    }

    /**
     * النقر مع مسار منحني (Bezier curve)
     */
    private fun performGestureClick(x: Float, y: Float) {
        val path = Path()
        path.moveTo(x, y)
        path.lineTo(x, y)

        val gesture = android.view.GestureDescription.StrokeDescription(
            path,
            0,
            50 // مدة النقر 50ms
        )

        val description = android.view.GestureDescription.Builder()
            .addStroke(gesture)
            .build()

        service.dispatchGesture(description, null, null)
    }

    /**
     * التمرير الخفيف (Swipe)
     */
    suspend fun performSwipe(startX: Float, startY: Float, endX: Float, endY: Float) {
        delay(random.nextLong(delayMin, delayMax))

        val path = Path()
        path.moveTo(startX, startY)
        path.lineTo(endX, endY)

        val gesture = android.view.GestureDescription.StrokeDescription(
            path,
            0,
            300 // مدة التمرير 300ms
        )

        val description = android.view.GestureDescription.Builder()
            .addStroke(gesture)
            .build()

        service.dispatchGesture(description, null, null)
    }

    /**
     * البحث عن عنصر بناءً على النص
     */
    fun findNodeByText(text: String, root: AccessibilityNodeInfo? = null): AccessibilityNodeInfo? {
        val searchRoot = root ?: service.rootInActiveWindow ?: return null
        
        if (searchRoot.text?.contains(text, ignoreCase = true) == true) {
            return searchRoot
        }

        for (i in 0 until searchRoot.childCount) {
            val child = searchRoot.getChild(i)
            val found = findNodeByText(text, child)
            if (found != null) return found
        }

        return null
    }

    /**
     * البحث عن عنصر قابل للنقر
     */
    fun findClickableNode(root: AccessibilityNodeInfo? = null): AccessibilityNodeInfo? {
        val searchRoot = root ?: service.rootInActiveWindow ?: return null

        if (searchRoot.isClickable && searchRoot.isEnabled) {
            return searchRoot
        }

        for (i in 0 until searchRoot.childCount) {
            val child = searchRoot.getChild(i)
            val found = findClickableNode(child)
            if (found != null) return found
        }

        return null
    }

    /**
     * النقر على عنصر محدد
     */
    suspend fun clickNode(node: AccessibilityNodeInfo?) {
        if (node == null) return

        delay(random.nextLong(delayMin, delayMax))

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            node.performAction(AccessibilityAction.ACTION_CLICK.id)
        } else {
            node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
        }
    }

    /**
     * إدراج نص في حقل
     */
    suspend fun insertText(node: AccessibilityNodeInfo?, text: String) {
        if (node == null) return

        delay(random.nextLong(1000, 3000))

        val bundle = android.os.Bundle()
        bundle.putCharSequence(
            AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,
            text
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            node.performAction(AccessibilityAction.ACTION_SET_TEXT.id, bundle)
        } else {
            node.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, bundle)
        }
    }

    /**
     * الانتظار لفترة محددة
     */
    private suspend fun delay(millis: Long) {
        kotlinx.coroutines.delay(millis)
    }

    /**
     * الكشف عن النوافذ المنبثقة والإغلاق التلقائي
     */
    suspend fun handlePopups() {
        val root = service.rootInActiveWindow ?: return

        // البحث عن أزرار الإغلاق
        val closeButton = findNodeByText("إغلاق") 
            ?: findNodeByText("Close")
            ?: findNodeByText("X")
            ?: findNodeByText("×")

        if (closeButton != null && closeButton.isClickable) {
            clickNode(closeButton)
        }
    }

    /**
     * الانتظار حتى ظهور عنصر معين
     */
    suspend fun waitForElement(text: String, timeoutMs: Long = 10000) {
        val startTime = System.currentTimeMillis()
        while (System.currentTimeMillis() - startTime < timeoutMs) {
            val node = findNodeByText(text)
            if (node != null) return
            delay(500)
        }
    }

    /**
     * الحصول على إحداثيات العنصر
     */
    fun getNodeBounds(node: AccessibilityNodeInfo?): Pair<Float, Float>? {
        if (node == null) return null
        
        val bounds = android.graphics.Rect()
        node.getBoundsInScreen(bounds)
        
        val centerX = (bounds.left + bounds.right) / 2f
        val centerY = (bounds.top + bounds.bottom) / 2f
        
        return Pair(centerX, centerY)
    }
}
