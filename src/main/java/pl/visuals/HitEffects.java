package pl.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleType;
import net.minecraft.registry.Registries;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.random.Random;

public class HitEffects {
    public static long lastHitMs = 0;
    private static final Random RNG = Random.create();

    public static void onHit(Entity target) {
        VisualsConfig cfg = VisualsConfig.get();
        if (!cfg.enabled) return;
        if (!(target instanceof LivingEntity) || !target.isAttackable()) return;

        lastHitMs = System.currentTimeMillis();
        MinecraftClient mc = MinecraftClient.getInstance();

        if (cfg.hitSound.enabled) {
            Identifier id = Identifier.tryParse(cfg.hitSound.sound);
            if (id != null) {
                float pitch = cfg.hitSound.pitch + (RNG.nextFloat() - 0.5f) * 2f * cfg.hitSound.pitchVariation;
                mc.getSoundManager().play(PositionedSoundInstance.master(
                        SoundEvent.of(id), pitch, cfg.hitSound.volume));
            }
        }

        if (cfg.particles.enabled && mc.world != null) {
            spawnParticles(mc.world, target, cfg.particles);
        }
    }

    private static void spawnParticles(ClientWorld world, Entity target, VisualsConfig.Particles p) {
        Identifier id = Identifier.tryParse(p.particle);
        if (id == null) return;
        ParticleType<?> type = Registries.PARTICLE_TYPE.get(id);
        if (!(type instanceof ParticleEffect effect)) return; // tylko proste particle (bez parametrow)

        double w = target.getWidth() * p.spread;
        for (int i = 0; i < p.count; i++) {
            world.addParticle(effect,
                    target.getX() + (RNG.nextDouble() - 0.5) * w * 2,
                    target.getBodyY(0.3 + RNG.nextDouble() * 0.5),
                    target.getZ() + (RNG.nextDouble() - 0.5) * w * 2,
                    (RNG.nextDouble() - 0.5) * p.speed * 2,
                    RNG.nextDouble() * p.speed,
                    (RNG.nextDouble() - 0.5) * p.speed * 2);
        }
    }
}
