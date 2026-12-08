package com.longdz.fftool

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.Outline
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewOutlineProvider
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import kotlin.math.abs

class FloatingService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var rootContainer: FrameLayout
    private lateinit var avatarContainer: FrameLayout
    private lateinit var menuContainer: LinearLayout
    private lateinit var params: WindowManager.LayoutParams

    private var avatarSizeDp = 68
    private val menuWidthDp = 310
    private val menuHeightDp = 210
    private val accentColor = Color.parseColor("#FF7A00")

    private var currentTab = 0
    private lateinit var contentArea: LinearLayout
    private val tabViews = mutableListOf<TextView>()

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        val layoutFlag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            layoutFlag,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 40
            y = 180
        }

        rootContainer = FrameLayout(this)

        buildAvatarView()
        buildMenuView()
        menuContainer.visibility = View.GONE

        rootContainer.addView(avatarContainer)
        rootContainer.addView(menuContainer)

        windowManager.addView(rootContainer, params)
    }
    private fun buildAvatarView() {
        val sizePx = dp(avatarSizeDp)
        avatarContainer = FrameLayout(this).apply {
            layoutParams = FrameLayout.LayoutParams(sizePx, sizePx)
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor("#181A20"))
                setStroke(dp(2), accentColor)
            }
            setPadding(dp(2), dp(2), dp(2), dp(2))
        }

        val avatarImg = ImageView(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            scaleType = ImageView.ScaleType.CENTER_CROP
            val resId = resources.getIdentifier("avatar", "drawable", packageName)
            if (resId != 0) {
                setImageResource(resId)
            } else {
                setImageResource(android.R.drawable.sym_def_app_icon)
            }
            outlineProvider = object : ViewOutlineProvider() {
                override fun getOutline(view: View, outline: Outline) {
                    outline.setOval(0, 0, view.width, view.height)
                }
            }
            clipToOutline = true
        }

        avatarContainer.addView(avatarImg)

        avatarContainer.setOnTouchListener(object : View.OnTouchListener {
            private var initialX = 0
            private var initialY = 0
            private var initialTouchX = 0f
            private var initialTouchY = 0f
            private var isMoved = false

            override fun onTouch(v: View, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        initialX = params.x
                        initialY = params.y
                        initialTouchX = event.rawX
                        initialTouchY = event.rawY
                        isMoved = false
                        return true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        val dx = (event.rawX - initialTouchX).toInt()
                        val dy = (event.rawY - initialTouchY).toInt()
                        if (abs(dx) > 8 || abs(dy) > 8) {
                            isMoved = true
                            params.x = initialX + dx
                            params.y = initialY + dy
                            windowManager.updateViewLayout(rootContainer, params)
                        }
                        return true
                    }
                    MotionEvent.ACTION_UP -> {
                        if (!isMoved) {
                            avatarContainer.visibility = View.GONE
                            menuContainer.visibility = View.VISIBLE
                        }
                        return true
                    }
                }
                return false
            }
        })
    }
    private fun buildMenuView() {
        menuContainer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = FrameLayout.LayoutParams(dp(menuWidthDp), dp(menuHeightDp))
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#E616181D"))
                cornerRadius = dp(12).toFloat()
                setStroke(dp(1), Color.parseColor("#33FFFFFF"))
            }
        }

        val leftSidebar = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(dp(82), LinearLayout.LayoutParams.MATCH_PARENT)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#FF101216"))
                cornerRadii = floatArrayOf(
                    dp(12).toFloat(), dp(12).toFloat(),
                    0f, 0f,
                    0f, 0f,
                    dp(12).toFloat(), dp(12).toFloat()
                )
            }
            setPadding(dp(6), dp(12), dp(6), dp(12))
            gravity = Gravity.CENTER_HORIZONTAL
        }

        val tabs = listOf("TIỆN ÍCH", "HIỂN THỊ", "CÀI ĐẶT")
        tabViews.clear()
        tabs.forEachIndexed { index, title ->
            val tv = TextView(this).apply {
                text = title
                textSize = 10f
                typeface = Typeface.DEFAULT_BOLD
                gravity = Gravity.CENTER
                setPadding(dp(4), dp(12), dp(4), dp(12))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(6) }
                setOnClickListener { switchTab(index) }
            }
            tabViews.add(tv)
            leftSidebar.addView(tv)
        }

        val rightWrapper = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f)
            setPadding(dp(12), dp(8), dp(12), dp(8))
        }

        val headerBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(6) }
        }

        val headerTitle = TextView(this).apply {
            text = "BẢNG ĐIỀU KHIỂN"
            textSize = 11f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.parseColor("#CCCCCC"))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val closeBtn = TextView(this).apply {
            text = "✕"
            textSize = 14f
            setTextColor(Color.WHITE)
            setPadding(dp(8), dp(2), dp(4), dp(2))
            setOnClickListener {
                menuContainer.visibility = View.GONE
                avatarContainer.visibility = View.VISIBLE
            }
        }

        headerBar.addView(headerTitle)
        headerBar.addView(closeBtn)

        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        contentArea = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        scrollView.addView(contentArea)
        rightWrapper.addView(headerBar)
        rightWrapper.addView(scrollView)

        menuContainer.addView(leftSidebar)
        menuContainer.addView(rightWrapper)

        switchTab(0)
    }

    private fun switchTab(index: Int) {
        currentTab = index
        tabViews.forEachIndexed { i, tv ->
            if (i == index) {
                tv.setTextColor(accentColor)
                tv.background = GradientDrawable().apply {
                    setColor(Color.parseColor("#26FF7A00"))
                    cornerRadius = dp(6).toFloat()
                }
            } else {
                tv.setTextColor(Color.parseColor("#888888"))
                tv.background = null
            }
        }

        contentArea.removeAllViews()
        when (index) {
            0 -> renderUtilityTab()
            1 -> renderDisplayTab()
            2 -> renderSettingsTab()
        }
    }
    private fun renderUtilityTab() {
        addToggleRow("Chế độ tập trung", true)
        addSegmentSelector("Mức hiệu ứng", listOf("Nhẹ", "Vừa", "Cao"))
        addSliderRow("Tốc độ phản hồi UI", 50, 200, 150)
        addSliderRow("Độ mượt chuyển cảnh", 0, 100, 80)
    }

    private fun renderDisplayTab() {
        addToggleRow("Hiển thị khung viền", true)
        addToggleRow("Chế độ ban đêm", true)
        addToggleRow("Giữ màn hình sáng", false)
    }

    private fun renderSettingsTab() {
        addOpacitySlider("Độ trong suốt bảng")
        addAvatarSizeSlider("Kích thước Avatar")
    }

    private fun addToggleRow(label: String, defaultChecked: Boolean) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(6), 0, dp(6))
        }
        val tv = TextView(this).apply {
            text = label
            textSize = 11f
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val sw = Switch(this).apply {
            isChecked = defaultChecked
        }
        row.addView(tv)
        row.addView(sw)
        contentArea.addView(row)
    }

    private fun addSegmentSelector(title: String, options: List<String>) {
        val label = TextView(this).apply {
            text = title
            textSize = 10f
            setTextColor(Color.parseColor("#999999"))
            setPadding(0, dp(4), 0, dp(4))
        }
        contentArea.addView(label)

        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#252830"))
                cornerRadius = dp(6).toFloat()
            }
            setPadding(dp(2), dp(2), dp(2), dp(2))
        }

        val btnList = mutableListOf<TextView>()
        options.forEachIndexed { idx, opt ->
            val btn = TextView(this).apply {
                text = opt
                textSize = 10f
                gravity = Gravity.CENTER
                setPadding(0, dp(5), 0, dp(5))
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                setOnClickListener {
                    btnList.forEachIndexed { bIdx, b ->
                        if (bIdx == idx) {
                            b.setTextColor(Color.WHITE)
                            b.background = GradientDrawable().apply {
                                setColor(Color.parseColor("#444957"))
                                cornerRadius = dp(5).toFloat()
                            }
                        } else {
                            b.setTextColor(Color.parseColor("#888888"))
                            b.background = null
                        }
                    }
                }
            }
            btnList.add(btn)
            bar.addView(btn)
        }
        btnList.firstOrNull()?.performClick()
        contentArea.addView(bar)
    }

    private fun addSliderRow(title: String, min: Int, max: Int, defaultVal: Int) {
        val topRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(6), 0, dp(2))
        }
        val nameTv = TextView(this).apply {
            text = title
            textSize = 10f
            setTextColor(Color.parseColor("#CCCCCC"))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val valTv = TextView(this).apply {
            text = defaultVal.toString()
            textSize = 10f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
        }
        topRow.addView(nameTv)
        topRow.addView(valTv)

        val seekBar = SeekBar(this).apply {
            this.max = max - min
            progress = defaultVal - min
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                    valTv.text = (p + min).toString()
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        }

        contentArea.addView(topRow)
        contentArea.addView(seekBar)
    }

    private fun addOpacitySlider(title: String) {
        val topRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(4), 0, dp(2))
        }
        val nameTv = TextView(this).apply {
            text = title
            textSize = 10f
            setTextColor(Color.parseColor("#CCCCCC"))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val valTv = TextView(this).apply {
            text = "90%"
            textSize = 10f
            setTextColor(Color.WHITE)
        }
        topRow.addView(nameTv)
        topRow.addView(valTv)

        val seekBar = SeekBar(this).apply {
            max = 70
            progress = 60
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                    val percent = p + 30
                    valTv.text = "$percent%"
                    menuContainer.alpha = percent / 100f
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        }
        contentArea.addView(topRow)
        contentArea.addView(seekBar)
    }

    private fun addAvatarSizeSlider(title: String) {
        val topRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(6), 0, dp(2))
        }
        val nameTv = TextView(this).apply {
            text = title
            textSize = 10f
            setTextColor(Color.parseColor("#CCCCCC"))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        val valTv = TextView(this).apply {
            text = "${avatarSizeDp}dp"
            textSize = 10f
            setTextColor(Color.WHITE)
        }
        topRow.addView(nameTv)
        topRow.addView(valTv)

        val seekBar = SeekBar(this).apply {
            max = 50
            progress = avatarSizeDp - 35
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, p: Int, fromUser: Boolean) {
                    avatarSizeDp = p + 35
                    valTv.text = "${avatarSizeDp}dp"
                    val newPx = dp(avatarSizeDp)
                    avatarContainer.layoutParams = FrameLayout.LayoutParams(newPx, newPx)
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        }
        contentArea.addView(topRow)
        contentArea.addView(seekBar)
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::rootContainer.isInitialized) {
            windowManager.removeView(rootContainer)
        }
    }
}
