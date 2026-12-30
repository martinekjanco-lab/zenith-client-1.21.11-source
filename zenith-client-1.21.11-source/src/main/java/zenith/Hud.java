package zenith;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import java.util.ArrayDeque;

public final class Hud {
    private static final ArrayDeque<Long> LEFT = new ArrayDeque<>(), RIGHT = new ArrayDeque<>();

    public static void click(int button) {
        if (button == 0) LEFT.add(System.currentTimeMillis());
        if (button == 1) RIGHT.add(System.currentTimeMillis());
    }

    private static int cps(ArrayDeque<Long> q) {
        long cut = System.currentTimeMillis() - 1000;
        while (!q.isEmpty() && q.peek() < cut) q.poll();
        return q.size();
    }

    private static void label(DrawContext c, String s, int x, int y) {
        var font = MinecraftClient.getInstance().textRenderer;
        c.fill(x - 3, y - 3, x + font.getWidth(s) + 3, y + 10, 0x90101014);
        c.drawText(font, s, x, y, 0xFFFFFFFF, true);
    }

    private static void key(DrawContext c, String s, int x, int y, int w, boolean down) {
        var font = MinecraftClient.getInstance().textRenderer;
        c.fill(x, y, x + w, y + 18, down ? 0xD09D4DFF : 0x90101014);
        c.drawText(font, s, x + (w - font.getWidth(s)) / 2, y + 5, 0xFFFFFFFF, false);
    }

    public static void render(DrawContext c, RenderTickCounter counter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        int y = 6;
        if (Mod.FPS.on()) { label(c, mc.getCurrentFps() + " FPS", 6, y); y += 15; }
        if (Mod.CPS.on()) { label(c, cps(LEFT) + " | " + cps(RIGHT) + " CPS", 6, y); y += 15; }
        if (Mod.COORDS.on()) {
            label(c, String.format("XYZ %d %d %d", mc.player.getBlockX(), mc.player.getBlockY(), mc.player.getBlockZ()), 6, y);
            y += 15;
        }
        if (Mod.KEYS.on()) {
            var o = mc.options;
            key(c, "W", 26, y, 18, o.forwardKey.isPressed());
            key(c, "A", 6, y + 20, 18, o.leftKey.isPressed());
            key(c, "S", 26, y + 20, 18, o.backKey.isPressed());
            key(c, "D", 46, y + 20, 18, o.rightKey.isPressed());
            key(c, "LMB", 6, y + 40, 28, o.attackKey.isPressed());
            key(c, "RMB", 36, y + 40, 28, o.useKey.isPressed());
            key(c, "SPACE", 6, y + 60, 58, o.jumpKey.isPressed());
        }
        if (Mod.ARMOR.on()) {
            int ay = c.getScaledWindowHeight() / 2 - 36;
            int x = c.getScaledWindowWidth() - 22;
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack stack = mc.player.getEquippedStack(slot);
                if (!stack.isEmpty()) {
                    c.drawItem(stack, x, ay);
                    if (stack.isDamageable()) {
                        String left = String.valueOf(stack.getMaxDamage() - stack.getDamage());
                        label(c, left, x - mc.textRenderer.getWidth(left) - 6, ay + 4);
                    }
                }
                ay += 18;
            }
        }
    }
}
