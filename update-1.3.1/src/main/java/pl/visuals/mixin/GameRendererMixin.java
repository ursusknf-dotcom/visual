package pl.visuals.mixin;

import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.visuals.VisualsConfig;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true, require = 0)
    private void visuals$noHurtCam(MatrixStack matrices, float tickDelta, CallbackInfo ci) {
        VisualsConfig c = VisualsConfig.get();
        if (c.enabled && c.hurtCam.enabled) ci.cancel();
    }
}
