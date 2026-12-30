package com.orneksirket.kapiuyari

import android.accessibilityservice.AccessibilityService
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.FrameLayout
import android.widget.ImageView

class KapiDinlemeServisi : AccessibilityService() {

    private var windowManager: WindowManager? = null
    private var anaKapsayici: FrameLayout? = null
    private var ekranAcikMi = false

    private lateinit var imgOnSol: ImageView
    private lateinit var imgOnSag: ImageView
    private lateinit var imgArkaSol: ImageView
    private lateinit var imgArkaSag: ImageView

    private var sonSinyalOnSol = 0L
    private var sonSinyalOnSag = 0L
    private var sonSinyalArkaSol = 0L
    private var sonSinyalArkaSag = 0L

    private val ZAMAN_ASIMI_MS = 850L
    private val kontrolHandler = Handler(Looper.getMainLooper())

    private val durumKontrolGorevi = object : Runnable {
        override fun run() {
            ekraniGuncelle()
            if (ekranAcikMi) {
                kontrolHandler.postDelayed(this, 150)
            }
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        katmanlariHazirla()
    }

    private fun katmanlariHazirla() {
        anaKapsayici = FrameLayout(this)
        anaKapsayici?.addView(ImageView(this).apply { setImageResource(R.drawable.arac_govde) })

        imgOnSol = ImageView(this).apply { setImageResource(R.drawable.kapi_on_sol); visibility = View.INVISIBLE }
        imgOnSag = ImageView(this).apply { setImageResource(R.drawable.kapi_on_sag); visibility = View.INVISIBLE }
        imgArkaSol = ImageView(this).apply { setImageResource(R.drawable.kapi_arka_sol); visibility = View.INVISIBLE }
        imgArkaSag = ImageView(this).apply { setImageResource(R.drawable.kapi_arka_sag); visibility = View.INVISIBLE }

        anaKapsayici?.addView(imgOnSol)
        anaKapsayici?.addView(imgOnSag)
        anaKapsayici?.addView(imgArkaSol)
        anaKapsayici?.addView(imgArkaSag)
    }

    override fun onKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN && event.isCtrlPressed && event.isShiftPressed) {
            val simdi = System.currentTimeMillis()
            var gecerliTus = true

            when (event.keyCode) {
                KeyEvent.KEYCODE_U -> sonSinyalOnSol = simdi
                KeyEvent.KEYCODE_I -> sonSinyalOnSag = simdi
                KeyEvent.KEYCODE_O -> sonSinyalArkaSol = simdi
                KeyEvent.KEYCODE_P -> sonSinyalArkaSag = simdi
                else -> gecerliTus = false
            }

            if (gecerliTus) {
                ekraniGuncelle()
                return true
            }
        }
        return super.onKeyEvent(event)
    }

    private fun ekraniGuncelle() {
        val simdi = System.currentTimeMillis()

        val onSolAcik = (simdi - sonSinyalOnSol) < ZAMAN_ASIMI_MS
        val onSagAcik = (simdi - sonSinyalOnSag) < ZAMAN_ASIMI_MS
        val arkaSolAcik = (simdi - sonSinyalArkaSol) < ZAMAN_ASIMI_MS
        val arkaSagAcik = (simdi - sonSinyalArkaSag) < ZAMAN_ASIMI_MS

        imgOnSol.visibility = if (onSolAcik) View.VISIBLE else View.INVISIBLE
        imgOnSag.visibility = if (onSagAcik) View.VISIBLE else View.INVISIBLE
        imgArkaSol.visibility = if (arkaSolAcik) View.VISIBLE else View.INVISIBLE
        imgArkaSag.visibility = if (arkaSagAcik) View.VISIBLE else View.INVISIBLE

        val herhangiBiriAcik = onSolAcik || onSagAcik || arkaSolAcik || arkaSagAcik

        if (herhangiBiriAcik && !ekranAcikMi) {
            pencereyiAc()
            kontrolHandler.post(durumKontrolGorevi)
        } else if (!herhangiBiriAcik && ekranAcikMi) {
            pencereyiKapat()
            kontrolHandler.removeCallbacks(durumKontrolGorevi)
        }
    }

    private fun pencereyiAc() {
        val layoutFlag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            600, 600, layoutFlag,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.CENTER }

        windowManager?.addView(anaKapsayici, params)
        ekranAcikMi = true
    }

    private fun pencereyiKapat() {
        if (ekranAcikMi && anaKapsayici != null) {
            windowManager?.removeView(anaKapsayici)
            ekranAcikMi = false
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}
}
