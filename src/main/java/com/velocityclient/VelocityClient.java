package com.velocityclient;

import com.velocityclient.gui.ClickGuiScreen;
import com.velocityclient.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public final class VelocityClient implements ClientModInitializer {
    public static final String MOD_ID = "velocityclient";
    private boolean rightShiftWasDown;

    @Override
    public void onInitializeClient() {
        ModuleManager.load();
        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT,
                Identifier.of(MOD_ID, "client_hud"),
                ModuleManager::renderHud
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.getWindow() == null) return;
            boolean down = GLFW.glfwGetKey(client.getWindow().getHandle(), GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
            if (down && !rightShiftWasDown && client.screen == null) {
                client.setScreen(new ClickGuiScreen());
            }
            rightShiftWasDown = down;
            ModuleManager.tick(client);
        });
    }
}
