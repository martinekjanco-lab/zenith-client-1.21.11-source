package zenith.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.util.AssetInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zenith.Mod;
import zenith.Zenith;
import java.util.Locale;

@Mixin(AbstractClientPlayerEntity.class)
public class CapeMixin {
    @Unique private static final AssetInfo.TextureAssetInfo ZENITH_CAPE = new AssetInfo.TextureAssetInfo(Zenith.id("cape"));

    @Inject(method = "getSkin", at = @At("RETURN"), cancellable = true)
    private void zenith$cape(CallbackInfoReturnable<SkinTextures> cir) {
        AbstractClientPlayerEntity player = (AbstractClientPlayerEntity) (Object) this;
        boolean self = player == MinecraftClient.getInstance().player;
        boolean wears = self ? Mod.CAPE.on()
                : Zenith.capeNames.contains(player.getName().getString().toLowerCase(Locale.ROOT));
        if (!wears) return;
        SkinTextures s = cir.getReturnValue();
        cir.setReturnValue(new SkinTextures(s.body(), ZENITH_CAPE, s.elytra(), s.model(), s.secure()));
    }
}
