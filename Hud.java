package zetrix.visual;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;

public class Hud {
    private static final int BG = 0xB0101016, WHITE = 0xFFFFFFFF;
    private static LivingEntity target;
    private static long seen;

    public static final String[] IDS = {"watermark", "info", "keys", "armor", "target",
            "potions", "inventory", "durability", "cps", "compass", "clock", "server", "session", "biome", "modules", "photo"};
    private static final int[][] SIZE = {{90, 16}, {120, 43}, {64, 64}, {72, 18}, {120, 36},
            {100, 50}, {164, 56}, {70, 46}, {70, 13}, {100, 13}, {60, 13}, {130, 13}, {90, 13}, {120, 13}, {90, 80}, {96, 54}};
    private static final long START = System.currentTimeMillis();
    private static final java.util.ArrayDeque<Long> LEFT = new java.util.ArrayDeque<>(), RIGHT = new java.util.ArrayDeque<>();
    private static boolean wasLeft, wasRight;

    public static float[] pos(int i) {
        float[][] def = {{6, 6}, {6, 26}, {6, 75}, {6, 145}, {6, 170},
            {140, 6}, {140, 62}, {140, 124}, {250, 6}, {250, 22}, {250, 38}, {250, 54}, {250, 70}, {250, 86}, {340, 6}, {340, 100}};
        return Config.data.pos.computeIfAbsent(IDS[i], k -> new float[]{def[i][0], def[i][1], 1f});
    }

    public static boolean hit(int i, double mx, double my) {
        float[] p = pos(i);
        return mx >= p[0] && my >= p[1] && mx < p[0] + SIZE[i][0] * p[2] && my < p[1] + SIZE[i][1] * p[2];
    }

