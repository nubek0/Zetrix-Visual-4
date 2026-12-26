package zetrix.visual;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.network.AllowedAddressResolver;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.text.Text;
import java.net.Socket;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class FriendsScreen extends Screen {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("zetrix_friends.json");
    private final Screen parent;
    private final List<String[]> friends = load();
    private final Map<String, Boolean> status = new ConcurrentHashMap<>();
    private TextFieldWidget nick, ip;

    public FriendsScreen(Screen parent) {
        super(Text.literal("Друзья"));
        this.parent = parent;
    }

    private static List<String[]> load() {
        try {
            String[][] data = new Gson().fromJson(Files.readString(FILE), String[][].class);
            if (data != null) return new ArrayList<>(Arrays.asList(data));
        } catch (Exception ignored) { }
        return new ArrayList<>();
    }

    private void save() {
        try { Files.writeString(FILE, new Gson().toJson(friends)); }
        catch (Exception e) { e.printStackTrace(); }
    }

    private void check(String address) {
        // класс подключения игры должен загрузиться в основном потоке, иначе ломается вход на все серверы
        var resolver = AllowedAddressResolver.DEFAULT;
        Thread thread = new Thread(() -> {
            boolean ok = false;
            try (Socket socket = new Socket()) {
                var resolved = resolver.resolve(ServerAddress.parse(address));
                if (resolved.isPresent()) {
                    socket.connect(resolved.get().getInetSocketAddress(), 3000);
                    ok = true;
                }
            } catch (Exception ignored) { }
            status.put(address, ok);
        }, "zetrix-ping");
        thread.setContextClassLoader(FriendsScreen.class.getClassLoader());
        thread.setDaemon(true);
        thread.start();
    }

    @Override
    protected void init() {
        int x = width / 2 - 150;
        nick = new TextFieldWidget(textRenderer, x, 30, 90, 20, Text.literal("Ник"));
        nick.setPlaceholder(Text.literal("Ник друга"));
        ip = new TextFieldWidget(textRenderer, x + 94, 30, 140, 20, Text.literal("IP"));
        ip.setMaxLength(100);
        ip.setPlaceholder(Text.literal("IP сервера"));
        addDrawableChild(nick);
        addDrawableChild(ip);
        addDrawableChild(ButtonWidget.builder(Text.literal("Добавить"), b -> {
            if (nick.getText().isBlank() || ip.getText().isBlank() || friends.size() >= 6) return;
            friends.add(new String[]{nick.getText().trim(), ip.getText().trim()});
            save();
            clearAndInit();
        }).dimensions(x + 238, 30, 62, 20).build());

        for (int i = 0; i < friends.size(); i++) {
            String[] f = friends.get(i);
            int y = 60 + i * 24;
            check(f[1]);
            addDrawableChild(ButtonWidget.builder(Text.literal("Подключиться"), b ->
                    ConnectScreen.connect(this, client, ServerAddress.parse(f[1]),
                            new ServerInfo(f[0], f[1], ServerInfo.ServerType.OTHER), false, null))
                    .dimensions(x + 180, y, 96, 20).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("✖"), b -> {
                friends.remove(f);
                save();
                clearAndInit();
            }).dimensions(x + 280, y, 20, 20).build());
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Назад"), b -> close())
                .dimensions(width / 2 - 60, height - 30, 120, 20).build());
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        super.render(c, mx, my, delta);
        c.drawCenteredTextWithShadow(textRenderer, "Друзья Zetrix (статус — это статус сервера)", width / 2, 12, Config.accent());
        int x = width / 2 - 150;
        for (int i = 0; i < friends.size(); i++) {
            String[] f = friends.get(i);
            Boolean ok = status.get(f[1]);
            c.drawTextWithShadow(textRenderer, f[0], x, 66 + i * 24, 0xFFFFFFFF);
            c.drawTextWithShadow(textRenderer, ok == null ? "проверка..." : ok ? "сервер онлайн" : "сервер офлайн",
                    x + 90, 66 + i * 24, ok == null ? 0xFFAAAAAA : ok ? 0xFF5CE68A : 0xFFFF5F5F);
        }
    }

    @Override
    public void close() { client.setScreen(parent); }
}
