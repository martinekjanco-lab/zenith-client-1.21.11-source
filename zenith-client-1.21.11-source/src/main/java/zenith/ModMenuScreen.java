package zenith;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import java.util.*;

public class ModMenuScreen extends Screen {
    private static final String[] TABS = {"All", "Combat", "Movement", "Render", "Player", "World", "Misc", "Settings"};
    private static final String[] TAB_ICONS = {"cube", "swords", "run", "eye", "user", "globe", "cube", "gear"};

    private final Screen parent;
    private final Ui ui = new Ui();
    private final float[] knob = new float[Mod.values().length];
    private final float[] hover = new float[Mod.values().length];
    private float open, scroll, scrollTarget, tabY = -1;
    private int tab, dragging = -1;
    private boolean closing;
    private String query = "";

    public ModMenuScreen() { this(null); }

    public ModMenuScreen(Screen parent) {
        super(Text.literal("Zenith Mods"));
        this.parent = parent;
        for (Mod m : Mod.values()) knob[m.ordinal()] = m.on() ? 1 : 0;
    }

    private List<Mod> visible() {
        List<Mod> list = new ArrayList<>();
        String q = query.toLowerCase(Locale.ROOT);
        for (Mod m : Mod.values())
            if (q.isEmpty() ? tab == 0 || m.category.equals(TABS[tab]) : m.title.toLowerCase(Locale.ROOT).contains(q)) list.add(m);
        return list;
    }

    private boolean settings() { return tab == 7 && query.isEmpty(); }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        ui.begin(c);
        open = ui.ease(open, closing ? 0 : 1, closing ? 20 : 13);
        if (closing && open < 0.04f) {
            ui.end(c);
            client.setScreen(parent);
            return;
        }
        ui.alpha = open;
        double mx = ui.x(mouseX), my = ui.y(mouseY);
        float s = 0.94f + 0.06f * open;
        c.getMatrices().pushMatrix();
        c.getMatrices().translate(836, 478 + (1 - open) * 24);
        c.getMatrices().scale(s, s);
        c.getMatrices().translate(-836, -478);

        ui.panel(c, 312, 221, 1048, 518, 18, 0xDC1B1B1E, 0x55FFFFFF);
        ui.rect(c, 314, 293, 1044, 1, 0, 0x22FFFFFF);
        ui.rect(c, 314, 690, 1044, 1, 0, 0x22FFFFFF);
        ui.rect(c, 544, 294, 1, 396, 0, 0x22FFFFFF);
        ui.text(c, "Z  ZENITH CLIENT", 340, 258, 25, 0xFFFFFFFF);
        ui.rect(c, 595, 239, 400, 40, 20, 0x66000000);
        ui.text(c, query.isEmpty() ? "Search modules..." : query + "_", 625, 259, 20, query.isEmpty() ? 0xFF8E8E93 : 0xFFFFFFFF);
        ui.icon(c, "close", 1329, 258, 22, 0xFFFFFFFF);
        ui.text(c, "Minecraft 1.21.11", 345, 714, 18, 0xFFBBBBBB);
        ui.text(c, "Zenith Client", 1332 - ui.width("Zenith Client", 18), 714, 18, 0xFFBBBBBB);

        float targetY = 300 + tab * 48;
        tabY = tabY < 0 ? targetY : ui.ease(tabY, targetY, 18);
        ui.rect(c, 323, Math.round(tabY), 209, 45, 10, 0x22FFFFFF);
        ui.rect(c, 323, Math.round(tabY) + 8, 3, 29, 1, 0xFFC77DFF);
        for (int i = 0; i < TABS.length; i++) {
            ui.icon(c, TAB_ICONS[i], 359, 322 + i * 48, 27, 0xFFFFFFFF);
            ui.text(c, TABS[i], 397, 322 + i * 48, 20, i == tab ? 0xFFFFFFFF : 0xFFC4C4C8);
        }

