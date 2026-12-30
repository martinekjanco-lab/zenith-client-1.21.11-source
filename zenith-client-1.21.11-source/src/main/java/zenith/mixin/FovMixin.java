package zenith.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zenith.Mod;
import zenith.Zenith;

@Mixin(GameRenderer.class)
public class FovMixin {
    @Unique private float zenith$zoom = 1;
    @Unique private long zenith$last = System.nanoTime();

    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void zenith$fov(Camera camera, float tickDelta, boolean changingFov, CallbackInfoReturnable<Float> cir) {
        if (!changingFov) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        long now = System.nanoTime();
        float dt = Math.min((now - zenith$last) / 1e9f, 0.1f);
        zenith$last = now;
        boolean zooming = Mod.ZOOM.on() && Zenith.zoomKey.isPressed() && mc.currentScreen == null;
        zenith$zoom += ((zooming ? 0.25f : 1f) - zenith$zoom) * (1 - (float) Math.exp(-14 * dt));
        float fov = cir.getReturnValueF();
        if (Mod.FOV.on()) fov *= Zenith.config.fov / (float) mc.options.getFov().getValue();
        cir.setReturnValue(Math.min(fov * zenith$zoom, 150f));
    }
}
