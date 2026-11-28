package pl.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleType;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;

import java.util.HashMap;
import java.util.Map;

public class HitEffects {
    public static long lastHitMs = 0;
    public static long hitFlashMs = 0;
    public static long killFlashMs = 0;
    public static boolean markerKill = false;

    public static LivingEntity lastTarget;
    public static long lastTargetMs = 0;

    public static int combo = 0;
    public static long comboMs = 0;

    private static LivingEntity pendingEntity;
    private static float pendingHealth;
    private static long pendingMs;

    private static Vec3d lastPos = Vec3d.ZERO;
    private static float lastHeight = 1f;
    private static float lastWidth = 0.6f;
    private static boolean killHandled = true;
    private static final Random RNG = Random.create();
    private static final Map<String, ParticleEffect> CACHE = new HashMap<>();

    public static void onHit(Entity target) {
        VisualsConfig cfg = VisualsConfig.get();
        if (!cfg.enabled) return;
        if (!(target instanceof LivingEntity living) || !target.isAttackable()) return;

        long now = System.currentTimeMillis();
        lastHitMs = now;
        hitFlashMs = now;
        markerKill = false;
        lastTarget = living;
        lastTargetMs = now;
        lastPos = target.getPos();
        lastHeight = target.getHeight();
        lastWidth = target.getWidth();
        killHandled = false;

        if (now - comboMs > cfg.combo.timeoutMs) combo = 0;
        combo++;
        comboMs = now;

        if (cfg.damageNumbers.enabled) {
            pendingEntity = living;
            pendingHealth = living.getHealth() + living.getAbsorptionAmount();
            pendingMs = now;
        }

        if (cfg.hitSound.enabled) {
            float pitch = cfg.hitSound.pitch + (RNG.nextFloat() - 0.5f) * 2f * cfg.hitSound.pitchVariation;
            Presets.playSound(cfg.hitSound.sound, cfg.hitSound.volume, pitch);
        }

        MinecraftClient mc = MinecraftClient.getInstance();
        if (cfg.particles.enabled && mc.world != null) {
            spawn(mc.world, cfg.particles.particle, cfg.particles.count,
                    target.getX(), target.getBodyY(0.5), target.getZ(),
                    target.getWidth() * cfg.particles.spread, cfg.particles.speed);
        }
    }

    public static void tick(MinecraftClient mc) {
        VisualsConfig cfg = VisualsConfig.get();
        long now = System.currentTimeMillis();

        if (cfg.combo.resetOnHurt && mc.player != null && mc.player.hurtTime > 0) {
            combo = 0;
        }

        if (pendingEntity != null) {
            float cur = pendingEntity.getHealth() + pendingEntity.getAbsorptionAmount();
            float dmg = pendingHealth - cur;
            if (dmg > 0.01f) {
                HudModules.addDamage(dmg);
                pendingEntity = null;
            } else if (now - pendingMs > 700) {
                pendingEntity = null;
            }
        }

        if (lastTarget == null) return;
        if (now - lastTargetMs > 6000) {
            lastTarget = null;
            return;
        }
        if (killHandled) return;

        if (!lastTarget.isDead()) {
            lastPos = lastTarget.getPos();
            lastHeight = lastTarget.getHeight();
            lastWidth = lastTarget.getWidth();
        } else {
            killHandled = true;
            onKill(mc, now);
        }
    }

    private static void onKill(MinecraftClient mc, long now) {
        VisualsConfig cfg = VisualsConfig.get();
        if (!cfg.enabled || !cfg.kill.enabled) return;

        markerKill = true;
        lastHitMs = now;
        killFlashMs = now;

        if (cfg.kill.soundEnabled) {
            Presets.playSound(cfg.kill.sound, cfg.kill.volume, cfg.kill.pitch);
        }
        if (cfg.kill.particlesEnabled && mc.world != null) {
            spawn(mc.world, cfg.kill.particle, cfg.kill.count,
                    lastPos.x, lastPos.y + lastHeight * 0.5, lastPos.z, lastWidth * 0.6, 0.25f);
        }
    }

    public static ParticleEffect effect(String id) {
        if (CACHE.containsKey(id)) return CACHE.get(id);
        ParticleEffect result = null;
        Identifier ident = Identifier.tryParse(id);
        if (ident != null) {
            ParticleType<?> type = Registries.PARTICLE_TYPE.get(ident);
            if (type instanceof ParticleEffect eff) result = eff;
        }
        CACHE.put(id, result);
        return result;
    }

    public static void spawnOne(ClientWorld world, String id, double x, double y, double z,
                                double vx, double vy, double vz) {
        ParticleEffect e = effect(id);
        if (e != null) world.addParticle(e, x, y, z, vx, vy, vz);
    }

    public static void spawn(ClientWorld world, String particleId, int count,
                             double x, double y, double z, double spread, double speed) {
        ParticleEffect effect = effect(particleId);
        if (effect == null) return;
        for (int i = 0; i < count; i++) {
            world.addParticle(effect,
                    x + (RNG.nextDouble() - 0.5) * spread * 2,
                    y + (RNG.nextDouble() - 0.5) * spread,
                    z + (RNG.nextDouble() - 0.5) * spread * 2,
                    (RNG.nextDouble() - 0.5) * speed * 2,
                    RNG.nextDouble() * speed,
                    (RNG.nextDouble() - 0.5) * speed * 2);
        }
    }

    public static void reapplyOverlay() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.gameRenderer != null) {
            ((OverlayTextureExt) mc.gameRenderer.getOverlayTexture()).visuals$reapply();
        }
    }
}
