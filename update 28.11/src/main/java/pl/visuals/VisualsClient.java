package pl.visuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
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
import pl.visuals.gui.VisualsScreen;

public class VisualsClient implements ClientModInitializer {
    public static KeyBinding openKey;
    private static KeyBinding reloadKey;

    @Override
    public void onInitializeClient() {
        VisualsConfig.get();

        openKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.hitvisuals.gui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.hitvisuals"));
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

        ClientLifecycleEvents.CLIENT_STOPPING.register(Features::restore);

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            HitEffects.tick(mc);
            Features.tick(mc);

            while (openKey.wasPressed()) {
                if (mc.currentScreen == null) {
                    mc.setScreen(new VisualsScreen(null));
                }
            }
            while (reloadKey.wasPressed()) {
                VisualsConfig.reload();
                HitEffects.reapplyOverlay();
                if (mc.player != null) {
                    mc.player.sendMessage(Text.literal("[HitVisuals] Config przeladowany"), true);
                }
            }
        });
    }
}