        ui.text(c, settings() ? "SETTINGS" : "MODS", 571, 334, 32, 0xFFFFFFFF);
        scroll = ui.ease(scroll, scrollTarget, 16);
        if (settings()) drawSettings(c, mx, my);
        else drawCards(c, mx, my);
        c.getMatrices().popMatrix();
        ui.end(c);
    }

    private void drawCards(DrawContext c, double mx, double my) {
        List<Mod> list = visible();
        ui.text(c, list.size() + " modules", 690, 337, 18, 0xFF9A9AA0);
        // Scissor is given in canvas coordinates and follows the current transform.
        c.enableScissor(555, 362, 1350, 684);
        for (int i = 0; i < list.size(); i++) {
            Mod m = list.get(i);
            int n = m.ordinal();
            int x = 564 + (i % 2) * 397, y = 362 + (i / 2) * 78 - Math.round(scroll);
            if (y > 690 || y < 280) continue;
            boolean over = my >= 362 && my < 684 && mx >= x && mx < x + 380 && my >= y && my < y + 70;
            hover[n] = ui.ease(hover[n], over ? 1 : 0, 14);
            knob[n] = ui.ease(knob[n], m.on() ? 1 : 0, 16);
            ui.panel(c, x, y, 380, 70, 12, Ui.mix(0x44000000, 0x66505058, hover[n]), Ui.mix(0x22FFFFFF, 0x66C77DFF, hover[n]));
            ui.icon(c, m.icon, x + 38, y + 35, 32, 0xFFFFFFFF);
            ui.text(c, m.title, x + 81, y + 26, 19, 0xFFFFFFFF);
            ui.text(c, m.desc, x + 81, y + 48, 15, 0xFF9A9AA0);
            ui.rect(c, x + 311, y + 22, 48, 27, 13, Ui.mix(0xFF4A4A4F, 0xFF9D4DFF, knob[n]));
            ui.rect(c, x + 313 + Math.round(21 * knob[n]), y + 24, 23, 23, 11, Ui.mix(0xFFB0B0B4, 0xFFFFFFFF, knob[n]));
        }
        c.disableScissor();
    }

    // Sliders: 0 fire height, 1 FOV, 2 entity distance, 3 particle distance
    private void drawSettings(DrawContext c, double mx, double my) {
        Config cfg = Zenith.config;
        String[] names = {"Fire height", "Custom FOV", "Entity culling distance", "Particle distance"};
        String[] values = {cfg.fireHeight <= 0 ? "Invisible" : Math.round(cfg.fireHeight * 100) + "%", cfg.fov + "",
                cfg.cullDistance + " blocks", cfg.particleDistance + " blocks"};
        float[] t = {cfg.fireHeight, (cfg.fov - 30) / 100f, (cfg.cullDistance - 16) / 112f, (cfg.particleDistance - 8) / 56f};
        for (int i = 0; i < 4; i++) {
            int y = 372 + i * 60;
            ui.text(c, names[i], 575, y + 12, 19, 0xFFFFFFFF);
            ui.text(c, values[i], 1335 - ui.width(values[i], 18), y + 12, 18, 0xFFC77DFF);
            ui.rect(c, 575, y + 32, 760, 8, 4, 0xFF44444A);
            ui.rect(c, 575, y + 32, Math.round(760 * t[i]), 8, 4, 0xFF9D4DFF);
            ui.rect(c, 566 + Math.round(760 * t[i]), y + 27, 18, 18, 9, 0xFFFFFFFF);
        }
        boolean over = mx >= 575 && mx < 1335 && my >= 624 && my < 672;
        ui.panel(c, 575, 624, 760, 48, 12, over ? 0xFF6A2BC0 : 0xAA3A1670, 0xFFC77DFF);
        String label = "Apply FPS boost preset";
        ui.text(c, label, 955 - ui.width(label, 21) / 2, 648, 21, 0xFFFFFFFF);
    }

    private void slide(double mx) {
        Config cfg = Zenith.config;
        float t = (float) Math.max(0, Math.min(1, (mx - 575) / 760));
        switch (dragging) {
            case 0 -> cfg.fireHeight = t < 0.03f ? 0 : t;
            case 1 -> cfg.fov = 30 + Math.round(t * 100);
            case 2 -> cfg.cullDistance = 16 + Math.round(t * 112);
            case 3 -> cfg.particleDistance = 8 + Math.round(t * 56);
            default -> { }
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() != 0 || closing) return false;
        double mx = ui.x(click.x()), my = ui.y(click.y());
        if (mx >= 1307 && mx < 1351 && my >= 236 && my < 280) { close(); return true; }
        for (int i = 0; i < TABS.length; i++)
            if (mx >= 323 && mx < 532 && my >= 300 + i * 48 && my < 345 + i * 48) {
                tab = i; query = ""; scroll = scrollTarget = 0; return true;
            }
        if (settings()) {
            for (int i = 0; i < 4; i++)
                if (mx >= 565 && mx < 1345 && my >= 392 + i * 60 && my < 422 + i * 60) { dragging = i; slide(mx); return true; }
            if (mx >= 575 && mx < 1335 && my >= 624 && my < 672) Zenith.applyFpsPreset();
        } else if (my >= 362 && my < 684) {
            List<Mod> list = visible();
            for (int i = 0; i < list.size(); i++) {
                int x = 564 + (i % 2) * 397;
                float y = 362 + (i / 2) * 78 - scroll;
                if (mx >= x && mx < x + 380 && my >= y && my < y + 70) { list.get(i).toggle(); return true; }
            }
        }
        return true;
    }

    @Override
    public boolean mouseDragged(Click click, double dx, double dy) {
        if (dragging < 0) return false;
        slide(ui.x(click.x()));
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) {
        if (dragging >= 0) { dragging = -1; Zenith.config.save(); }
        return true;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        float max = Math.max(0, ((visible().size() + 1) / 2) * 78 - 320);
        scrollTarget = Math.max(0, Math.min(max, scrollTarget - (float) vertical * 78));
        return true;
    }

    @Override
    public boolean charTyped(CharInput input) {
        if (query.length() < 24 && input.isValidChar()) { query += input.asString(); scroll = scrollTarget = 0; }
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (input.key() == GLFW.GLFW_KEY_BACKSPACE && !query.isEmpty()) {
            query = query.substring(0, query.length() - 1);
            return true;
        }
        if (Zenith.menuKey.matchesKey(input) || input.key() == GLFW.GLFW_KEY_ESCAPE) { close(); return true; }
        return super.keyPressed(input);
    }

    @Override
    public void close() { closing = true; }

    @Override
    public void removed() { Zenith.config.save(); }

    @Override
    public boolean shouldPause() { return false; }
}
