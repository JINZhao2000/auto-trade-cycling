package fr.ayy.client;

import de.maxhenkel.tradecycling.net.CycleTradesPacket;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;

public class TradeCyclingBridge {
    public static void cycle(Minecraft client) {

        if (!(client.screen instanceof MerchantScreen)) {
            return;
        }

        if (client.player == null || client.getConnection() == null) {
            return;
        }

        ClientPlayNetworking.send(new CycleTradesPacket());
    }
}
