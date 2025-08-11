package com.pretend.yu.number.drawingboard

import android.app.Application

class DrawingApp : Application() {
    companion object {
        var mirrorImage = 0

        //图片列表
        val imageList = listOf(
            R.drawable.ic_img_5002,
            R.drawable.ic_img_5011,
            R.drawable.ic_img_5025,
            R.drawable.ic_img_5036,
            R.drawable.ic_img_4809,
            R.drawable.ic_img_4841,
            R.drawable.ic_img_4857,
            R.drawable.ic_img_4910,
            R.drawable.ic_img_4925,
            R.drawable.ic_img_4937,
        )
    }

    override fun onCreate() {
        super.onCreate()
    }
}