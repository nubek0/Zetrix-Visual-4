package zetrix.visual;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class ConfigScreen extends Screen {
    public ConfigScreen() { super(Text.literal("Конфиги")); }

    @Override
    protected void init() {
        for (int i = 1; i <= 5; i++) {
            int slot = i, y = height / 2 - 80 + i * 24;
            addDrawableChild(ButtonWidget.builder(Text.literal("Сохранить в " + slot), b -> {
                Config.saveSlot(slot);
                b.setMessage(Text.literal("Сохранено ✔"));
            }).dimensions(width / 2 - 134, y, 120, 20).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("Загрузить " + slot), b ->
                    b.setMessage(Text.literal(Config.loadSlot(slot) ? "Загружено ✔" : "Пусто")))
                    .dimensions(width / 2 - 10, y, 120, 20).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("✖"), b -> {
                Config.deleteSlot(slot);
                b.setMessage(Text.literal("✔"));
            }).dimensions(width / 2 + 114, y, 20, 20).build());
        }
    }

    @Override
    public void close() { client.setScreen(new MenuScreen()); }
}
