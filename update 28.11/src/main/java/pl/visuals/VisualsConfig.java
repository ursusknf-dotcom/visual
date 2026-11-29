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

    // combat
    public HitMarker hitMarker = new HitMarker();
    public DamageNumbers damageNumbers = new DamageNumbers();
    public Particles particles = new Particles();
    public TargetEsp targetEsp = new TargetEsp();
    public HitBubbles hitBubbles = new HitBubbles();
    public Kill kill = new Kill();
    public DeathEffect deathEffect = new DeathEffect();
    public TotemPop totemPop = new TotemPop();
    public HitColor hitColor = new HitColor();
    public ScreenFlash screenFlash = new ScreenFlash();
    // hud
    public HudStyle hudStyle = new HudStyle();
    public TargetHud targetHud = new TargetHud();
    public Watermark watermark = new Watermark();
    public Island island = new Island();
    public Potions potions = new Potions();
    public Combo combo = new Combo();
    public CooldownRing cooldownRing = new CooldownRing();
    public Crosshair crosshair = new Crosshair();
    // animations
    public Swing swing = new Swing();
    public HurtCam hurtCam = new HurtCam();
    // sound
    public HitSound hitSound = new HitSound();
    public HurtSound hurtSound = new HurtSound();
    // world
    public JumpCircles jumpCircles = new JumpCircles();
    public JumpParticles jumpParticles = new JumpParticles();
    public Ambient ambient = new Ambient();
    public Trails trails = new Trails();
    public Halo halo = new Halo();
    public ChinaHat chinaHat = new ChinaHat();
    public Fullbright fullbright = new Fullbright();
    // client
    public GuiCfg gui = new GuiCfg();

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
        public String style = "cross";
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

    public static class DamageNumbers {
        public boolean enabled = false;
        public String color = "#FFD84D";
        public int durationMs = 900;
        public int rise = 24;
        public boolean decimals = false;
    }

    public static class TargetEsp {
        public boolean enabled = false;
        public int durationMs = 3000;
    }

    public static class HudStyle {
        public boolean enabled = true;
        public String accent = "#4F8DFF";
        public int bgAlpha = 150;
        public boolean rounded = true;
    }

    public static class Watermark {
        public boolean enabled = false;
        public String text = "Hit Visuals";
        public boolean showFps = true;
        public int xPercent = 1;
        public int yPercent = 1;
    }

    public static class Island {
        public boolean enabled = false;
        public boolean showFps = true;
        public boolean showPing = true;
    }

    public static class Potions {
        public boolean enabled = false;
        public boolean right = false;
        public int yPercent = 30;
    }

    public static class Combo {
        public boolean enabled = false;
        public int timeoutMs = 2500;
        public boolean resetOnHurt = true;
        public int xPercent = 50;
        public int yPercent = 62;
        public int scale = 150;
        public String color = "#FFFFFF";
    }

    public static class CooldownRing {
        public boolean enabled = false;
        public int radius = 14;
        public int thickness = 2;
        public boolean hideWhenReady = true;
        public String color = "#4F8DFF";
    }

    public static class HurtCam {
        public boolean enabled = false;
    }

    public static class JumpCircles {
        public boolean enabled = false;
        public String particle = "minecraft:end_rod";
        public float radius = 0.6f;
        public int count = 24;
    }

    public static class JumpParticles {
        public boolean enabled = false;
        public String particle = "minecraft:cloud";
        public int count = 10;
    }

    public static class Ambient {
        public boolean enabled = false;
        public String particle = "minecraft:end_rod";
        public int rate = 2;
        public int radius = 10;
    }

    public static class Trails {
        public boolean enabled = false;
        public String particle = "minecraft:end_rod";
        public int count = 2;
    }

    public static class Halo {
        public boolean enabled = false;
        public String particle = "minecraft:end_rod";
        public float radius = 0.4f;
        public float height = 0.3f;
        public int points = 12;
    }

    public static class Fullbright {
        public boolean enabled = false;
    }

    public static class HitBubbles {
        public boolean enabled = false;
        public String particle = "minecraft:bubble_pop";
        public int count = 14;
        public float radius = 0.6f;
    }

    public static class DeathEffect {
        public boolean enabled = false;
        public String style = "helix"; // burst, ring, helix, rise
        public String particle = "minecraft:flame";
        public int count = 40;
    }

    public static class TotemPop {
        public boolean enabled = false;
        public String particle = "minecraft:totem_of_undying";
        public int count = 30;
        public boolean soundEnabled = true;
        public String sound = "minecraft:entity.player.levelup";
        public float volume = 1.0f;
        public boolean own = true;
    }

    public static class Swing {
        public boolean enabled = false;
        public int duration = 12;
    }

    public static class HurtSound {
        public boolean enabled = false;
        public String sound = "minecraft:entity.arrow.hit_player";
        public float volume = 1.0f;
        public float pitch = 1.0f;
        public float pitchVariation = 0.1f;
    }

    public static class ChinaHat {
        public boolean enabled = false;
        public String particle = "minecraft:end_rod";
        public float radius = 0.6f;
        public float height = 0.4f;
        public int rings = 4;
    }

    public static class GuiCfg {
        public String layout = "cards";
        public String accent = "#4F8DFF";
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

    private static Path slotFile(int n) {
        return FabricLoader.getInstance().getConfigDir().resolve("hitvisuals_slot" + n + ".json");
    }

    public static void saveSlot(int n) {
        try (Writer w = Files.newBufferedWriter(slotFile(n))) {
            GSON.toJson(get(), w);
        } catch (Exception e) {
            System.err.println("[HitVisuals] Nie udalo sie zapisac slotu: " + e);
        }
    }

    public static boolean loadSlot(int n) {
        Path p = slotFile(n);
        if (!Files.exists(p)) return false;
        try (Reader r = Files.newBufferedReader(p)) {
            VisualsConfig loaded = GSON.fromJson(r, VisualsConfig.class);
            if (loaded == null) return false;
            instance = loaded;
            save();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static int hudAccent() {
        HudStyle s = get().hudStyle;
        return s.enabled ? rgb(s.accent, 0x4F8DFF) : 0x4F8DFF;
    }

    public static int hudBgAlpha() {
        HudStyle s = get().hudStyle;
        return s.enabled ? s.bgAlpha : 150;
    }

    public static int hudRadius() {
        HudStyle s = get().hudStyle;
        return (s.enabled && !s.rounded) ? 0 : 4;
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
