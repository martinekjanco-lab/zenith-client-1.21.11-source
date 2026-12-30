package zenith;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ConfirmLinkScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.text.Text;
import java.util.ArrayList;
import java.util.List;

public class ZenithTitleScreen extends Screen {
    private static class Button {
        final int x, y, w, h;
        final String icon, label;
        final Runnable action;
        float hover;
        Button(int x, int y, int w, int h, String icon, String label, Runnable action) {
            this.x = x; this.y = y; this.w = w; this.h = h; this.icon = icon; this.label = label; this.action = action;
        }
        boolean over(double mx, double my) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    }

    private final Ui ui = new Ui();
    private final List<Button> buttons = new ArrayList<>();
    private float age;

    public ZenithTitleScreen() { super(Text.literal("Zenith Client")); }

    @Override
    protected void init() {
        if (!Zenith.config.presetApplied) Zenith.applyFpsPreset();
        buttons.clear();
        buttons.add(new Button(634, 422, 402, 63, "play", "Singleplayer", () -> client.setScreen(new SelectWorldScreen(this))));
        buttons.add(new Button(634, 495, 402, 63, "users", "Multiplayer", () -> client.setScreen(new MultiplayerScreen(this))));
        buttons.add(new Button(634, 567, 402, 63, "gear", "Options...", () -> client.setScreen(new OptionsScreen(this, client.options))));
        buttons.add(new Button(634, 640, 402, 63, "quit", "Quit Game", () -> client.scheduleStop()));
        buttons.add(new Button(33, 29, 176, 57, "user", client.getSession().getUsername(), () -> client.setScreen(new ModMenuScreen(this))));
        buttons.add(new Button(1452, 29, 56, 57, "gear", "", () -> client.setScreen(new ModMenuScreen(this))));
        buttons.add(new Button(1520, 29, 56, 57, "chat", "", () -> ConfirmLinkScreen.open(this, Zenith.config.discordUrl)));
        buttons.add(new Button(1588, 29, 56, 57, "close", "", () -> client.scheduleStop()));
        buttons.add(new Button(33, 750, 397, 91, "cube", "Zenith Mods", () -> client.setScreen(new ModMenuScreen(this))));
    }

    @Override
    public void renderBackground(DrawContext c, int mouseX, int mouseY, float delta) {
        c.fill(0, 0, width, height, 0xFF0B0318);
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        ui.begin(c);
        age += ui.dt;
        ui.alpha = 1;
        double mx = ui.x(mouseX), my = ui.y(mouseY);

        // Slowly breathing background, slightly oversized so edges never show.
        float zoom = 1.02f + 0.01f * (float) Math.sin(age * 0.25f);
        c.getMatrices().pushMatrix();
        c.getMatrices().translate(Ui.W / 2, Ui.H / 2);
        c.getMatrices().scale(zoom, zoom);
        c.getMatrices().translate(-Ui.W / 2, -Ui.H / 2);
        ui.image(c, Zenith.id("textures/background.png"), 0, 0, 1672, 941, 1672, 941, 0xFFFFFFFF);
        c.getMatrices().popMatrix();

        // Drifting petals
        for (int i = 0; i < 28; i++) {
            float px = (i * 397 + age * (14 + i % 5 * 5)) % 1700 - 14;
            float py = (i * 211 + age * (20 + i % 7 * 4)) % 960 - 10 + (float) Math.sin(age + i) * 12;
            ui.rect(c, (int) px, (int) py, 5 + i % 4, 5 + i % 3, 2, 0x80C76BFF);
        }

        float in = easeOut(age / 0.7f);
        ui.alpha = in;
        c.getMatrices().pushMatrix();
        c.getMatrices().translate(0, (1 - in) * -30 + (float) Math.sin(age * 1.4f) * 3);
        ui.image(c, Zenith.id("textures/logo.png"), 668, 148, 324, 226, 324, 226, 0xFFFFFFFF);
        c.getMatrices().popMatrix();

        for (int i = 0; i < buttons.size(); i++) {
            Button b = buttons.get(i);
            float t = easeOut((age - 0.1f - i * 0.05f) / 0.55f);
            b.hover = ui.ease(b.hover, b.over(mx, my) ? 1 : 0, 14);
            ui.alpha = t;
            c.getMatrices().pushMatrix();
            c.getMatrices().translate(b.x + b.w / 2f, b.y + b.h / 2f + (1 - t) * 28);
            float s = 1 + 0.025f * b.hover;
            c.getMatrices().scale(s, s);
            c.getMatrices().translate(-b.x - b.w / 2f, -b.y - b.h / 2f);
            draw(c, b);
            c.getMatrices().popMatrix();
        }
        ui.alpha = in;
        ui.text(c, "Zenith Client 1.0.0", 32, 898, 22, 0xFFB9A6D9);
        String slogan = "PLAY BETTER. PLAY ZENITH.";
        ui.text(c, slogan, 1640 - ui.width(slogan, 22), 898, 22, 0xFFC9A9FF);
        ui.end(c);
    }

    private void draw(DrawContext c, Button b) {
        float h = b.hover;
        int glow = (int) (h * 40);
        for (int g = 3; g >= 1; g--)
            ui.rect(c, b.x - g * 3, b.y - g * 3, b.w + g * 6, b.h + g * 6, 14 + g * 3, (glow / g) << 24 | 0xB45CFF);
        ui.panel(c, b.x, b.y, b.w, b.h, 14, Ui.mix(0xB0180A33, 0xD84A1C8C, h), Ui.mix(0x66704AA8, 0xFFC77DFF, h));
        int cy = b.y + b.h / 2;
        if (b.w < 70) { ui.icon(c, b.icon, b.x + b.w / 2, cy, 30, 0xFFFFFFFF); return; }
        ui.icon(c, b.icon, b.x + (b.w > 300 ? 46 : 36), cy, b.h > 80 ? 46 : 30, 0xFFFFFFFF);
        if (b.h > 80) {
            ui.text(c, b.label, b.x + 104, cy - 13, 24, 0xFFFFFFFF);
            ui.text(c, "Modules, cape and FPS boost", b.x + 104, cy + 16, 18, 0xFFB9A6D9);
        } else {
            boolean wide = b.w > 300;
            String label = wide || b.label.length() <= 9 ? b.label : b.label.substring(0, 8) + "…";
            ui.text(c, label, b.x + (wide ? 118 : 64), cy, wide ? 23 : 21, 0xFFF4ECFF);
        }
        ui.icon(c, "arrow", b.x + b.w - 30 + (int) (h * 5), cy, 22, 0xFFFFFFFF);
    }

    private static float easeOut(float t) {
        t = Math.max(0, Math.min(1, t));
        return 1 - (1 - t) * (1 - t) * (1 - t);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() == 0)
            for (Button b : buttons)
                if (b.over(ui.x(click.x()), ui.y(click.y()))) { b.action.run(); return true; }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }
}
