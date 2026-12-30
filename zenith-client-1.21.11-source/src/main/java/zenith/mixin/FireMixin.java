package zenith.mixin;

import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zenith.Mod;
import zenith.Zenith;

@Mixin(InGameOverlayRenderer.class)
public class FireMixin {
    @Inject(method = "renderFireOverlay", at = @At("HEAD"), cancellable = true)
    private static void zenith$before(MatrixStack matrices, VertexConsumerProvider consumers, Sprite sprite, CallbackInfo ci) {
        if (!Mod.LOWFIRE.on()) return;
        if (Zenith.config.fireHeight <= 0) { ci.cancel(); return; }
        matrices.push();
        matrices.translate(0f, -(1 - Zenith.config.fireHeight) * 0.5f, 0f);
    }

    @Inject(method = "renderFireOverlay", at = @At("RETURN"))
    private static void zenith$after(MatrixStack matrices, VertexConsumerProvider consumers, Sprite sprite, CallbackInfo ci) {
        if (Mod.LOWFIRE.on() && Zenith.config.fireHeight > 0) matrices.pop();
    }
}
