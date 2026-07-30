package fr.ayy.client;

import org.lwjgl.glfw.GLFW;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
// import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.MerchantMenu;

public class AutotradecyclingClient implements ClientModInitializer {
	private static boolean running = false;

    private static long lastCycleTime = 0L;

    private static final long COOLDOWN_MS = 50L;

    private static final int KEY = GLFW.GLFW_KEY_D;

	@Override
	public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {

        if (!(screen instanceof MerchantScreen)) {
            return;
        }
        MerchantScreen merchantScreen = (MerchantScreen) screen;

        ScreenKeyboardEvents.afterKeyPress(screen).register(
            (s, context) -> {
                if (context.key() != KEY) {
                    return;
                }
                if (LibrarianDetector.isNewLibrarian(merchantScreen)) {
                    // client.player.displayClientMessage(Component.literal("Start"), false);
                    startCycling(client);
                }
            });
        });
        ClientTickEvents.END_CLIENT_TICK.register(this::onClientTick);
	}

	private void onClientTick(Minecraft client) {
        if (client.player == null) return;
        if (!running) return;

        if (!(client.screen instanceof MerchantScreen screen)) {
            stopCycling();
            return;
        }

        long now = System.currentTimeMillis();
        if (now - lastCycleTime < COOLDOWN_MS) return;

        MerchantMenu menu = screen.getMenu();

        if (TradeMatcher.hasWantedTrade(menu.getOffers())) {
            stopCycling();
            return;
        }

        TradeCyclingBridge.cycle(client);

        lastCycleTime = now;
    }

    private static void startCycling(Minecraft client) {
        if (client.player == null) return;

        if (!(client.screen instanceof MerchantScreen)) return;

        if (running) return;

        running = true;
        lastCycleTime = 0L;
    }

    private static void stopCycling() {
        running = false;
    }
}