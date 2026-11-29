package pl.visuals.mixin;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.visuals.VisualsConfig;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Inject(method = "getHandSwingDuration", at = @At("HEAD"), cancellable = true, require = 0)
    private void visuals$swingDuration(CallbackInfoReturnable<Integer> cir) {
        if ((Object) this instanceof ClientPlayerEntity) {
            VisualsConfig c = VisualsConfig.get();
            if (c.enabled && c.swing.enabled) {
                cir.setReturnValue(Math.max(1, c.swing.duration));
            }
        }
    }
}
