package pl.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public class Presets {
    public static final String[] SOUNDS = {
            "minecraft:entity.experience_orb.pickup",
            "minecraft:entity.arrow.hit_player",
            "minecraft:block.note_block.pling",
            "minecraft:block.note_block.bell",
            "minecraft:block.note_block.bit",
            "minecraft:block.note_block.chime",
            "minecraft:block.amethyst_block.chime",
            "minecraft:entity.player.levelup",
            "minecraft:entity.player.attack.crit",
            "minecraft:entity.player.attack.knockback",
            "minecraft:ui.toast.challenge_complete"
    };

    public static final String[] PARTICLES = {
            "minecraft:crit",
            "minecraft:enchanted_hit",
            "minecraft:heart",
            "minecraft:flame",
            "minecraft:soul_fire_flame",
            "minecraft:end_rod",
            "minecraft:totem_of_undying",
            "minecraft:happy_villager",
            "minecraft:damage_indicator",
            "minecraft:cloud",
            "minecraft:note",
            "minecraft:firework",
            "minecraft:snowflake",
            "minecraft:ash",
            "minecraft:glow"
    };

    public static final String[] LAYOUTS = {"cards", "columns"};

    public static final String[] CROSSHAIRS = {"cross", "dot", "cross_dot", "circle", "square"};

    public static String next(String[] list, String current) {
        for (int i = 0; i < list.length; i++) {
            if (list[i].equals(current)) return list[(i + 1) % list.length];
        }
        return list[0];
    }

    public static String shortName(String id) {
        return id == null ? "?" : id.replace("minecraft:", "");
    }

    public static void playSound(String id, float volume, float pitch) {
        Identifier ident = Identifier.tryParse(id);
        if (ident == null) return;
        MinecraftClient.getInstance().getSoundManager()
                .play(PositionedSoundInstance.master(SoundEvent.of(ident), pitch, volume));
    }
}
