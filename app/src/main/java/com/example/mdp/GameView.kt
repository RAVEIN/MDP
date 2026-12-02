package com.example.mdp

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import kotlin.random.Random
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import kotlin.math.roundToInt
import android.graphics.LinearGradient
import android.graphics.PorterDuffXfermode
import android.graphics.Shader


class GameView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {
    var onBugHit: ((Bug) -> Unit)? = null
    var onMiss: (() -> Unit)? = null
    var onBonusCollected: (() -> Unit)? = null
    private val bugs = mutableListOf<Bug>()
    private val bitmaps = mutableMapOf<Int, Bitmap>()
    private var bonus: Bonus? = null

    private val bonusPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(255, 193, 7)
    }

    private val bonusSignPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        strokeWidth = 8f
        strokeCap = Paint.Cap.ROUND
    }
    private val customTintPaint =
        Paint(
            Paint.ANTI_ALIAS_FLAG
        )

    private val gradientPaint =
        Paint(Paint.ANTI_ALIAS_FLAG )
    private val moodPaint =
        Paint(
            Paint.ANTI_ALIAS_FLAG
        ).apply {

            style =
                Paint.Style.STROKE
        }


    private val moodDetailPaint =
        Paint(
            Paint.ANTI_ALIAS_FLAG
        ).apply {

            strokeCap =
                Paint.Cap.ROUND
        }

    private var skinPreset =
        BugSkinPreset.DEFAULT
    private val goldenBugPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {

            colorFilter =
                PorterDuffColorFilter(
                    Color.rgb(255, 193, 7),
                    PorterDuff.Mode.SRC_ATOP
                )
        }

    private var lastFrameTime = System.nanoTime()
    private var running = false
    private var speedMultiplier = 1f
    private var bonusIntervalSeconds = 15f
    private var bonusElapsedSeconds = 0f

    private var goldenBugElapsedSeconds = 0f

    private val goldenBugIntervalSeconds = 20f

    private var tiltX = 0f
    private var tiltY = 0f

    private var tiltEnabled = false

    private val tiltStrength = 0.45f


    fun startGame(
        bugCount: Int,
        speedMultiplier: Float,
        bonusIntervalSeconds: Int
    ) {
        bugs.clear()
        resetTilt()

        repeat(bugCount) {
            bugs.add(createRandomBug())
        }

        this.speedMultiplier = speedMultiplier
        this.bonusIntervalSeconds =
            bonusIntervalSeconds.coerceAtLeast(1).toFloat()

        bonus = null
        bonusElapsedSeconds = 0f
        goldenBugElapsedSeconds = 0f

        lastFrameTime = System.nanoTime()

        running = true

        invalidate()
    }


    fun stopGame() {
        running = false
        resetTilt()
        bonus = null
    }


    private fun createRandomBug(): Bug {

        val type = when (Random.nextInt(10)) {

            in 0..5 -> BugType.NORMAL

            in 6..8 -> BugType.FAST

            else -> BugType.RARE
        }

        return BugFactory.create(type)
    }


    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (!running) {
            return
        }

        val currentTime = System.nanoTime()

        val deltaTime =
            ((currentTime - lastFrameTime) /
                    1_000_000_000f)
                .coerceIn(0f, 0.05f)

        lastFrameTime = currentTime

        updateBugs(deltaTime)
        updateBonus(deltaTime)
        updateGoldenBug(deltaTime)

        drawBugs(canvas)
        drawBonus(canvas)

        postInvalidateOnAnimation()
    }


    private fun updateBugs(
        deltaTime: Float
    ) {
        bugs.forEach { bug ->

            val baseSpeedX =
                bug.directionX *
                        bug.speed *
                        speedMultiplier

            val baseSpeedY =
                bug.directionY *
                        bug.speed *
                        speedMultiplier

            val gravitySpeedX =
                if (tiltEnabled) {
                    tiltX * tiltStrength
                } else {
                    0f
                }

            val gravitySpeedY =
                if (tiltEnabled) {
                    tiltY * tiltStrength
                } else {
                    0f
                }

            bug.x +=
                (baseSpeedX + gravitySpeedX) *
                        deltaTime

            bug.y +=
                (baseSpeedY + gravitySpeedY) *
                        deltaTime

            if (bug.x < 0f) {
                bug.x = 0f
                bug.directionX *= -1f
            }

            if (bug.x > 1f) {
                bug.x = 1f
                bug.directionX *= -1f
            }

            if (bug.y < 0f) {
                bug.y = 0f
                bug.directionY *= -1f
            }

            if (bug.y > 1f) {
                bug.y = 1f
                bug.directionY *= -1f
            }
        }
    }


    private fun updateBonus(
        deltaTime: Float
    ) {
        bonusElapsedSeconds += deltaTime

        if (bonusElapsedSeconds < bonusIntervalSeconds) {
            return
        }

        bonusElapsedSeconds = 0f
        spawnBonus()
    }

    private fun spawnBonus() {
        val margin = 0.12f

        bonus = Bonus(
            x = margin +
                    Random.nextFloat() *
                    (1f - margin * 2f),
            y = margin +
                    Random.nextFloat() *
                    (1f - margin * 2f)
        )
    }

    private fun updateGoldenBug(
        deltaTime: Float
    ) {
        goldenBugElapsedSeconds += deltaTime

        if (
            goldenBugElapsedSeconds <
            goldenBugIntervalSeconds
        ) {
            return
        }

        goldenBugElapsedSeconds = 0f

        spawnGoldenBug()
    }

    private fun spawnGoldenBug() {

        val goldPrice =
            GoldPriceStorage(context)
                .load()

        val points =
            goldPrice
                .roundToInt()
                .coerceAtLeast(1)

        bugs.add(
            BugFactory.create(
                type = BugType.GOLDEN,
                goldenPoints = points
            )
        )
    }


    private fun drawBonus(canvas: Canvas) {
        val currentBonus = bonus ?: return

        val bonusSize = currentBonus.size * minOf(width, height)
        val centerX = currentBonus.x * width
        val centerY = currentBonus.y * height
        val radius = bonusSize / 2f

        canvas.drawCircle(
            centerX,
            centerY,
            radius,
            bonusPaint
        )

        val signSize = radius * 0.45f

        canvas.drawLine(
            centerX - signSize,
            centerY,
            centerX + signSize,
            centerY,
            bonusSignPaint
        )

        canvas.drawLine(
            centerX,
            centerY - signSize,
            centerX,
            centerY + signSize,
            bonusSignPaint
        )
    }
    private fun drawBugs(
        canvas: Canvas
    ) {

        bugs.forEach { bug ->

            val bitmap =
                getBitmap(
                    bug.imageResource
                )


            val resolvedSkin =
                BugSkinResolver.resolve(
                    bug.type,
                    skinPreset
                )


            val bugSize =
                bug.size *
                        resolvedSkin
                            .sizeMultiplier *
                        minOf(
                            width,
                            height
                        )


            val pixelX =
                bug.x * width

            val pixelY =
                bug.y * height


            val destination =
                RectF(

                    pixelX -
                            bugSize / 2f,

                    pixelY -
                            bugSize / 2f,

                    pixelX +
                            bugSize / 2f,

                    pixelY +
                            bugSize / 2f
                )


            drawBugBitmap(
                canvas = canvas,

                bitmap = bitmap,

                destination = destination,

                bug = bug,

                skin = resolvedSkin
            )
            if (
                resolvedSkin.customEnabled &&
                bug.type != BugType.GOLDEN
            ) {

                drawMood(canvas, destination, resolvedSkin.mood
                )
            }
        }
    }

    private fun drawBugBitmap(
        canvas: Canvas,
        bitmap: Bitmap,
        destination: RectF,
        bug: Bug,
        skin: ResolvedBugSkin
    ) {

        if (
            bug.type ==
            BugType.GOLDEN
        ) {

            canvas.drawBitmap(
                bitmap,
                null,
                destination,
                goldenBugPaint
            )

            return
        }

        when (
            skin.texture
        ) {

            BugTexture.ORIGINAL -> {

                canvas.drawBitmap(
                    bitmap,
                    null,
                    destination,
                    null
                )
            }

            BugTexture.TINT -> {

                customTintPaint
                    .colorFilter =

                    PorterDuffColorFilter(
                        skin.color,
                        PorterDuff.Mode.SRC_ATOP
                    )


                canvas.drawBitmap(
                    bitmap,
                    null,
                    destination,
                    customTintPaint
                )

                customTintPaint.colorFilter = null
            }


            BugTexture.GRADIENT -> {

                val layer =
                    canvas.saveLayer(
                        destination,
                        null
                    )


                canvas.drawBitmap(
                    bitmap,
                    null,
                    destination,
                    null
                )

                gradientPaint.shader =
                    LinearGradient(

                        destination.left,
                        destination.top,

                        destination.right,
                        destination.bottom,

                        skin.color,

                        lighterColor(
                            skin.color
                        ),

                        Shader.TileMode.CLAMP
                    )


                gradientPaint.xfermode =
                    PorterDuffXfermode(
                        PorterDuff.Mode.SRC_ATOP
                    )


                canvas.drawRect(
                    destination,
                    gradientPaint
                )

                gradientPaint.shader = null

                gradientPaint.xfermode = null

                canvas.restoreToCount(
                    layer
                )
            }
        }
    }

    private fun drawMood(
        canvas: Canvas,
        destination: RectF,
        mood: BugMood
    ) {

        val width =
            destination.width()

        val height =
            destination.height()


        when (mood) {

            BugMood.GOOD -> {

                moodPaint.color =
                    Color.rgb(76, 175, 80)


                moodPaint.strokeWidth =
                    (width * 0.06f).coerceAtLeast(3f)

                canvas.drawOval(
                    destination,
                    moodPaint
                )
            }


            BugMood.EVIL -> {

                val evilColor =
                    Color.rgb(244, 67, 54)

                moodPaint.color =
                    evilColor

                moodPaint.strokeWidth =
                    (width * 0.07f).coerceAtLeast(3f)


                canvas.drawOval(
                    destination,
                    moodPaint
                )


                moodDetailPaint.color =
                    evilColor


                moodDetailPaint.strokeWidth =
                    (width * 0.05f ).coerceAtLeast(3f)

                val centerX =
                    destination.centerX()

                val centerY =
                    destination.centerY()


                canvas.drawLine(

                    centerX - width * 0.20f,

                    centerY - height * 0.16f,

                    centerX - width * 0.05f,

                    centerY - height * 0.06f,

                    moodDetailPaint
                )


                canvas.drawLine(

                    centerX + width * 0.20f,

                    centerY - height * 0.16f,

                    centerX + width * 0.05f,

                    centerY - height * 0.06f,

                    moodDetailPaint
                )
            }
        }
    }

    private fun lighterColor(
        color: Int
    ): Int {

        return Color.rgb(

            (Color.red(color) + 255) / 2,

            (Color.green(color) + 255) / 2,

            (Color.blue(color) + 255) / 2
        )
    }


    override fun onTouchEvent(
        event: MotionEvent
    ): Boolean {

        if (event.action != MotionEvent.ACTION_DOWN) {
            return true
        }

        val touchX = event.x
        val touchY = event.y

        val currentBonus = bonus
        if (
            currentBonus != null &&
            isBonusHit(
                touchX,
                touchY,
                currentBonus
            )
        ) {
            bonus = null

            onBonusCollected?.invoke()

            invalidate()

            return true
        }

        for (bug in bugs.reversed()) {

            val resolvedSkin =
                BugSkinResolver.resolve(
                    bug.type,
                    skinPreset
                )

            val bugSize =
                bug.size *
                        resolvedSkin
                            .sizeMultiplier *
                        minOf(
                            width,
                            height
                        )


            val pixelX =
                bug.x * width

            val pixelY =
                bug.y * height


            val left =
                pixelX -
                        bugSize / 2f

            val top =
                pixelY -
                        bugSize / 2f

            val right =
                pixelX +
                        bugSize / 2f

            val bottom =
                pixelY +
                        bugSize / 2f

            if (
                touchX >= left &&
                touchX <= right &&
                touchY >= top &&
                touchY <= bottom
            ) {

                bugs.remove(bug)

                onBugHit?.invoke(bug)

                invalidate()

                return true
            }
        }


        onMiss?.invoke()

        return true
    }


    private fun isBonusHit(
        touchX: Float,
        touchY: Float,
        currentBonus: Bonus
    ): Boolean {
        val bonusSize =
            currentBonus.size *
                    minOf(width, height)

        val centerX =
            currentBonus.x * width

        val centerY =
            currentBonus.y * height

        val radius =
            bonusSize / 2f

        val dx =
            touchX - centerX

        val dy =
            touchY - centerY

        return dx * dx +
                dy * dy <=
                radius * radius
    }


    private fun getBitmap(
        resourceId: Int
    ): Bitmap {

        return bitmaps.getOrPut(resourceId) {

            BitmapFactory.decodeResource(
                resources,
                resourceId
            )
        }
    }


    override fun onDetachedFromWindow() {

        pauseGame()

        super.onDetachedFromWindow()
    }

    fun pauseGame() {

        running = false
    }

    fun resumeGame() {

        lastFrameTime = System.nanoTime()

        running = true

        invalidate()
    }

    fun setTilt(
        x: Float,
        y: Float
    ) {
        tiltX = x.coerceIn(-1f, 1f)
        tiltY = y.coerceIn(-1f, 1f)

        tiltEnabled = true
    }

    fun setSkinPreset(
        preset: BugSkinPreset
    ) {

        skinPreset =
            preset

        invalidate()
    }
    fun resetTilt() {
        tiltX = 0f
        tiltY = 0f

        tiltEnabled = false
    }
    fun getBugsSnapshot(): List<Bug> {

        return bugs.map {
            it.copy()
        }
    }

    fun restoreGame(
        savedBugs: List<Bug>,
        speedMultiplier: Float,
        bonusIntervalSeconds: Int
    ) {

        bugs.clear()

        bugs.addAll(
            savedBugs.map {
                it.copy()
            }
        )

        this.speedMultiplier =
            speedMultiplier

        this.bonusIntervalSeconds =
            bonusIntervalSeconds
                .coerceAtLeast(1)
                .toFloat()

        bonus = null

        bonusElapsedSeconds = 0f
        goldenBugElapsedSeconds = 0f

        lastFrameTime =
            System.nanoTime()

        running = true

        invalidate()
    }

}