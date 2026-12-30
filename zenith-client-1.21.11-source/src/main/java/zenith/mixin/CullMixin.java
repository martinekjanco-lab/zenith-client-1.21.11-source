package zenith.mixin;

import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.entity.EntityRenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zenith.Mod;
import zenith.Zenith;

@Mixin(EntityRenderManager.class)
public class CullMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void zenith$cull(Entity entity, Frustum frustum, double x, double y, double z, CallbackInfoReturnable<Boolean> cir) {
        if (!Mod.CULL.on() || entity instanceof PlayerEntity || entity instanceof EnderDragonEntity
                || entity instanceof WitherEntity) return;
        double limit = Zenith.config.cullDistance;
        if (entity.squaredDistanceTo(x, y, z) > limit * limit) cir.setReturnValue(false);
    }
}
