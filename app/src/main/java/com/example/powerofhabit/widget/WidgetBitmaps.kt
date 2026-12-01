package com.example.powerofhabit.widget

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF

/**
 * Glance가 직접 못 그리는 모양(고리 · 꺾은선)을 **흰색 한 색** 비트맵으로 그린다.
 * 색은 비트맵에 굽지 않고 Glance `ColorFilter.tint(낮/밤 ColorProvider)`로 입힌다 — 그래서 시스템 낮/밤이 바뀌어도
 * 다시 그리지 않고 색이 따라간다(API 31+ · 31 미만은 그릴 때의 낮/밤).
 *
 * 비트맵은 RemoteViews로 넘어가므로 작게 유지한다(고리 ≤ 160px · 꺾은선 ≤ 480×200px).
 */
object WidgetBitmaps {

    /** 고리. [fraction] 0..1 만큼 12시 방향에서 시계 방향으로. 1이면 닫힌 원(트랙용). */
    fun ring(sizePx: Int, strokePx: Float, fraction: Float): Bitmap {
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val f = fraction.coerceIn(0f, 1f)
        if (f <= 0f) return bmp
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = strokePx
            strokeCap = if (f >= 1f) Paint.Cap.BUTT else Paint.Cap.ROUND
            color = android.graphics.Color.WHITE
        }
        val inset = strokePx / 2f + 1f
        val rect = RectF(inset, inset, sizePx - inset, sizePx - inset)
        Canvas(bmp).drawArc(rect, -90f, 360f * f, false, paint)
        return bmp
    }

    /**
     * 꺾은선. [values]는 0..100(점수). 왼쪽 = 오래된 값. 선만 그린다(축 · 글자는 Glance Text).
     * 값이 하나뿐이면 가로선.
     */
    fun line(widthPx: Int, heightPx: Int, strokePx: Float, values: List<Float>): Bitmap {
        val bmp = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        if (values.isEmpty()) return bmp
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = strokePx
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            color = android.graphics.Color.WHITE
        }
        val pad = strokePx
        val w = widthPx - 2 * pad
        val h = heightPx - 2 * pad
        fun x(i: Int) = pad + if (values.size == 1) w / 2f else w * i / (values.size - 1)
        fun y(v: Float) = pad + h * (1f - (v.coerceIn(0f, 100f) / 100f))
        val path = Path()
        if (values.size == 1) {
            path.moveTo(pad, y(values[0])); path.lineTo(pad + w, y(values[0]))
        } else {
            values.forEachIndexed { i, v -> if (i == 0) path.moveTo(x(i), y(v)) else path.lineTo(x(i), y(v)) }
        }
        Canvas(bmp).drawPath(path, paint)
        return bmp
    }

    /** 가로 눈금선(0 · 50 · 100 등). [levels]는 0..100. */
    fun gridLines(widthPx: Int, heightPx: Int, strokePx: Float, levels: List<Float>): Bitmap {
        val bmp = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val paint = Paint().apply { style = Paint.Style.STROKE; strokeWidth = strokePx; color = android.graphics.Color.WHITE }
        val c = Canvas(bmp)
        val pad = 3f
        for (lv in levels) {
            val y = pad + (heightPx - 2 * pad) * (1f - lv / 100f)
            c.drawLine(0f, y, widthPx.toFloat(), y, paint)
        }
        return bmp
    }
}
