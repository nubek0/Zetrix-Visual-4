package zetrix.visual;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import java.util.*;

public class MenuScreen extends Screen {
    private static final int W = 380, H = 256;
    private static final String[] TABS = {"✦ HUD", "❄ Эффекты", "⚡ Игрок", "☀ Инфо", "❖ Мир", "⚔ PvP"};
    private static final List<List<String>> GROUPS = List.of(
            List.of("watermark", "info", "keys", "armor", "target", "crosshair"),
            List.of("hit", "trail", "halo"),
            List.of("bright", "sprint", "zoom"),
            List.of("potions", "inventory", "durability", "cps", "compass", "clock", "server", "session", "biome", "modules", "photo"),
            List.of("jump", "circle", "arrows", "range", "durawarn", "death", "chunks", "norain", "nohurt", "smooth", "fov", "wallpaper"),
            List.of("hitsound", "killfx", "combo", "hit", "circle", "range", "durawarn"));
    private static int tab;
    private final Map<String, Float> anim = new HashMap<>();
    private String search = "";
    private float open;

    public MenuScreen() { super(Text.literal("Zetrix Visual")); }

    private int left() { return (width - W) / 2; }
    private int top() { return (height - H) / 2; }

    private List<String[]> shown() {
        List<String[]> out = new ArrayList<>();
        for (String[] m : Config.MODULES)
            if (search.isEmpty() ? GROUPS.get(tab).contains(m[0])
                    : m[1].toLowerCase().contains(search.toLowerCase())) out.add(m);
        return out.size() > 12 ? out.subList(0, 12) : out;
    }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private static void round(DrawContext c, int x, int y, int w, int h, int color) {
        c.fill(x + 3, y, x + w - 3, y + h, color);
        c.fill(x + 1, y + 1, x + 3, y + h - 1, color);
        c.fill(x + w - 3, y + 1, x + w - 1, y + h - 1, color);
        c.fill(x, y + 3, x + 1, y + h - 3, color);
        c.fill(x + w - 1, y + 3, x + w, y + h - 3, color);
    }

    private void button(DrawContext c, String text, int x, int y, int w, int color) {
        round(c, x, y, w, 18, color);
        c.drawCenteredTextWithShadow(textRenderer, text, x + w / 2, y + 5, 0xFFFFFFFF);
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        if (Config.data.blur) renderBackground(c, mx, my, delta);
        else c.fill(0, 0, width, height, 0x90000000);
        open += (1 - open) * Math.min(1, delta * 0.5f);
        c.getMatrices().push();
        c.getMatrices().translate(0, (1 - open) * 30, 0);
        int x = left(), y = top(), a = Config.accent();

        round(c, x - 1, y - 1, W + 2, H + 2, a & 0x66FFFFFF);
        round(c, x, y, W, H, 0xE6101017);
        round(c, x + 4, y + 4, 92, H - 8, 0xC0181822);
        c.drawTextWithShadow(textRenderer, "ZETRIX VISUAL", x + 12, y + 14, a);
        for (int i = 0; i < TABS.length; i++)
            button(c, TABS[i], x + 9, y + 34 + i * 20, 82, i == tab && search.isEmpty() ? a : 0xFF22222E);
        button(c, "Конфиги", x + 9, y + H - 98, 82, 0xFF2C2C3C);
        button(c, "Редактор HUD", x + 9, y + H - 75, 82, 0xFF2C2C3C);
        button(c, "Цвет", x + 9, y + H - 52, 82, a);
        button(c, Config.data.blur ? "Размытие: вкл" : "Размытие: выкл", x + 9, y + H - 29, 82, 0xFF2C2C3C);

        round(c, x + 102, y + 8, W - 110, 18, 0xFF1C1C27);
        c.drawTextWithShadow(textRenderer, search.isEmpty() ? "Поиск: начните печатать..." : search + "_",
                x + 109, y + 13, search.isEmpty() ? 0xFF6B6B7D : 0xFFFFFFFF);

        int i = 0;
        for (String[] m : shown()) {
            int cy = y + 32 + i++ * 16;
            boolean on = Config.on(m[0]);
            float t = anim.getOrDefault(m[0], on ? 1f : 0f);
            t += ((on ? 1 : 0) - t) * Math.min(1, delta * 0.4f);
            anim.put(m[0], t);
            round(c, x + 102, cy, W - 110, 15, in(mx, my, x + 102, cy, W - 110, 15) ? 0xFF2B2B3A : 0xC01A1A24);
            c.drawTextWithShadow(textRenderer, m[0].equals("hitsound") ? m[1] + ": " + Styles.SOUNDS[Math.floorMod(Config.data.hitSound, Styles.SOUNDS.length)] + " (ПКМ)"
                    : m[0].equals("killfx") ? m[1] + ": " + Styles.KILLS[Math.floorMod(Config.data.killStyle, Styles.KILLS.length)] + " (ПКМ)"
                    : m[1], x + 110, cy + 4, on ? 0xFFFFFFFF : 0xFF8A8A99);
            round(c, x + W - 40, cy + 3, 24, 9, on ? a : 0xFF44444F);
            int knob = x + W - 39 + Math.round(t * 15);
            c.fill(knob, cy + 4, knob + 7, cy + 11, 0xFFFFFFFF);
        }
        c.getMatrices().pop();
    }

    @Override
    public boolean mouseClicked(double mx, double my, int b) {
        int x = left(), y = top();
        if (b == 1) {
            int i = 0;
            for (String[] m : shown()) {
                if (!in(mx, my, x + 102, y + 32 + i++ * 16, W - 110, 15)) continue;
                if (m[0].equals("hitsound")) {
                    Config.data.hitSound = (Config.data.hitSound + 1) % Styles.SOUNDS.length;
                    Styles.sound();
                } else if (m[0].equals("killfx")) Config.data.killStyle = (Config.data.killStyle + 1) % Styles.KILLS.length;
                Config.save();
            }
            return true;
        }
        if (b != 0) return false;
        for (int i = 0; i < TABS.length; i++)
            if (in(mx, my, x + 9, y + 34 + i * 20, 82, 18)) { tab = i; search = ""; return true; }
        if (in(mx, my, x + 9, y + H - 98, 82, 18)) { client.setScreen(new ConfigScreen()); return true; }
        if (in(mx, my, x + 9, y + H - 75, 82, 18)) { client.setScreen(new HudEditor()); return true; }
        if (in(mx, my, x + 9, y + H - 52, 82, 18)) Config.data.color = (Config.data.color + 1) % Config.COLORS.length;
        else if (in(mx, my, x + 9, y + H - 29, 82, 18)) Config.data.blur = !Config.data.blur;
        else {
            int i = 0;
            for (String[] m : shown())
                if (in(mx, my, x + 102, y + 32 + i++ * 16, W - 110, 15)
                        && !Config.data.enabled.remove(m[0])) Config.data.enabled.add(m[0]);
        }
        Config.save();
        return true;
    }

    @Override
    public boolean charTyped(char ch, int mods) {
        if (search.length() < 20) search += ch;
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_RIGHT_SHIFT) { close(); return true; }
        if (key == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
            search = search.substring(0, search.length() - 1);
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean shouldPause() { return false; }
}
