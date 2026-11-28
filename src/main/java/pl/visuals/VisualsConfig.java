package pl.visuals;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public class VisualsConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("visuals.json");
    private static VisualsConfig instance;

    public boolean enabled = true;
    public HitColor hitColor = new HitColor();
    public HitSound hitSound = new HitSound();
    public Particles particles = new Particles();
    public HitMarker hitMarker = new HitMarker();
    public ScreenFlash screenFlash = new ScreenFlash();
    public Crosshair crosshair = new Crosshair();
    public TargetHud targetHud = new TargetHud();
    public Kill kill = new Kill();

    public static class HitColor {
        public boolean enabled = true;
        public String color = "#FF0000";
        public int alpha = 178;
    }

    public static class HitSound {
        public boolean enabled = true;
        public String sound = "minecraft:entity.experience_orb.pickup";
        public float volume = 1.0f;
        public float pitch = 1.2f;
        public float pitchVariation = 0.1f;
    }

    public static class Particles {
        public boolean enabled = true;
        public String particle = "minecraft:crit";
        public int count = 8;
        public float spread = 0.5f;
        public float speed = 0.15f;
    }

    public static class HitMarker {
        public boolean enabled = true;
        public String color = "#FFFFFF";
        public int alpha = 255;
        public int durationMs = 250;
        public int size = 5;
        public int gap = 3;
        public int expand = 4;
        public int thickness = 1;
    }

    public static class ScreenFlash {
        public boolean enabled = false;
        public String color = "#FF0000";
        public int alpha = 60;
        public int durationMs = 150;
    }

    public static class Crosshair {
        public boolean enabled = false;
        public boolean hideVanilla = true;
        public String style = "cross"; // cross, dot, cross_dot, circle, square
        public String color = "#00FF88";
        public int alpha = 255;
        public boolean outline = true;
        public String outlineColor = "#000000";
        public int size = 5;
        public int gap = 3;
        public int thickness = 1;
        public boolean dynamic = true;
        public int dynamicAmount = 4;
        public boolean colorOnTarget = true;
        public String targetColor = "#FF3333";
    }

    public static class TargetHud {
        public boolean enabled = true;
        public boolean showOnLook = true;
        public int timeoutMs = 3000;
        public int xPercent = 52;
        public int yPercent = 50;
        public int scale = 100;
        public boolean showName = true;
        public boolean showHealthText = true;
        public boolean showArmor = true;
        public boolean gradientBar = true;
        public boolean animateBar = true;
        public String barColor = "#55FF55";
        public String backgroundColor = "#000000";
        public int backgroundAlpha = 150;
        public String textColor = "#FFFFFF";
    }

    public static class Kill {
        public boolean enabled = true;
        public boolean soundEnabled = true;
        public String sound = "minecraft:entity.player.levelup";
        public float volume = 1.0f;
        public float pitch = 1.0f;
        public boolean particlesEnabled = true;
        public String particle = "minecraft:totem_of_undying";
        public int count = 25;
        public String markerColor = "#FF3333";
        public boolean flashEnabled = false;
        public String flashColor = "#FFFFFF";
        public int flashAlpha = 40;
        public int flashDurationMs = 200;
    }

    public static VisualsConfig get() {
        if (instance == null) reload();
        return instance;
    }

    public static void reload() {
        VisualsConfig loaded = null;
        if (Files.exists(FILE)) {
            try (Reader r = Files.newBufferedReader(FILE)) {
                loaded = GSON.fromJson(r, VisualsConfig.class);
            } catch (Exception e) {
                System.err.println("[HitVisuals] Blad w visuals.json, uzywam domyslnych: " + e);
            }
        }
        if (loaded == null) {
            loaded = new VisualsConfig();
            if (!Files.exists(FILE)) {
                instance = loaded;
                save();
            }
        }
        instance = loaded;
    }

    public static void reset() {
        instance = new VisualsConfig();
        save();
    }

    public static void save() {
        if (instance == null) return;
        try (Writer w = Files.newBufferedWriter(FILE)) {
            GSON.toJson(instance, w);
        } catch (Exception e) {
            System.err.println("[HitVisuals] Nie udalo sie zapisac configu: " + e);
        }
    }

    public static int rgb(String hex, int fallback) {
        try {
            return Integer.parseInt(hex.replace("#", "").trim(), 16) & 0xFFFFFF;
        } catch (Exception e) {
            return fallback;
        }
    }

    public static int argb(String hex, int alpha, int fallback) {
        int a = Math.max(0, Math.min(255, alpha));
        return (a << 24) | rgb(hex, fallback);
    }

    public static int hsvToRgb(float h, float s, float v) {
        float hh = (h >= 1f ? 0f : Math.max(0f, h)) * 6f;
        int i = (int) hh;
        float f = hh - i;
        float p = v * (1 - s), q = v * (1 - s * f), t = v * (1 - s * (1 - f));
        float r, g, b;
        switch (i % 6) {
            case 0: r = v; g = t; b = p; break;
            case 1: r = q; g = v; b = p; break;
            case 2: r = p; g = v; b = t; break;
            case 3: r = p; g = q; b = v; break;
            case 4: r = t; g = p; b = v; break;
            default: r = v; g = p; b = q; break;
        }
        return (Math.round(r * 255) << 16) | (Math.round(g * 255) << 8) | Math.round(b * 255);
    }

    public static float[] rgbToHsv(int rgb) {
        float r = ((rgb >> 16) & 255) / 255f, g = ((rgb >> 8) & 255) / 255f, b = (rgb & 255) / 255f;
        float max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b));
        float d = max - min, h;
        if (d == 0) h = 0;
        else if (max == r) h = ((g - b) / d) % 6;
        else if (max == g) h = (b - r) / d + 2;
        else h = (r - g) / d + 4;
        h /= 6f;
        if (h < 0) h += 1f;
        return new float[]{h, max == 0 ? 0 : d / max, max};
    }
}
