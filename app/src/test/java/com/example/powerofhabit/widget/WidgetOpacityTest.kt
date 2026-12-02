package com.example.powerofhabit.widget

import org.junit.Assert.assertEquals
import org.junit.Test

class WidgetOpacityTest {
    @Test
    fun default_keepsCurrentBackground() {
        assertEquals(WidgetPalette.dark.background, WidgetOpacity.apply(WidgetPalette.dark.background, WidgetOpacity.DEFAULT))
        assertEquals(WidgetPalette.light.background, WidgetOpacity.apply(WidgetPalette.light.background, WidgetOpacity.DEFAULT))
    }

    @Test
    fun extremes_andUnknownValue() {
        assertEquals(0f, WidgetOpacity.apply(WidgetPalette.dark.background, 0).alpha, 0f)
        assertEquals(1f, WidgetOpacity.apply(WidgetPalette.dark.background, WidgetOpacity.OPAQUE).alpha, 0f)
        assertEquals(1f, WidgetOpacity.apply(WidgetPalette.light.background, WidgetOpacity.OPAQUE).alpha, 0f)
        assertEquals(WidgetOpacity.DEFAULT, WidgetOpacity.normalize(33))
        assertEquals(6, WidgetOpacity.levels.size)
    }
}
