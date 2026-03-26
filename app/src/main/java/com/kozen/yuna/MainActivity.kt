package com.kozen.yuna

import android.app.AlertDialog
import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.kozen.component.constant.KeyboardConstant
import com.kozen.component.keyboard.IKeyboard
import com.kozen.component.keyboard.InputCallback
import com.kozen.component_client.ComponentEngine.context
import com.kozen.component_client.keyboard.KeyboardManager
import kotlin.random.Random
import com.kozen.component_client.ComponentEngine

class MainActivity : AppCompatActivity() {

    private var score = 0
    private val targetScore = 50
    private var currentMoleIndex = -1
    private var gameFinished = false
    private var gameStarted = false

    private lateinit var scoreTextView: TextView
    private val holeViews = mutableListOf<TextView>()

    private var keyboardManager: IKeyboard? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupUI()
        moveMoleToRandomHole()
        initializeSdk()
    }

    private fun setupUI() {
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION)

        val mainLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        scoreTextView = TextView(this).apply {
            text = "分数: 0 / $targetScore"
            textSize = 24f
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        mainLayout.addView(scoreTextView)

        val gridLayout = GridLayout(this).apply {
            columnCount = 3
            rowCount = 3
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }

        repeat(9) { i ->
            val cell = TextView(this).apply {
                text = "🐒"
                gravity = android.view.Gravity.CENTER
                textSize = 30f
                setBackgroundResource(android.R.drawable.edit_text)
                layoutParams = GridLayout.LayoutParams().apply {
                    width = 0
                    height = 0
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    rowSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    setMargins(4, 4, 4, 4)
                }
            }
            gridLayout.addView(cell)
            holeViews.add(cell)
        }
        mainLayout.addView(gridLayout)

        setContentView(mainLayout)
    }

private fun initializeSdk() {
    ComponentEngine.init(application) { result, errorMsg ->
        if (result == 0) {
            keyboardManager = ComponentEngine.keyboardManager
            showStartDialog()
            startKeyboardListening()
        } else {
            Toast.makeText(this, "初始化失败: $errorMsg", Toast.LENGTH_LONG).show()
        }
    }
}
    private fun showStartDialog() {
        AlertDialog.Builder(this)
            .setTitle("🐒❤️🍌")
            .setMessage("我是猴子，我要吃5根香蕉！\n打到我你就鼠定了！")
            .setPositiveButton("开始游戏") { _, _ -> startGame() }
            .setNegativeButton("退出") { _, _ -> finish() }
            .setCancelable(false)  // 禁止点击外部关闭
            .show()
    }

    private fun startGame() {
        gameStarted = true
        gameFinished = false
        score = 0
        updateScoreDisplay()
        startKeyboardListening()
        moveMoleToRandomHole()
    }

    private fun startKeyboardListening() {
        val km = keyboardManager ?: return
        val ret = km.startPhysicalKeyboard(object : InputCallback {
            override fun onKey(keyCode: KeyboardConstant.KeyCode, action: KeyboardConstant.KeyAction) {
                if (action != KeyboardConstant.KeyAction.ACTION_DOWN || gameFinished) return
                val index = when (keyCode) {
                    KeyboardConstant.KeyCode.BUTTON_1 -> 0
                    KeyboardConstant.KeyCode.BUTTON_2 -> 1
                    KeyboardConstant.KeyCode.BUTTON_3 -> 2
                    KeyboardConstant.KeyCode.BUTTON_4 -> 3
                    KeyboardConstant.KeyCode.BUTTON_5 -> 4
                    KeyboardConstant.KeyCode.BUTTON_6 -> 5
                    KeyboardConstant.KeyCode.BUTTON_7 -> 6
                    KeyboardConstant.KeyCode.BUTTON_8 -> 7
                    KeyboardConstant.KeyCode.BUTTON_9 -> 8
                    else -> -1
                }
                if (index in 0..8) {
                    runOnUiThread { handleHoleSelected(index) }
                }
            }
        })
        if (ret != 0) {
            Toast.makeText(this, "启动监听失败: $ret", Toast.LENGTH_SHORT).show()
        }
    }

    private fun handleHoleSelected(index: Int) {
        if (!gameStarted || gameFinished) return
        if (index == currentMoleIndex) {
            score += 10
            updateScoreDisplay()
            if (score >= targetScore) {
                gameFinished = true
                showGameCompleteDialog()
            } else {
                moveMoleToRandomHole()
            }
        }else{
            score -= 20
            updateScoreDisplay()
            moveMoleToRandomHole()
            Toast.makeText(this,"为什么要打我？！！",Toast.LENGTH_SHORT).show()
        }
    }

    private fun moveMoleToRandomHole() {
        if (currentMoleIndex != -1) {
            holeViews[currentMoleIndex].text = "🐒"
        }
        val newIndex = if (holeViews.size == 1) 0 else {
            var candidate: Int
            do {
                candidate = Random.nextInt(holeViews.size)
            } while (candidate == currentMoleIndex && holeViews.size > 1)
            candidate
        }
        currentMoleIndex = newIndex
        holeViews[currentMoleIndex].text = "🍌"
    }

    private fun updateScoreDisplay() {
        scoreTextView.text = "分数: $score / $targetScore"
    }

    private fun showGameCompleteDialog() {
        AlertDialog.Builder(this)
            .setTitle("非常完美")
            .setMessage("香蕉真好吃，你真是个大好人！")
            .setPositiveButton("重新开始") { _, _ -> resetGame() }
            .setCancelable(false)
            .show()
    }

    private fun resetGame() {
        score = 0
        gameFinished = false
        updateScoreDisplay()
        moveMoleToRandomHole()
    }

    override fun onDestroy() {
        super.onDestroy()
        keyboardManager?.stopPhysicalKeyboard()
    }
}