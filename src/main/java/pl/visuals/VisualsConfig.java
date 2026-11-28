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

    public static class HitColor {
        public boolean enabled = true;
        public String color = "#FF0000";   // kolor nakładki na trafionym mobie/graczu
        public int alpha = 178;            // 0-255 (domyslnie w grze ok. 178)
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
        public int size = 5;       // dlugosc ramienia
        public int gap = 3;        // odstep od srodka
        public int expand = 4;     // o ile ramiona sie rozjezdzaja w animacji
        public int thickness = 1;
    }

    public static class ScreenFlash {
        public boolean enabled = false;
        public String color = "#FF0000";
        public int alpha = 60;
        public int durationMs = 150;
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
            if (!Files.exists(FILE)) save(loaded);
        }
        instance = loaded;
    }

    private static void save(VisualsConfig cfg) {
        try (Writer w = Files.newBufferedWriter(FILE)) {
            GSON.toJson(cfg, w);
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
}
