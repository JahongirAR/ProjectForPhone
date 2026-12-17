package com.example.projectforphone

import android.content.Context
import android.util.AttributeSet
import android.widget.GridLayout

class AccessibleGridLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : GridLayout(context, attrs, defStyleAttr) {

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }
}