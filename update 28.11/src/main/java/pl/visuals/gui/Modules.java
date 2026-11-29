package pl.visuals.gui;

import pl.visuals.Presets;
import pl.visuals.VisualsConfig;
import pl.visuals.gui.Rows.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import java.util.function.Supplier;

public class Modules {

    private static ModuleDef mod(String id, String name, String cat, String desc,
                                 BooleanSupplier g, Consumer<Boolean> s, Row... rows) {
        return new ModuleDef(id, name, cat, desc, g, s, Arrays.asList(rows), false);
    }

    private static ModuleDef always(String id, String name, String cat, String desc, Row... rows) {
        return new ModuleDef(id, name, cat, desc, () -> true, v -> {
        }, Arrays.asList(rows), true);
    }

    private static Header hd(String t) {
        return new Header(t);
    }

    private static Info info(String t) {
        return new Info(t);
    }

    private static Toggle tg(String l, BooleanSupplier g, Consumer<Boolean> s) {
        return new Toggle(l, g, s);
    }

    private static Slider sl(String l, double min, double max, boolean integer, String suffix,
                             DoubleSupplier g, DoubleConsumer s) {
        return new Slider(l, min, max, integer, suffix, g, s);
    }

    private static ColorRow col(String l, Supplier<String> g, Consumer<String> s) {
        return new ColorRow(l, g, s);
    }

    private static Cycle cy(String l, String[] list, Supplier<String> g, Consumer<String> s) {
        return new Cycle(l, list, g, s, null);
    }

    private static Cycle snd(String l, Supplier<String> g, Consumer<String> s) {
        return new Cycle(l, Presets.SOUNDS, g, s, id -> Presets.playSound(id, 1f, 1f));
    }

