package fr.ayy.client;

import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;

public class LibrarianDetector {
    public static boolean isNewLibrarian(MerchantScreen screen) {
        MerchantMenu menu = screen.getMenu();

        if (menu.getTraderXp() > 0) return false;

        for (MerchantOffer offer : menu.getOffers()) {
            if (isEmeraldToBookshelf(offer)) return true;
            if (isBookAndEmeraldToEnchantedBook(offer)) return true;
        }

        return false;
    }

    private static boolean isEmeraldToBookshelf(MerchantOffer offer) {
        return offer.getBaseCostA().is(Items.EMERALD)
            && offer.getResult().is(Items.BOOKSHELF);
    }

    private static boolean isBookAndEmeraldToEnchantedBook(MerchantOffer offer) {
    return offer.getBaseCostA().is(Items.EMERALD)
            && offer.getCostB().is(Items.BOOK)
            && offer.getResult().is(Items.ENCHANTED_BOOK);
    }
}
