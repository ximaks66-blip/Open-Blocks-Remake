package com.openblocks.feature.paint;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class PaintColorMathTest {
    @Test
    void cmykMixProducesPrimaryAndWhiteColors() {
        assertEquals(0xFFFFFF, PaintColorMath.mixCmyk(0.0F, 0.0F, 0.0F, 0.0F));
        assertEquals(0x00FF00, PaintColorMath.mixCmyk(1.0F, 0.0F, 1.0F, 0.0F));
        assertEquals(0x0000FF, PaintColorMath.mixCmyk(1.0F, 1.0F, 0.0F, 0.0F));
        assertEquals(0xFF0000, PaintColorMath.mixCmyk(0.0F, 1.0F, 1.0F, 0.0F));
        assertEquals(0x000000, PaintColorMath.mixCmyk(0.0F, 0.0F, 0.0F, 1.0F));
    }

    @Test
    void cmykMixClampsOutOfRangeInputs() {
        assertEquals(0xFFFFFF, PaintColorMath.mixCmyk(-1.0F, -0.5F, -2.0F, -0.1F));
        assertEquals(0x000000, PaintColorMath.mixCmyk(0.0F, 0.0F, 0.0F, 2.0F));
    }

    @Test
    void rgbBlendInterpolatesAndClampsWeight() {
        assertEquals(0xFF0000, PaintColorMath.mixRgb(0xFF0000, 0x0000FF, -0.5));
        assertEquals(0x0000FF, PaintColorMath.mixRgb(0xFF0000, 0x0000FF, 1.5));
        assertEquals(0x800080, PaintColorMath.mixRgb(0xFF0000, 0x0000FF, 0.5));
    }
}
