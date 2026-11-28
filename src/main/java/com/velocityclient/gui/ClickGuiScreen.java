package com.velocityclient.gui;

import com.velocityclient.module.ClientModule;
import com.velocityclient.module.ModuleManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Click;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.EnumMap;
import java.util.Map;

public final class ClickGuiScreen extends Screen {
    private static final int PANEL_W = 174;
    private static final int HEADER_H = 25;
    private static final int ROW_H = 22;
    private final Map<ClientModule.Category, int[]> positions = new EnumMap<>(ClientModule.Category.class);
    private ClientModule.Category dragging;
    private double dragX, dragY;
    private String search = "";
    private boolean searchFocused;

    public ClickGuiScreen() {
        super(Text.literal("VelocityClient"));
        positions.put(ClientModule.Category.VISUALS, new int[]{18, 42});
        positions.put(ClientModule.Category.HUD, new int[]{204, 42});
        positions.put(ClientModule.Category.UTILITY, new int[]{390, 42});
        positions.put(ClientModule.Category.CLIENT, new int[]{576, 42});
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0x99100D16);
        int topW = Math.min(440, width - 32);
        int topX = (width - topW) / 2;
        panel(context, topX, 10, topW, 28, 0xD86A5269, 0xFFFFBDEB);
        context.drawText(textRenderer, "VelocityClient", topX + 12, 20, 0xFFFFFFFF, true);
        context.drawText(textRenderer, "RIGHT SHIFT  •  CLIENT SETTINGS", topX + topW - 190, 20, 0xFFFFD6F2, true);

        for (ClientModule.Category category : ClientModule.Category.values()) {
            int[] pos = positions.get(category);
            int x = pos[0], y = pos[1];
            var modules = ModuleManager.in(category).stream()
                    .filter(m -> search.isBlank() || m.name().toLowerCase().contains(search.toLowerCase()))
                    .toList();
            if (ModuleManager.in(category).isEmpty()) continue;
            int h = HEADER_H + Math.max(1, modules.size()) * ROW_H + 8;
            panel(context, x, y, PANEL_W, h, 0xC94B3B50, 0xFFE9A8D5);
            context.fill(x + 1, y + 1, x + PANEL_W - 1, y + HEADER_H, 0xA76C536F);
            context.drawText(textRenderer, category.name(), x + 10, y + 9, 0xFFFFFFFF, true);
            context.drawText(textRenderer, "v", x + PANEL_W - 15, y + 9, 0xFFFFD8F0, true);
            if (modules.isEmpty()) {
                context.drawText(textRenderer, "No matching modules", x + 10, y + HEADER_H + 8, 0xFFBFAFBE, false);
            }
            for (int i = 0; i < modules.size(); i++) {
                ClientModule module = modules.get(i);
                int ry = y + HEADER_H + i * ROW_H;
                if (mouseX >= x && mouseX <= x + PANEL_W && mouseY >= ry && mouseY < ry + ROW_H) {
                    context.fill(x + 4, ry, x + PANEL_W - 4, ry + ROW_H, 0x667E5278);
                }
                context.drawText(textRenderer, module.name(), x + 10, ry + 7,
                        module.enabled() ? 0xFFFFA8DE : 0xFFE2D6E2, false);
                context.drawText(textRenderer, module.enabled() ? "ON" : "OFF", x + PANEL_W - 34, ry + 7,
                        module.enabled() ? 0xFFFF9BD8 : 0xFFB3A5B3, false);
            }
        }

        int searchY = height - 34;
        panel(context, width / 2 - 118, searchY, 236, 24, 0xD84B3B50, 0xFFE9A8D5);
        context.drawText(textRenderer, "Search: " + (search.isEmpty() ? "type to filter" : search), width / 2 - 108, searchY + 8, 0xFFFFE5F5, false);
        context.drawText(textRenderer, "Click a module to toggle  •  Drag panel headers  •  ESC to close", 12, height - 12, 0xFFCBBBCB, false);
        super.render(context, mouseX, mouseY, delta);
    }

    private void panel(DrawContext context, int x, int y, int w, int h, int fill, int border) {
        context.fill(x - 2, y - 2, x + w + 2, y + h + 2, 0x447F5B79);
        context.fill(x, y, x + w, y + h, fill);
        context.fill(x, y, x + w, y + 1, border);
        context.fill(x, y + h - 1, x + w, y + h, 0xFF80627D);
        context.fill(x, y, x + 1, y + h, 0xFFB58BAE);
        context.fill(x + w - 1, y, x + w, y + h, 0xFFB58BAE);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();
        if (button != GLFW.GLFW_MOUSE_BUTTON_1) return super.mouseClicked(click, doubled);
        for (ClientModule.Category category : ClientModule.Category.values()) {
            int[] pos = positions.get(category);
            int x = pos[0], y = pos[1];
            if (mouseX >= x && mouseX <= x + PANEL_W && mouseY >= y && mouseY <= y + HEADER_H) {
                dragging = category;
                dragX = mouseX - x;
                dragY = mouseY - y;
                return true;
            }
            var modules = ModuleManager.in(category).stream()
                    .filter(m -> search.isBlank() || m.name().toLowerCase().contains(search.toLowerCase())).toList();
            for (int i = 0; i < modules.size(); i++) {
                int rowY = y + HEADER_H + i * ROW_H;
                if (mouseX >= x && mouseX <= x + PANEL_W && mouseY >= rowY && mouseY < rowY + ROW_H) {
                    ModuleManager.toggle(modules.get(i));
                    return true;
                }
            }
        }
        searchFocused = mouseY >= height - 38 && mouseY <= height - 8;
        return true;
    }

    @Override
    public boolean mouseDragged(Click click, double deltaX, double deltaY) {
        double mouseX = click.x();
        double mouseY = click.y();
        if (dragging != null) {
            int[] pos = positions.get(dragging);
            pos[0] = Math.max(0, Math.min(width - PANEL_W, (int) (mouseX - dragX)));
            pos[1] = Math.max(0, Math.min(height - 80, (int) (mouseY - dragY)));
            return true;
        }
        return super.mouseDragged(click, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(Click click) {
        dragging = null;
        return super.mouseReleased(click);
    }

    @Override
    public boolean charTyped(CharInput input) {
        String typed = input.asString();
        if (searchFocused && !typed.isEmpty() && input.isValidChar()) {
            search += typed;
            return true;
        }
        return super.charTyped(input);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        int keyCode = input.key();
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            close();
            return true;
        }
        if (searchFocused && keyCode == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
            search = search.substring(0, search.length() - 1);
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
            search = search.substring(0, search.length() - 1);
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public boolean shouldPause() { return false; }
}
