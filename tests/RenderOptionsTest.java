package com.jeremykenedy.pulsecircuit;
public final class RenderOptionsTest {
    public static void main(String[] args) {
        for (int k = 0; k < RenderOptions.KEYS.length; k++) {
            for (int n = 0; n < RenderOptions.VALUES[k].length; n++) {
                String value = RenderOptions.VALUES[k][n];
                assert RenderOptions.supported(RenderOptions.KEYS[k], value);
                assert RenderOptions.index(k, value) == n;
            }
            assert RenderOptions.index(k, "invalid") == RenderOptions.index(k, RenderOptions.DEFAULTS[k]);
            assert !RenderOptions.supported(RenderOptions.KEYS[k], "invalid");
            assert !RenderOptions.supported(RenderOptions.KEYS[k], null);
        }
        assert !RenderOptions.supported(null, "drift");
        assert !RenderOptions.supported("unknown", "drift");
        System.out.println("Render controls accept every choice and recover invalid preferences.");
    }
}
