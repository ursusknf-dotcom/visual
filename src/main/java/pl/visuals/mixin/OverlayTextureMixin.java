package pl.visuals.mixin;

import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.render.OverlayTexture;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.visuals.OverlayTextureExt;
import pl.visuals.VisualsConfig;

@Mixin(OverlayTexture.class)
public abstract class OverlayTextureMixin implements OverlayTextureExt {
    @Shadow @Final private NativeImageBackedTexture texture;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void visuals$onInit(CallbackInfo ci) {
        visuals$reapply();
    }

    @Override
    public void visuals$reapply() {
        NativeImage img = this.texture.getImage();
        if (img == null) return;

        VisualsConfig cfg = VisualsConfig.get();
        int color;
        if (cfg.enabled && cfg.hitColor.enabled) {
            color = VisualsConfig.argb(cfg.hitColor.color, cfg.hitColor.alpha, 0xFF0000);
        } else {
            color = (178 << 24) | 0xFF0000; // vanilla
        }
        // gorne 8 wierszy tekstury to nakladka "hurt" (czerwien)
        for (int y = 0; y < 8; y++) {
            for (int x = 0; x < 16; x++) {
                img.setColorArgb(x, y, color);
            }
        }
        this.texture.upload();
    }
}
