package zetrix.visual;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;
import java.util.*;

public class Config {
    public static final String[][] MODULES = {
        {"watermark", "Ватермарка"}, {"info", "FPS / Пинг / XYZ"},
        {"keys", "Клавиши WASD"}, {"armor", "Броня"},
        {"target", "Target HUD"}, {"crosshair", "Прицел"},
        {"hit", "Эффект удара"}, {"trail", "След"},
        {"halo", "Нимб"}, {"bright", "Яркость"},
        {"sprint", "Авто-спринт"}, {"zoom", "Зум (C)"},
        {"potions", "Эффекты зелий"}, {"inventory", "Инвентарь"},
        {"durability", "Прочность брони"}, {"cps", "CPS"},
        {"compass", "Компас"}, {"clock", "Часы"},
        {"server", "Сервер"}, {"session", "Время сессии"},
        {"biome", "Биом"}, {"modules", "Список функций"},
        {"jump", "Круги при прыжке"}, {"circle", "Круг под целью"},
        {"arrows", "След стрел"}, {"range", "Дистанция до цели"},
        {"durawarn", "Предупреждение о поломке"}, {"death", "Координаты смерти"},
        {"chunks", "Границы чанков"}, {"norain", "Без дождя"},
        {"nohurt", "Без тряски от урона"}, {"smooth", "Плавная камера"}, {"fov", "FOV 100"}, {"wallpaper", "Свои обои в меню"},
        {"photo", "Фото на экране"}, {"hitsound", "Звук удара"}, {"killfx", "Эффект убийства"}, {"combo", "Счётчик комбо"}
    };
    public static final int[] COLORS = {0xFFFF5FA2, 0xFF9B6BFF, 0xFF4FC3FF, 0xFF5CE68A, 0xFFFFB84D};
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("zetrix_visual.json");

    public Set<String> enabled = new HashSet<>(List.of("watermark", "info", "keys", "armor", "target", "hit", "zoom"));
    public int color = 0;
    public boolean blur = true;
    public int hitSound = 0, killStyle = 0;
    public String wallpaper = "mc:sunset", photo = "";
    public float handScale = 1f, fireDown = 0f;
    public Map<String, float[]> pos = new HashMap<>();

    public static Config data = load();

    public static boolean on(String id) { return data.enabled.contains(id); }
    public static int accent() { return COLORS[Math.floorMod(data.color, COLORS.length)]; }

    private static Path slot(int n) { return FILE.resolveSibling("zetrix_profile_" + n + ".json"); }

    public static void saveSlot(int n) {
        try { Files.writeString(slot(n), new Gson().toJson(data)); }
        catch (Exception e) { e.printStackTrace(); }
    }

    public static void deleteSlot(int n) {
        try { Files.deleteIfExists(slot(n)); }
        catch (Exception e) { e.printStackTrace(); }
    }

    public static boolean loadSlot(int n) {
        try {
            Config c = new Gson().fromJson(Files.readString(slot(n)), Config.class);
            if (c == null || c.enabled == null) return false;
            data = c;
            save();
            return true;
        } catch (Exception e) { return false; }
    }

    private static Config load() {
        try {
            Config c = new Gson().fromJson(Files.readString(FILE), Config.class);
            if (c != null && c.enabled != null) return c;
        } catch (Exception ignored) { }
        return new Config();
    }

    public static void save() {
        try { Files.writeString(FILE, new Gson().toJson(data)); }
        catch (Exception e) { e.printStackTrace(); }
    }
}
