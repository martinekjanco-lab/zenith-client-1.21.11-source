package zenith;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.*;
import net.minecraft.particle.ParticlesMode;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import zenith.mixin.OptionAccessor;
import java.net.URI;
import java.net.http.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class Zenith implements ClientModInitializer {
    public static final Logger LOG = LoggerFactory.getLogger("zenith");
    public static Config config;
    public static KeyBinding menuKey, zoomKey;
    public static final Set<String> capeNames = ConcurrentHashMap.newKeySet();
    private static Double oldGamma;
    private static Boolean oldSneakToggle;

    public static Identifier id(String path) { return Identifier.of("zenith", path); }

    @Override
    public void onInitializeClient() {
        config = Config.load();
        KeyBinding.Category cat = KeyBinding.Category.create(id("main"));
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.zenith.menu", GLFW.GLFW_KEY_RIGHT_SHIFT, cat));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.zenith.zoom", GLFW.GLFW_KEY_C, cat));
        HudElementRegistry.addLast(id("hud"), Hud::render);
        ClientTickEvents.END_CLIENT_TICK.register(Zenith::tick);
        ClientLifecycleEvents.CLIENT_STOPPING.register(c -> restoreGamma(c));
        loadCapes();
    }

    private static void tick(MinecraftClient mc) {
        while (menuKey.wasPressed()) if (mc.currentScreen == null) mc.setScreen(new ModMenuScreen());
        if (Mod.FULLBRIGHT.on()) {
            if (oldGamma == null) oldGamma = Math.min(1.0, mc.options.getGamma().getValue());
            ((OptionAccessor) (Object) mc.options.getGamma()).zenith$setValue(16.0);
        }
        if (mc.player == null) return;
        if (Mod.SPRINT.on() && mc.currentScreen == null) {
            if (mc.options.getSprintToggled().getValue()) mc.options.getSprintToggled().setValue(false);
            mc.options.sprintKey.setPressed(true);
        }
        if (Mod.SNEAK.on() && !mc.options.getSneakToggled().getValue()) {
            oldSneakToggle = false;
            mc.options.getSneakToggled().setValue(true);
        }
    }

    private static void restoreGamma(MinecraftClient mc) {
        if (oldGamma == null) return;
        ((OptionAccessor) (Object) mc.options.getGamma()).zenith$setValue(oldGamma);
        oldGamma = null;
        mc.options.write();
    }

    /** Runs when a module is switched in the menu. */
    public static void changed(Mod m, boolean on) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (on) return;
        if (m == Mod.FULLBRIGHT) restoreGamma(mc);
        if (m == Mod.SPRINT) mc.options.sprintKey.setPressed(false);
        if (m == Mod.SNEAK) {
            mc.options.getSneakToggled().setValue(oldSneakToggle != null && oldSneakToggle);
            mc.options.sneakKey.setPressed(false);
        }
    }

    /** Vanilla video settings tuned for frame rate. */
    public static void applyFpsPreset() {
        MinecraftClient mc = MinecraftClient.getInstance();
        GameOptions o = mc.options;
        o.getFov().setValue(110); // vanilla maximum; the Custom FOV module takes it to 120
        o.getViewDistance().setValue(8);
        o.getSimulationDistance().setValue(5);
        o.getBobView().setValue(false);
        o.getEnableVsync().setValue(false);
        o.getMaxFps().setValue(260); // 260 = Unlimited
        o.getParticles().setValue(ParticlesMode.MINIMAL);
        o.getCloudRenderMode().setValue(CloudRenderMode.OFF);
        o.getEntityShadows().setValue(false);
        o.getEntityDistanceScaling().setValue(0.75);
        o.getBiomeBlendRadius().setValue(0);
        o.write();
        config.presetApplied = true;
        config.save();
    }

    private static void loadCapes() {
        config.capeUsers.forEach(n -> capeNames.add(n.toLowerCase(Locale.ROOT)));
        if (config.capeListUrl.isBlank()) return;
        try {
            HttpClient.newHttpClient()
                .sendAsync(HttpRequest.newBuilder(URI.create(config.capeListUrl)).build(), HttpResponse.BodyHandlers.ofString())
                .thenAccept(r -> { if (r.statusCode() == 200) r.body().lines().map(String::trim).filter(s -> !s.isEmpty())
                        .forEach(n -> capeNames.add(n.toLowerCase(Locale.ROOT))); })
                .exceptionally(e -> { LOG.warn("Cape list unavailable"); return null; });
        } catch (IllegalArgumentException e) { LOG.warn("Bad capeListUrl"); }
    }
}