    public static List<ModuleDef> build(VisualsConfig cfg, Runnable refresh) {
        List<ModuleDef> l = new ArrayList<>();

        // ---------------- COMBAT ----------------
        VisualsConfig.HitMarker hm = cfg.hitMarker;
        l.add(mod("hitmarker", "Hit Marker", "Combat", "Animated X on your crosshair when you hit.",
                () -> hm.enabled, v -> hm.enabled = v,
                col("Color", () -> hm.color, v -> hm.color = v),
                sl("Alpha", 0, 255, true, "", () -> hm.alpha, v -> hm.alpha = (int) v),
                sl("Size", 1, 12, true, "", () -> hm.size, v -> hm.size = (int) v),
                sl("Gap", 0, 10, true, "", () -> hm.gap, v -> hm.gap = (int) v),
                sl("Expand animation", 0, 12, true, "", () -> hm.expand, v -> hm.expand = (int) v),
                sl("Thickness", 1, 3, true, "", () -> hm.thickness, v -> hm.thickness = (int) v),
                sl("Duration", 50, 1000, true, " ms", () -> hm.durationMs, v -> hm.durationMs = (int) v)));

        VisualsConfig.DamageNumbers dn = cfg.damageNumbers;
        l.add(mod("damage", "Damage Numbers", "Combat", "Floating damage numbers above your crosshair.",
                () -> dn.enabled, v -> dn.enabled = v,
                col("Color", () -> dn.color, v -> dn.color = v),
                sl("Duration", 300, 2000, true, " ms", () -> dn.durationMs, v -> dn.durationMs = (int) v),
                sl("Rise distance", 5, 60, true, " px", () -> dn.rise, v -> dn.rise = (int) v),
                tg("Show decimals", () -> dn.decimals, v -> dn.decimals = v)));

        VisualsConfig.Particles pt = cfg.particles;
        l.add(mod("hitparticles", "Hit Particles", "Combat", "Particles spawned on the target.",
                () -> pt.enabled, v -> pt.enabled = v,
                cy("Particle", Presets.PARTICLES, () -> pt.particle, v -> pt.particle = v),
                sl("Count", 0, 40, true, "", () -> pt.count, v -> pt.count = (int) v),
                sl("Spread", 0, 2, false, "", () -> pt.spread, v -> pt.spread = (float) v),
                sl("Speed", 0, 0.5, false, "", () -> pt.speed, v -> pt.speed = (float) v)));

        VisualsConfig.HitBubbles hb = cfg.hitBubbles;
        l.add(mod("hitbubbles", "Hit Bubbles", "Combat", "Sphere of bubbles bursting from the target.",
                () -> hb.enabled, v -> hb.enabled = v,
                cy("Particle", Presets.PARTICLES, () -> hb.particle, v -> hb.particle = v),
                sl("Count", 1, 40, true, "", () -> hb.count, v -> hb.count = (int) v),
                sl("Radius", 0.2, 2, false, "", () -> hb.radius, v -> hb.radius = (float) v)));

        VisualsConfig.TargetEsp esp = cfg.targetEsp;
        l.add(mod("targetesp", "Target ESP", "Combat", "Glow outline on the player you hit.",
                () -> esp.enabled, v -> esp.enabled = v,
                info("Shows a glow outline on your target."),
                sl("Glow time", 500, 10000, true, " ms", () -> esp.durationMs, v -> esp.durationMs = (int) v)));

        VisualsConfig.Kill k = cfg.kill;
        l.add(mod("killeffect", "Kill Effect", "Combat", "Sound, particles and marker when you kill.",
                () -> k.enabled, v -> k.enabled = v,
                col("Kill marker color", () -> k.markerColor, v -> k.markerColor = v),
                hd("Sound"),
                tg("Sound enabled", () -> k.soundEnabled, v -> k.soundEnabled = v),
                snd("Sound", () -> k.sound, v -> k.sound = v),
                sl("Volume", 0, 2, false, "", () -> k.volume, v -> k.volume = (float) v),
                sl("Pitch", 0.5, 2, false, "", () -> k.pitch, v -> k.pitch = (float) v),
                hd("Particles"),
                tg("Particles enabled", () -> k.particlesEnabled, v -> k.particlesEnabled = v),
                cy("Particle", Presets.PARTICLES, () -> k.particle, v -> k.particle = v),
                sl("Count", 0, 80, true, "", () -> k.count, v -> k.count = (int) v),
                hd("Flash"),
                tg("Flash enabled", () -> k.flashEnabled, v -> k.flashEnabled = v),
                col("Flash color", () -> k.flashColor, v -> k.flashColor = v),
                sl("Flash alpha", 0, 255, true, "", () -> k.flashAlpha, v -> k.flashAlpha = (int) v),
                sl("Flash duration", 50, 800, true, " ms", () -> k.flashDurationMs, v -> k.flashDurationMs = (int) v)));

        VisualsConfig.DeathEffect de = cfg.deathEffect;
        l.add(mod("deatheffect", "Death Effect", "Combat", "Particle show where your target dies.",
                () -> de.enabled, v -> de.enabled = v,
                cy("Style", Presets.DEATH_STYLES, () -> de.style, v -> de.style = v),
                cy("Particle", Presets.PARTICLES, () -> de.particle, v -> de.particle = v),
                sl("Count", 5, 100, true, "", () -> de.count, v -> de.count = (int) v)));

        VisualsConfig.TotemPop tp = cfg.totemPop;
        l.add(mod("totempop", "Totem Pop", "Combat", "Extra effect when someone pops a totem.",
                () -> tp.enabled, v -> tp.enabled = v,
                tg("Also for me", () -> tp.own, v -> tp.own = v),
                cy("Particle", Presets.PARTICLES, () -> tp.particle, v -> tp.particle = v),
                sl("Count", 5, 100, true, "", () -> tp.count, v -> tp.count = (int) v),
                tg("Sound enabled", () -> tp.soundEnabled, v -> tp.soundEnabled = v),
                snd("Sound", () -> tp.sound, v -> tp.sound = v),
                sl("Volume", 0, 2, false, "", () -> tp.volume, v -> tp.volume = (float) v)));

        VisualsConfig.HitColor hc = cfg.hitColor;
        l.add(mod("hitcolor", "Hit Color", "Combat", "Custom color of the red hurt overlay.",
                () -> hc.enabled, v -> hc.enabled = v,
                col("Color", () -> hc.color, v -> hc.color = v),
                sl("Alpha", 0, 255, true, "", () -> hc.alpha, v -> hc.alpha = (int) v)));

        VisualsConfig.ScreenFlash sf = cfg.screenFlash;
        l.add(mod("screenflash", "Screen Flash", "Combat", "Short color flash on every hit.",
                () -> sf.enabled, v -> sf.enabled = v,
                col("Color", () -> sf.color, v -> sf.color = v),
                sl("Alpha", 0, 255, true, "", () -> sf.alpha, v -> sf.alpha = (int) v),
                sl("Duration", 50, 600, true, " ms", () -> sf.durationMs, v -> sf.durationMs = (int) v)));

        // ---------------- HUD ----------------
        VisualsConfig.HudStyle hs = cfg.hudStyle;
        l.add(always("hudstyle", "HUD Style", "HUD", "Accent color and look for HUD modules.",
                col("Accent color", () -> hs.accent, v -> hs.accent = v),
                sl("Background alpha", 0, 255, true, "", () -> hs.bgAlpha, v -> hs.bgAlpha = (int) v),
                tg("Rounded corners", () -> hs.rounded, v -> hs.rounded = v)));

        VisualsConfig.TargetHud th = cfg.targetHud;
        l.add(mod("targethud", "Target HUD", "HUD", "Name, health and armor of your target.",
                () -> th.enabled, v -> th.enabled = v,
                tg("Show when looking at it", () -> th.showOnLook, v -> th.showOnLook = v),
                sl("Stay after hit", 500, 10000, true, " ms", () -> th.timeoutMs, v -> th.timeoutMs = (int) v),
                hd("Position"),
                sl("X", 0, 100, true, "%", () -> th.xPercent, v -> th.xPercent = (int) v),
                sl("Y", 0, 100, true, "%", () -> th.yPercent, v -> th.yPercent = (int) v),
                sl("Scale", 50, 200, true, "%", () -> th.scale, v -> th.scale = (int) v),
                hd("Content"),
                tg("Show name", () -> th.showName, v -> th.showName = v),
                tg("Show health text", () -> th.showHealthText, v -> th.showHealthText = v),
                tg("Show armor", () -> th.showArmor, v -> th.showArmor = v),
                tg("Animated bar", () -> th.animateBar, v -> th.animateBar = v),
                hd("Colors"),
                tg("Gradient bar", () -> th.gradientBar, v -> th.gradientBar = v),
                col("Bar color", () -> th.barColor, v -> th.barColor = v),
                col("Background", () -> th.backgroundColor, v -> th.backgroundColor = v),
                sl("Background alpha", 0, 255, true, "", () -> th.backgroundAlpha, v -> th.backgroundAlpha = (int) v),
                col("Text color", () -> th.textColor, v -> th.textColor = v)));

        VisualsConfig.Watermark wm = cfg.watermark;
        l.add(mod("watermark", "Watermark", "HUD", "Small label with your FPS.",
                () -> wm.enabled, v -> wm.enabled = v,
                tg("Show FPS", () -> wm.showFps, v -> wm.showFps = v),
                sl("X", 0, 100, true, "%", () -> wm.xPercent, v -> wm.xPercent = (int) v),
                sl("Y", 0, 100, true, "%", () -> wm.yPercent, v -> wm.yPercent = (int) v),
                info("Change the text in visuals.json (watermark.text).")));

        VisualsConfig.Island isl = cfg.island;
        l.add(mod("island", "Dynamic Island", "HUD", "Pill at the top that shows FPS, combo or target.",
                () -> isl.enabled, v -> isl.enabled = v,
                tg("Show FPS", () -> isl.showFps, v -> isl.showFps = v),
                tg("Show ping", () -> isl.showPing, v -> isl.showPing = v)));

        VisualsConfig.Potions po = cfg.potions;
        l.add(mod("potions", "Potions", "HUD", "List of your active effects with timers.",
                () -> po.enabled, v -> po.enabled = v,
                tg("Right side", () -> po.right, v -> po.right = v),
                sl("Y", 0, 100, true, "%", () -> po.yPercent, v -> po.yPercent = (int) v)));

        VisualsConfig.Combo cb = cfg.combo;
        l.add(mod("combo", "Combo Counter", "HUD", "Counts your hits in a row.",
                () -> cb.enabled, v -> cb.enabled = v,
                sl("Reset after", 500, 6000, true, " ms", () -> cb.timeoutMs, v -> cb.timeoutMs = (int) v),
                tg("Reset when hurt", () -> cb.resetOnHurt, v -> cb.resetOnHurt = v),
                sl("X", 0, 100, true, "%", () -> cb.xPercent, v -> cb.xPercent = (int) v),
                sl("Y", 0, 100, true, "%", () -> cb.yPercent, v -> cb.yPercent = (int) v),
                sl("Scale", 50, 300, true, "%", () -> cb.scale, v -> cb.scale = (int) v),
                col("Color", () -> cb.color, v -> cb.color = v)));

        VisualsConfig.CooldownRing cr = cfg.cooldownRing;
        l.add(mod("cooldownring", "Cooldown Ring", "HUD", "Attack cooldown ring around the crosshair.",
                () -> cr.enabled, v -> cr.enabled = v,
                col("Color", () -> cr.color, v -> cr.color = v),
                sl("Radius", 6, 30, true, "", () -> cr.radius, v -> cr.radius = (int) v),
                sl("Thickness", 1, 3, true, "", () -> cr.thickness, v -> cr.thickness = (int) v),
                tg("Hide when ready", () -> cr.hideWhenReady, v -> cr.hideWhenReady = v)));

        VisualsConfig.Crosshair c = cfg.crosshair;
        l.add(mod("crosshair", "Crosshair", "HUD", "Fully custom crosshair.",
                () -> c.enabled, v -> c.enabled = v,
                tg("Hide vanilla crosshair", () -> c.hideVanilla, v -> c.hideVanilla = v),
                cy("Style", Presets.CROSSHAIRS, () -> c.style, v -> c.style = v),
                col("Color", () -> c.color, v -> c.color = v),
                sl("Alpha", 0, 255, true, "", () -> c.alpha, v -> c.alpha = (int) v),
                sl("Size", 1, 20, true, "", () -> c.size, v -> c.size = (int) v),
                sl("Gap", 0, 15, true, "", () -> c.gap, v -> c.gap = (int) v),
                sl("Thickness", 1, 4, true, "", () -> c.thickness, v -> c.thickness = (int) v),
                hd("Outline"),
                tg("Outline", () -> c.outline, v -> c.outline = v),
                col("Outline color", () -> c.outlineColor, v -> c.outlineColor = v),
                hd("Dynamic"),
                tg("Spread when moving", () -> c.dynamic, v -> c.dynamic = v),
                sl("Spread amount", 0, 12, true, "", () -> c.dynamicAmount, v -> c.dynamicAmount = (int) v),
                tg("Color on target", () -> c.colorOnTarget, v -> c.colorOnTarget = v),
                col("Target color", () -> c.targetColor, v -> c.targetColor = v)));

        // ---------------- ANIMATIONS ----------------
        VisualsConfig.Swing sw = cfg.swing;
        l.add(mod("swing", "Swing Animations", "Animations", "Changes how long your arm swing lasts.",
                () -> sw.enabled, v -> sw.enabled = v,
                sl("Swing duration", 2, 24, true, " ticks", () -> sw.duration, v -> sw.duration = (int) v),
                info("Vanilla is 6 ticks. Higher is slower.")));

        VisualsConfig.HurtCam hc2 = cfg.hurtCam;
        l.add(mod("hurtcam", "Hurt Cam", "Animations", "Removes the camera shake when you get hit.",
                () -> hc2.enabled, v -> hc2.enabled = v,
                info("When enabled, the camera no longer tilts on damage.")));

        // ---------------- SOUND ----------------
        VisualsConfig.HitSound hsd = cfg.hitSound;
        l.add(mod("hitsounds", "Hit Sounds", "Sound", "Custom sound on every hit.",
                () -> hsd.enabled, v -> hsd.enabled = v,
                snd("Sound", () -> hsd.sound, v -> hsd.sound = v),
                sl("Volume", 0, 2, false, "", () -> hsd.volume, v -> hsd.volume = (float) v),
                sl("Pitch", 0.5, 2, false, "", () -> hsd.pitch, v -> hsd.pitch = (float) v),
                sl("Pitch variation", 0, 0.5, false, "", () -> hsd.pitchVariation, v -> hsd.pitchVariation = (float) v)));

        VisualsConfig.HurtSound hu = cfg.hurtSound;
        l.add(mod("hurtsounds", "Hurt Sounds", "Sound", "Custom sound whenever YOU get hit.",
                () -> hu.enabled, v -> hu.enabled = v,
                snd("Sound", () -> hu.sound, v -> hu.sound = v),
                sl("Volume", 0, 2, false, "", () -> hu.volume, v -> hu.volume = (float) v),
                sl("Pitch", 0.5, 2, false, "", () -> hu.pitch, v -> hu.pitch = (float) v),
                sl("Pitch variation", 0, 0.5, false, "", () -> hu.pitchVariation, v -> hu.pitchVariation = (float) v)));

        // ---------------- WORLD ----------------
        VisualsConfig.JumpCircles jc = cfg.jumpCircles;
        l.add(mod("jumpcircles", "Jump Circles", "World", "Particle ring when you jump.",
                () -> jc.enabled, v -> jc.enabled = v,
                cy("Particle", Presets.PARTICLES, () -> jc.particle, v -> jc.particle = v),
                sl("Radius", 0.2, 2, false, "", () -> jc.radius, v -> jc.radius = (float) v),
                sl("Count", 6, 60, true, "", () -> jc.count, v -> jc.count = (int) v)));

        VisualsConfig.JumpParticles jp = cfg.jumpParticles;
        l.add(mod("jumpparticles", "Jump Particles", "World", "Particle burst when you jump.",
                () -> jp.enabled, v -> jp.enabled = v,
                cy("Particle", Presets.PARTICLES, () -> jp.particle, v -> jp.particle = v),
                sl("Count", 1, 40, true, "", () -> jp.count, v -> jp.count = (int) v)));

        VisualsConfig.Ambient am = cfg.ambient;
        l.add(mod("ambient", "Ambient Particles", "World", "Floating particles around you.",
                () -> am.enabled, v -> am.enabled = v,
                cy("Particle", Presets.PARTICLES, () -> am.particle, v -> am.particle = v),
                sl("Amount per tick", 1, 10, true, "", () -> am.rate, v -> am.rate = (int) v),
                sl("Radius", 3, 20, true, "", () -> am.radius, v -> am.radius = (int) v)));

        VisualsConfig.Trails tr = cfg.trails;
        l.add(mod("trails", "Trails", "World", "Particle trail behind you when moving.",
                () -> tr.enabled, v -> tr.enabled = v,
                cy("Particle", Presets.PARTICLES, () -> tr.particle, v -> tr.particle = v),
                sl("Count", 1, 10, true, "", () -> tr.count, v -> tr.count = (int) v)));

        VisualsConfig.Halo ha = cfg.halo;
        l.add(mod("halo", "Halo", "World", "Ring of particles above your head.",
                () -> ha.enabled, v -> ha.enabled = v,
                cy("Particle", Presets.PARTICLES, () -> ha.particle, v -> ha.particle = v),
                sl("Radius", 0.2, 1, false, "", () -> ha.radius, v -> ha.radius = (float) v),
                sl("Height", 0, 1, false, "", () -> ha.height, v -> ha.height = (float) v),
                sl("Points", 4, 30, true, "", () -> ha.points, v -> ha.points = (int) v),
                info("Visible in third person.")));

        VisualsConfig.ChinaHat ch = cfg.chinaHat;
        l.add(mod("chinahat", "China Hat", "World", "Cone of particles above your head.",
                () -> ch.enabled, v -> ch.enabled = v,
                cy("Particle", Presets.PARTICLES, () -> ch.particle, v -> ch.particle = v),
                sl("Radius", 0.2, 1, false, "", () -> ch.radius, v -> ch.radius = (float) v),
                sl("Height", 0.1, 0.8, false, "", () -> ch.height, v -> ch.height = (float) v),
                sl("Rings", 2, 8, true, "", () -> ch.rings, v -> ch.rings = (int) v),
                info("Visible in third person.")));

        VisualsConfig.Fullbright fb = cfg.fullbright;
        l.add(mod("fullbright", "Fullbright", "World", "Maximum brightness everywhere.",
                () -> fb.enabled, v -> fb.enabled = v,
                info("Makes dark areas fully bright.")));

        // ---------------- CLIENT ----------------
        VisualsConfig.GuiCfg g = cfg.gui;
        l.add(always("clickgui", "Click GUI", "Client", "Menu layout and color.",
                cy("Layout", Presets.LAYOUTS, () -> g.layout, v -> g.layout = v),
                col("Accent color", () -> g.accent, v -> g.accent = v)));

        l.add(always("config", "Config", "Client", "Master switch, reload and reset.",
                tg("Mod enabled", () -> cfg.enabled, v -> cfg.enabled = v),
                new Action("Reload config from file", () -> {
                    VisualsConfig.reload();
                    refresh.run();
                }),
                new Action("Reset everything to default", () -> {
                    VisualsConfig.reset();
                    refresh.run();
                }),
                info("File: .minecraft/config/visuals.json")));

        return l;
    }
}