    public static void render(DrawContext c) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden || mc.getDebugHud().shouldShowDebugHud()
                || mc.currentScreen instanceof HudEditor) return;
        long now = System.currentTimeMillis();
        boolean l = mc.options.attackKey.isPressed(), r = mc.options.useKey.isPressed();
        if (l && !wasLeft) LEFT.add(now);
        if (r && !wasRight) RIGHT.add(now);
        wasLeft = l;
        wasRight = r;
        while (!LEFT.isEmpty() && now - LEFT.peek() > 1000) LEFT.poll();
        while (!RIGHT.isEmpty() && now - RIGHT.peek() > 1000) RIGHT.poll();
        for (int i = 0; i < IDS.length; i++) if (Config.on(IDS[i])) draw(c, i, false);
        if (Config.on("crosshair")) {
            int x = c.getScaledWindowWidth() / 2, y = c.getScaledWindowHeight() / 2, a = Config.accent();
            c.fill(x - 6, y, x - 2, y + 1, a);
            c.fill(x + 3, y, x + 7, y + 1, a);
            c.fill(x, y - 6, x + 1, y - 2, a);
            c.fill(x, y + 3, x + 1, y + 7, a);
        }
    }

    public static void draw(DrawContext c, int i, boolean preview) {
        MinecraftClient mc = MinecraftClient.getInstance();
        var p = mc.player;
        var tr = mc.textRenderer;
        float[] at = pos(i);
        c.getMatrices().push();
        c.getMatrices().translate(at[0], at[1], 0);
        c.getMatrices().scale(at[2], at[2], 1);
        if (i == 0) {
            box(c, 0, 0, 90, 16);
            c.drawTextWithShadow(tr, "Zetrix Visual", 8, 4, Config.accent());
        } else if (i == 1) {
            var net = mc.getNetworkHandler();
            var e = net == null ? null : net.getPlayerListEntry(p.getUuid());
            String[] lines = {"FPS: " + mc.getCurrentFps(), "Пинг: " + (e == null ? 0 : e.getLatency()) + " мс",
                    "XYZ: " + p.getBlockX() + " " + p.getBlockY() + " " + p.getBlockZ()};
            box(c, 0, 0, 120, 43);
            for (int n = 0; n < 3; n++) c.drawTextWithShadow(tr, lines[n], 7, 4 + n * 13, WHITE);
        } else if (i == 2) {
            var o = mc.options;
            key(c, "W", 22, 0, 20, o.forwardKey);
            key(c, "A", 0, 22, 20, o.leftKey);
            key(c, "S", 22, 22, 20, o.backKey);
            key(c, "D", 44, 22, 20, o.rightKey);
            key(c, "ЛКМ", 0, 44, 31, o.attackKey);
            key(c, "ПКМ", 33, 44, 31, o.useKey);
        } else if (i == 3) {
            if (preview) box(c, 0, 0, 72, 18);
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            for (int n = 0; n < 4; n++) {
                ItemStack s = p.getEquippedStack(slots[n]);
                c.drawItem(s, n * 18, 0);
                c.drawStackOverlay(tr, s, n * 18, 0);
            }
        } else if (i == 4) {
            long now = System.currentTimeMillis();
            if (mc.targetedEntity instanceof LivingEntity e) { target = e; seen = now; }
            LivingEntity t = preview ? p : target;
            if (t != null && t.isAlive() && (preview || now - seen < 2000)) {
                float part = Math.min(1f, t.getHealth() / t.getMaxHealth());
                box(c, 0, 0, 120, 36);
                c.drawTextWithShadow(tr, t.getName(), 6, 5, WHITE);
                c.drawTextWithShadow(tr, String.format("HP: %.1f", t.getHealth()), 6, 16, 0xFFBBBBBB);
                c.fill(6, 28, 114, 32, 0xFF333340);
                c.fill(6, 28, 6 + (int) (108 * part), 32, Config.accent());
            }
        }
        if (i == 5) {
            int y = 0;
            for (var e : p.getStatusEffects()) {
                if (y >= 48) break;
                int sec = e.getDuration() / 20;
                String time = e.isInfinite() ? "∞" : String.format("%d:%02d", sec / 60, sec % 60);
                line(c, e.getEffectType().value().getName().getString() + " " + (e.getAmplifier() + 1) + "  " + time, y);
                y += 14;
            }
            if (preview && y == 0) line(c, "Эффекты зелий", 0);
        } else if (i == 6) {
            box(c, 0, 0, 164, 56);
            for (int n = 0; n < 27; n++) {
                ItemStack st = p.getInventory().main.get(n + 9);
                int x = 3 + n % 9 * 18, y = 2 + n / 9 * 18;
                c.drawItem(st, x, y);
                c.drawStackOverlay(tr, st, x, y);
            }
        } else if (i == 7) {
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            String[] names = {"Шлем", "Нагр.", "Поножи", "Ботинки"};
            int y = 0;
            for (int n = 0; n < 4; n++) {
                ItemStack st = p.getEquippedStack(slots[n]);
                if (!st.isDamageable()) continue;
                line(c, names[n] + " " + (st.getMaxDamage() - st.getDamage()) * 100 / st.getMaxDamage() + "%", y);
                y += 11;
            }
            if (preview && y == 0) line(c, "Прочность", 0);
        } else if (i == 8) {
            line(c, "CPS " + LEFT.size() + " | " + RIGHT.size(), 0);
        } else if (i == 9) {
            String[] dirs = {"Юг", "Ю-З", "Запад", "С-З", "Север", "С-В", "Восток", "Ю-В"};
            float yaw = ((p.getYaw() % 360) + 360) % 360;
            line(c, dirs[Math.round(yaw / 45) % 8] + "  " + (int) yaw + "°", 0);
        } else if (i == 10) {
            line(c, java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")), 0);
        } else if (i == 11) {
            var server = mc.getCurrentServerEntry();
            line(c, server == null ? "Одиночная игра" : server.address, 0);
        } else if (i == 12) {
            long sec = (System.currentTimeMillis() - START) / 1000;
            line(c, String.format("Сессия %d:%02d:%02d", sec / 3600, sec / 60 % 60, sec % 60), 0);
        } else if (i == 13) {
            var key = mc.world.getBiome(p.getBlockPos()).getKey();
            key.ifPresent(k -> line(c, net.minecraft.text.Text.translatable(
                    "biome." + k.getValue().getNamespace() + "." + k.getValue().getPath()).getString(), 0));
        } else if (i == 14) {
            int y = 0;
            for (String[] m : Config.MODULES) {
                if (!Config.on(m[0]) || m[0].equals("modules")) continue;
                line(c, m[1], y);
                y += 11;
            }
        }
        if (i == 15 && !Wallpaper.image(c, Config.data.photo, 0, 0, 96, 54) && preview) line(c, "Выберите фото", 0);
        c.getMatrices().pop();
    }

    private static void line(DrawContext c, String text, int y) {
        var tr = MinecraftClient.getInstance().textRenderer;
        box(c, 0, y, tr.getWidth(text) + 12, 13);
        c.drawTextWithShadow(tr, text, 7, y + 3, WHITE);
    }

    private static void box(DrawContext c, int x, int y, int w, int h) {
        c.fill(x, y, x + w, y + h, BG);
        c.fill(x, y, x + 2, y + h, Config.accent());
    }

    private static void key(DrawContext c, String name, int x, int y, int w, KeyBinding k) {
        var tr = MinecraftClient.getInstance().textRenderer;
        c.fill(x, y, x + w, y + 20, k.isPressed() ? Config.accent() : BG);
        c.drawCenteredTextWithShadow(tr, name, x + w / 2, y + 6, WHITE);
    }
}
