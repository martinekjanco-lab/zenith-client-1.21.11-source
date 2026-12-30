package zenith;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.*;
import net.minecraft.util.Identifier;

/** Drawing on a 1672x941 virtual canvas, so layouts match at every window size. */
public final class Ui {
    public static final float W = 1672, H = 941;
    private static final Style FONT = Style.EMPTY.withFont(new StyleSpriteSource.Font(Zenith.id("ui")));
    public float k, ox, oy, alpha = 1, dt;
    private long last = System.nanoTime();

    /** Call once per frame. */
    public void begin(DrawContext c) {
        long now = System.nanoTime();
        dt = Math.min((now - last) / 1e9f, 0.05f);
        last = now;
        k = Math.min(c.getScaledWindowWidth() / W, c.getScaledWindowHeight() / H);
        ox = (c.getScaledWindowWidth() - W * k) / 2;
        oy = (c.getScaledWindowHeight() - H * k) / 2;
        c.getMatrices().pushMatrix();
        c.getMatrices().translate(ox, oy);
        c.getMatrices().scale(k, k);
    }

    public void end(DrawContext c) { c.getMatrices().popMatrix(); }
    public double x(double mouseX) { return (mouseX - ox) / k; }
    public double y(double mouseY) { return (mouseY - oy) / k; }

    /** Frame-rate independent easing toward a target. */
    public float ease(float value, float target, float speed) {
        return value + (target - value) * (1 - (float) Math.exp(-speed * dt));
    }

    public int color(int argb) {
        int a = Math.round((argb >>> 24) * Math.max(0, Math.min(1, alpha)));
        return (argb & 0xFFFFFF) | (a << 24);
    }

    public static int mix(int a, int b, float t) {
        int out = 0;
        for (int s = 0; s <= 24; s += 8) {
            int x = (a >>> s) & 255, y = (b >>> s) & 255;
            out |= Math.round(x + (y - x) * t) << s;
        }
        return out;
    }

    public void rect(DrawContext c, int x, int y, int w, int h, int r, int argb) {
        int col = color(argb);
        if ((col >>> 24) == 0) return;
        r = Math.min(r, Math.min(w, h) / 2);
        c.fill(x, y + r, x + w, y + h - r, col);
        for (int i = 0; i < r; i++) {
            double d = r - i - 0.5;
            double inset = r - Math.sqrt(r * r - d * d);
            int in = (int) Math.ceil(inset);
            int edge = (col & 0xFFFFFF) | ((int) ((col >>> 24) * (in - inset)) << 24); // anti-aliased corner pixel
            for (int row : new int[]{y + i, y + h - 1 - i}) {
                c.fill(x + in, row, x + w - in, row + 1, col);
                if (in > 0 && (edge >>> 24) > 0) {
                    c.fill(x + in - 1, row, x + in, row + 1, edge);
                    c.fill(x + w - in, row, x + w - in + 1, row + 1, edge);
                }
            }
        }
    }

    /** Rounded panel with a 2px border. The fill never sits on top of the border colour. */
    public void panel(DrawContext c, int x, int y, int w, int h, int r, int fill, int border) {
        int col = color(border);
        c.fill(x + r, y, x + w - r, y + 2, col);
        c.fill(x + r, y + h - 2, x + w - r, y + h, col);
        c.fill(x, y + r, x + 2, y + h - r, col);
        c.fill(x + w - 2, y + r, x + w, y + h - r, col);
        for (int i = 0; i < r; i++) {
            int out = inset(r, i);
            int in = i < 2 ? r : Math.max(out + 1, inset(r - 2, i - 2) + 2);
            for (int row : new int[]{y + i, y + h - 1 - i}) {
                c.fill(x + out, row, x + in, row + 1, col);
                c.fill(x + w - in, row, x + w - out, row + 1, col);
            }
        }
        rect(c, x + 2, y + 2, w - 4, h - 4, r - 2, fill);
    }

    private static int inset(int r, int row) {
        double d = r - row - 0.5;
        return (int) Math.round(r - Math.sqrt(Math.max(0, r * r - d * d)));
    }

    public void image(DrawContext c, Identifier id, int x, int y, int w, int h, int tw, int th, int tint) {
        c.drawTexture(RenderPipelines.GUI_TEXTURED, id, x, y, 0, 0, w, h, tw, th, tw, th, color(tint));
    }

    public void icon(DrawContext c, String name, int cx, int cy, int size, int tint) {
        image(c, Zenith.id("textures/icon/" + name + ".png"), cx - size / 2, cy - size / 2, size, size, 48, 48, tint);
    }

    /** Text vertically centred on cy; size is the line height in canvas pixels. */
    public void text(DrawContext c, String s, float x, float cy, float size, int argb) {
        int col = color(argb);
        if ((col >>> 24) < 8) return;
        float sc = size / 11f;
        c.getMatrices().pushMatrix();
        c.getMatrices().translate(x, cy - 4.5f * sc);
        c.getMatrices().scale(sc, sc);
        c.drawText(MinecraftClient.getInstance().textRenderer, Text.literal(s).setStyle(FONT), 0, 0, col, false);
        c.getMatrices().popMatrix();
    }

    public float width(String s, float size) {
        return MinecraftClient.getInstance().textRenderer.getWidth(Text.literal(s).setStyle(FONT)) * size / 11f;
    }
}
