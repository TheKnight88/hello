package com.velocityclient.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.util.Identifier;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public final class ModuleManager {
    private static final List<ClientModule> MODULES = new ArrayList<>();
    private static final Path CONFIG = Path.of("config", "velocityclient.properties");
    private static double oldGamma = 1.0;
    private static double oldFov = 70.0;
    private static boolean capturedOptions;

    static {
        MODULES.add(new ClientModule("Fullbright", "Raises local gamma for clearer visibility", ClientModule.Category.VISUALS, false));
        MODULES.add(new ClientModule("Zoom", "Temporarily narrows your field of view", ClientModule.Category.VISUALS, false));
        MODULES.add(new ClientModule("FPS HUD", "Displays the current client FPS", ClientModule.Category.HUD, true));
        MODULES.add(new ClientModule("Coordinates HUD", "Displays your XYZ coordinates", ClientModule.Category.HUD, true));
        MODULES.add(new ClientModule("Keystrokes HUD", "Displays movement key states", ClientModule.Category.HUD, false));
        MODULES.add(new ClientModule("Compact HUD", "Uses a smaller HUD layout", ClientModule.Category.UTILITY, false));
    }

    private ModuleManager() { }

    public static List<ClientModule> all() { return MODULES; }

    public static List<ClientModule> in(ClientModule.Category category) {
        return MODULES.stream().filter(m -> m.category() == category).toList();
    }

    public static ClientModule find(String name) {
        return MODULES.stream().filter(m -> m.name().equalsIgnoreCase(name)).findFirst().orElse(null);
    }

    public static void toggle(ClientModule module) {
        if (module == null) return;
        module.toggle();
        save();
        applyOptions(MinecraftClient.getInstance());
    }

    public static void load() {
        try {
            if (!Files.exists(CONFIG)) return;
            Properties properties = new Properties();
            try (InputStream in = Files.newInputStream(CONFIG)) { properties.load(in); }
            for (ClientModule module : MODULES) {
                module.setEnabled(Boolean.parseBoolean(properties.getProperty(module.name(), Boolean.toString(module.enabled()))));
            }
        } catch (IOException ignored) { }
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG.getParent());
            Properties properties = new Properties();
            for (ClientModule module : MODULES) properties.setProperty(module.name(), Boolean.toString(module.enabled()));
            try (OutputStream out = Files.newOutputStream(CONFIG)) { properties.store(out, "VelocityClient settings"); }
        } catch (IOException ignored) { }
    }

    public static void tick(MinecraftClient client) {
        if (client == null || client.options == null) return;
        applyOptions(client);
    }

    private static void applyOptions(MinecraftClient client) {
        if (client == null || client.options == null) return;
        if (!capturedOptions) {
            oldGamma = client.options.getGamma().getValue();
            oldFov = client.options.getFov().getValue();
            capturedOptions = true;
        }
        client.options.getGamma().setValue(isEnabled("Fullbright") ? 16.0 : oldGamma);
        client.options.getFov().setValue(isEnabled("Zoom") ? 30 : (int) oldFov);
    }

    public static boolean isEnabled(String name) {
        ClientModule module = find(name);
        return module != null && module.enabled();
    }

    public static void renderHud(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) return;
        int x = 8;
        int y = 8;
        int line = 11;
        int color = 0xFFFFD7F0;
        boolean compact = isEnabled("Compact HUD");
        if (isEnabled("FPS HUD")) {
            String fps = "FPS: " + client.getCurrentFps();
            drawLine(context, client, fps, x, y, color, compact);
            y += line;
        }
        if (isEnabled("Coordinates HUD")) {
            String coords = String.format("XYZ: %.1f / %.1f / %.1f", client.player.getX(), client.player.getY(), client.player.getZ());
            drawLine(context, client, coords, x, y, color, compact);
            y += line;
        }
        if (isEnabled("Keystrokes HUD")) {
            String keys = (client.options.forwardKey.isPressed() ? "W" : "w") + "  "
                    + (client.options.leftKey.isPressed() ? "A" : "a") + "  "
                    + (client.options.backKey.isPressed() ? "S" : "s") + "  "
                    + (client.options.rightKey.isPressed() ? "D" : "d") + "  "
                    + (client.options.jumpKey.isPressed() ? "SPACE" : "space");
            drawLine(context, client, keys, x, y, color, compact);
        }
    }

    private static void drawLine(DrawContext context, MinecraftClient client, String text, int x, int y, int color, boolean compact) {
        int width = client.textRenderer.getWidth(text);
        context.fill(x - 3, y - 3, x + width + 4, y + 9, 0x88301F31);
        context.drawText(client.textRenderer, text, x, y - (compact ? 1 : 0), color, true);
    }
}
