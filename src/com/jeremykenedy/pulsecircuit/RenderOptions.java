package com.jeremykenedy.pulsecircuit;

public final class RenderOptions {
    public static final String[] KEYS = {"scene_depth", "camera", "bloom", "trail", "render_quality", "frame_rate"};
    public static final String[] TITLES = {"Scene depth", "Camera motion", "Light bloom", "Pulse trail length", "Render detail", "Frame rate"};
    public static final String[][] VALUES = {{"shallow", "layered", "deep"}, {"still", "drift", "travel"},
        {"off", "soft", "bright"}, {"short", "balanced", "long"}, {"efficient", "balanced", "high", "ultra"}, {"24", "30", "60"}};
    public static final String[][] LABELS = {{"Shallow", "Layered", "Deep"}, {"Still", "Gentle drift", "Travel"},
        {"Off", "Soft", "Bright"}, {"Short", "Balanced", "Long"}, {"Efficient", "Balanced", "High", "Ultra"}, {"24 fps", "30 fps", "60 fps"}};
    public static final String[] DEFAULTS = {"layered", "drift", "soft", "balanced", "balanced", "30"};

    private RenderOptions() {}

    public static int index(int setting, String value) {
        for (int i = 0; i < VALUES[setting].length; i++) {
            if (VALUES[setting][i].equals(value)) return i;
        }
        return java.util.Arrays.asList(VALUES[setting]).indexOf(DEFAULTS[setting]);
    }

    public static boolean supported(String key, String value) {
        for (int k = 0; k < KEYS.length; k++) {
            if (KEYS[k].equals(key)) {
                for (String choice : VALUES[k]) if (choice.equals(value)) return true;
            }
        }
        return false;
    }
}
