package com.jeremykenedy.pulsecircuit;
import org.junit.Test;
import static org.junit.Assert.*;
public class RenderOptionsCoverageTest {
    @Test public void allChoicesAndFallbacks() throws Exception {
        java.lang.reflect.Constructor<RenderOptions> constructor = RenderOptions.class.getDeclaredConstructor();
        constructor.setAccessible(true); constructor.newInstance();
        for (int k = 0; k < RenderOptions.KEYS.length; k++) {
            for (int n = 0; n < RenderOptions.VALUES[k].length; n++) {
                assertTrue(RenderOptions.supported(RenderOptions.KEYS[k], RenderOptions.VALUES[k][n]));
                assertEquals(n, RenderOptions.index(k, RenderOptions.VALUES[k][n]));
            }
            assertFalse(RenderOptions.supported(RenderOptions.KEYS[k], "invalid"));
            assertEquals(RenderOptions.index(k, RenderOptions.DEFAULTS[k]), RenderOptions.index(k, "invalid"));
        }
        assertFalse(RenderOptions.supported("unknown", "invalid"));
    }
}
