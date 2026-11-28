package pl.visuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;

public class VisualsClient implements ClientModInitializer {
    private static KeyBinding reloadKey;

    @Override
    public void onInitializeClient() {
        VisualsConfig.get();

        reloadKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.hitvisuals.reload", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_BRACKET, "category.hitvisuals"));

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (world.isClient && player == mc.player) {
                HitEffects.onHit(entity);
            }
            return ActionResult.PASS;
        });

        HudRenderCallback.EVENT.register((ctx, tickCounter) -> HitHud.render(ctx));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (reloadKey.wasPressed()) {
                VisualsConfig.reload();
                ((OverlayTextureExt) mc.gameRenderer.getOverlayTexture()).visuals$reapply();
                if (mc.player != null) {
                    mc.player.sendMessage(Text.literal("[HitVisuals] Config przeladowany"), true);
                }
            }
        });
    }
}
