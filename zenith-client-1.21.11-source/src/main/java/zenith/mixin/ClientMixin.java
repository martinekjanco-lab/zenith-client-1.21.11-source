package zenith.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zenith.ZenithTitleScreen;

@Mixin(MinecraftClient.class)
public abstract class ClientMixin {
    @Shadow public Screen currentScreen;

    @Inject(method = "setScreen", at = @At("TAIL"))
    private void zenith$title(Screen screen, CallbackInfo ci) {
        if (currentScreen instanceof TitleScreen) ((MinecraftClient) (Object) this).setScreen(new ZenithTitleScreen());
    }
}
