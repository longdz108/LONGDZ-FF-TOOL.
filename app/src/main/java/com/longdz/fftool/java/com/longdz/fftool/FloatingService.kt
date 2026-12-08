package com.longdz.fftool

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.ScrollView
import android.widget.Button

class FloatingService : Service() {
    private lateinit var wm: WindowManager
    private var panel: View? = null
    private var bubble: View? = null
    private lateinit var panelParams: WindowManager.LayoutParams

    private val cyan = Color.rgb(0, 217, 255)
    private val bg = Color.rgb(9, 15, 29)

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        showBubble()
    }

    private fun params(w: Int, h: Int) = WindowManager.LayoutParams(
        w, h, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
        PixelFormat.TRANSLUCENT
    ).apply { gravity = Gravity.TOP or Gravity.START; x = 24; y = 180 }

    private fun text(value: String, size: Float, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            text = value; textSize = size; setTextColor(color)
            if (bold) typeface = Typeface.DEFAULT_BOLD
            setPadding(10, 8, 10, 8)
        }

    private fun showBubble() {
        val b = TextView(this).apply {
            text = "LDZ"; textSize = 15f; gravity = Gravity.CENTER
            setTextColor(Color.BLACK); typeface = Typeface.DEFAULT_BOLD
            setBackgroundColor(cyan); setOnClickListener { showPanel() }
        }
        bubble = b
        val p = params(58, 58)
        p.flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
        wm.addView(b, p)
        attachDrag(b, p)
    }

    private fun showPanel() {
        if (panel != null) return
        bubble?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        bubble = null

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(10, 8, 10, 10)
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        header.addView(text("LONGDZ SADBOI  •  FF TOOL", 14f, cyan, true),
            LinearLayout.LayoutParams(0, -2, 1f))
        val hide = Button(this).apply {
            text = "—"; setOnClickListener { closePanelToBubble() }
        }
        header.addView(hide)
        root.addView(header)
        root.addView(text("BETA 1.0  |  GIAO DIỆN MÔ PHỎNG", 10f, Color.LTGRAY))

        val scroll = ScrollView(this)
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val features = listOf(
            "Aimbot", "Aim Silent", "ESP", "Aim FOV", "Aim Sensitivity",
            "No Recoil", "FPS Booster", "Anti Ban (Demo)", "DPI Settings"
        )
        features.forEach { name ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(4, 2, 4, 2)
            }
            row.addView(text(name, 13f, Color.WHITE), LinearLayout.LayoutParams(0, -2, 1f))
            val toggle = Button(this).apply {
                text = "OFF"
                setTextColor(Color.WHITE)
                setOnClickListener {
                    val on = text.toString() == "OFF"
                    text = if (on) "ON" else "OFF"
                    setTextColor(if (on) cyan else Color.WHITE)
                }
            }
            row.addView(toggle)
            list.addView(row)
        }
        scroll.addView(list)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 390))
        root.addView(text("Chỉ đổi trạng thái hiển thị; không tác động game.", 10f, Color.LTGRAY))

        panelParams = params(300, -2)
        panel = root
        wm.addView(root, panelParams)
        attachDrag(header, panelParams)
    }

    private fun closePanelToBubble() {
        panel?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        panel = null
        showBubble()
    }

    private fun attachDrag(view: View, p: WindowManager.LayoutParams) {
        var sx = 0f; var sy = 0f; var ox = 0; var oy = 0
        view.setOnTouchListener { _, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> {
                    sx = e.rawX; sy = e.rawY; ox = p.x; oy = p.y; true
                }
                MotionEvent.ACTION_MOVE -> {
                    p.x = ox + (e.rawX - sx).toInt()
                    p.y = oy + (e.rawY - sy).toInt()
                    try { wm.updateViewLayout(if (panel != null) panel else bubble, p) } catch (_: Exception) {}
                    true
                }
                else -> false
            }
        }
    }

    override fun onDestroy() {
        panel?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        bubble?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        super.onDestroy()
    }
}
