package pl.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.random.Random;
import pl.visuals.mixin.SimpleOptionAccessor;

public class Features {
    private static boolean wasOnGround = true;
    private static int tickCount = 0;
    private static int prevHurt = 0;
    private static LivingEntity espEntity;
    private static boolean espWasGlowing;
    private static Double savedGamma;
    private static boolean fullbrightBroken = false;
    private static final Random RNG = Random.create();

    public static void tick(MinecraftClient mc) {
        VisualsConfig cfg = VisualsConfig.get();
        tickCount++;

        fullbright(cfg, mc);
        esp(cfg);

        ClientPlayerEntity p = mc.player;
        ClientWorld w = mc.world;
        if (!cfg.enabled || p == null || w == null) {
            wasOnGround = true;
            return;
        }

        int hurt = p.hurtTime;
        if (cfg.hurtSound.enabled && hurt > prevHurt && hurt > 0) {
            float pitch = cfg.hurtSound.pitch + (RNG.nextFloat() - 0.5f) * 2f * cfg.hurtSound.pitchVariation;
            Presets.playSound(cfg.hurtSound.sound, cfg.hurtSound.volume, pitch);
        }
        prevHurt = hurt;

        boolean onGround = p.isOnGround();
        if (wasOnGround && !onGround && p.getVelocity().y > 0.1) {
            onJump(cfg, p, w);
        }
        wasOnGround = onGround;

        if (cfg.trails.enabled && p.getVelocity().horizontalLength() > 0.05) {
            HitEffects.spawn(w, cfg.trails.particle, cfg.trails.count,
                    p.getX(), p.getY() + 0.1, p.getZ(), 0.25, 0.01);
        }

        if (cfg.ambient.enabled) {
            double r = cfg.ambient.radius;
            for (int i = 0; i < cfg.ambient.rate; i++) {
                HitEffects.spawnOne(w, cfg.ambient.particle,
                        p.getX() + (RNG.nextDouble() - 0.5) * 2 * r,
                        p.getY() + (RNG.nextDouble() - 0.3) * r * 0.6,
                        p.getZ() + (RNG.nextDouble() - 0.5) * 2 * r,
                        (RNG.nextDouble() - 0.5) * 0.02, -0.005, (RNG.nextDouble() - 0.5) * 0.02);
            }
        }

        if (cfg.chinaHat.enabled && tickCount % 2 == 0) {
            int rings = Math.max(2, cfg.chinaHat.rings);
            double baseY = p.getY() + p.getHeight() + 0.05;
            for (int k = 0; k < rings; k++) {
                double frac = k / (double) (rings - 1);
                double radius = Math.max(0.03, cfg.chinaHat.radius * (1.0 - frac));
                int pts = Math.max(4, (int) Math.round(14 * (1.0 - frac)) + 4);
                double y = baseY + frac * cfg.chinaHat.height;
                for (int i = 0; i < pts; i++) {
                    double a = i * Math.PI * 2 / pts;
                    HitEffects.spawnOne(w, cfg.chinaHat.particle,
                            p.getX() + Math.cos(a) * radius, y, p.getZ() + Math.sin(a) * radius, 0, 0, 0);
                }
            }
        }

        if (cfg.halo.enabled && tickCount % 2 == 0) {
            int n = Math.max(4, cfg.halo.points);
            double y = p.getY() + p.getHeight() + cfg.halo.height;
            for (int i = 0; i < n; i++) {
                double a = i * Math.PI * 2 / n;
                HitEffects.spawnOne(w, cfg.halo.particle,
                        p.getX() + Math.cos(a) * cfg.halo.radius, y,
                        p.getZ() + Math.sin(a) * cfg.halo.radius, 0, 0, 0);
            }
        }
    }

    private static void onJump(VisualsConfig cfg, ClientPlayerEntity p, ClientWorld w) {
        if (cfg.jumpParticles.enabled) {
            HitEffects.spawn(w, cfg.jumpParticles.particle, cfg.jumpParticles.count,
                    p.getX(), p.getY() + 0.1, p.getZ(), 0.3, 0.08);
        }
        if (cfg.jumpCircles.enabled) {
            int n = Math.max(6, cfg.jumpCircles.count);
            double speed = cfg.jumpCircles.radius * 0.15;
            for (int i = 0; i < n; i++) {
                double a = i * Math.PI * 2 / n;
                HitEffects.spawnOne(w, cfg.jumpCircles.particle,
                        p.getX() + Math.cos(a) * 0.2, p.getY() + 0.05, p.getZ() + Math.sin(a) * 0.2,
                        Math.cos(a) * speed, 0.02, Math.sin(a) * speed);
            }
        }
    }

    private static void esp(VisualsConfig cfg) {
        long now = System.currentTimeMillis();
        LivingEntity want = null;
        LivingEntity t = HitEffects.lastTarget;
        if (cfg.enabled && cfg.targetEsp.enabled && t != null && t.isAlive()
                && now - HitEffects.lastTargetMs < cfg.targetEsp.durationMs) {
            want = t;
        }
        if (espEntity != null && espEntity != want) {
            if (!espWasGlowing) espEntity.setGlowing(false);
            espEntity = null;
        }
        if (want != null) {
            if (espEntity == null) {
                espEntity = want;
                espWasGlowing = want.isGlowing();
            }
            want.setGlowing(true);
        }
    }

    @SuppressWarnings("unchecked")
    private static void fullbright(VisualsConfig cfg, MinecraftClient mc) {
        if (fullbrightBroken || mc.options == null) return;
        try {
            SimpleOption<Double> gamma = mc.options.getGamma();
            SimpleOptionAccessor<Double> acc = (SimpleOptionAccessor<Double>) (Object) gamma;
            if (cfg.enabled && cfg.fullbright.enabled) {
                if (savedGamma == null) savedGamma = gamma.getValue();
                acc.visuals$setValue(16.0);
            } else if (savedGamma != null) {
                acc.visuals$setValue(savedGamma);
                savedGamma = null;
            }
        } catch (Throwable t) {
            fullbrightBroken = true;
            System.err.println("[HitVisuals] Fullbright wylaczony (blad mixinu): " + t);
        }
    }

    public static void restore(MinecraftClient mc) {
        if (espEntity != null && !espWasGlowing) espEntity.setGlowing(false);
        espEntity = null;
        if (savedGamma != null && !fullbrightBroken) {
            try {
                @SuppressWarnings("unchecked")
                SimpleOptionAccessor<Double> acc = (SimpleOptionAccessor<Double>) (Object) mc.options.getGamma();
                acc.visuals$setValue(savedGamma);
            } catch (Throwable ignored) {
            }
            savedGamma = null;
        }
    }
}
