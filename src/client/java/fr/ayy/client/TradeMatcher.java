package fr.ayy.client;

import java.util.Set;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.item.enchantment.Enchantment;

public class TradeMatcher {
    private static final Set<ResourceKey<Enchantment>> TARGETS = Set.of(
        Enchantments.AQUA_AFFINITY,
        Enchantments.BANE_OF_ARTHROPODS,
        Enchantments.BLAST_PROTECTION,
        Enchantments.BREACH,
        Enchantments.CHANNELING,
        Enchantments.BINDING_CURSE,
        Enchantments.VANISHING_CURSE,
        Enchantments.DENSITY,
        Enchantments.DEPTH_STRIDER,
        Enchantments.EFFICIENCY,
        Enchantments.FEATHER_FALLING,
        Enchantments.FIRE_ASPECT,
        Enchantments.FIRE_PROTECTION,
        Enchantments.FLAME,
        Enchantments.FORTUNE,
        Enchantments.FROST_WALKER,
        Enchantments.IMPALING,
        Enchantments.INFINITY,
        Enchantments.KNOCKBACK,
        Enchantments.LOOTING,
        Enchantments.LOYALTY,
        Enchantments.LUCK_OF_THE_SEA,
        Enchantments.LURE,
        Enchantments.MENDING,
        Enchantments.MULTISHOT,
        Enchantments.PIERCING,
        Enchantments.POWER,
        Enchantments.PROJECTILE_PROTECTION,
        Enchantments.PROTECTION,
        Enchantments.PUNCH,
        Enchantments.QUICK_CHARGE,
        Enchantments.RESPIRATION,
        Enchantments.RIPTIDE,
        Enchantments.SHARPNESS,
        Enchantments.SILK_TOUCH,
        Enchantments.SMITE,
        Enchantments.SOUL_SPEED,
        Enchantments.SWEEPING_EDGE,
        Enchantments.SWIFT_SNEAK,
        Enchantments.THORNS,
        Enchantments.UNBREAKING,
        Enchantments.WIND_BURST
    );


    public static boolean hasWantedTrade(MerchantOffers offers) {
        for (MerchantOffer offer : offers) {
            if (isWantedTrade(offer)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isWantedTrade(MerchantOffer offer) {
        ItemStack sellItem = offer.getResult();
        if (!sellItem.is(Items.ENCHANTED_BOOK)) {
            return false;
        }

        ItemStack cost = offer.getBaseCostA();

        if (!cost.is(Items.EMERALD)) {
            return false;
        }

        int emeraldPrice = cost.getCount();

        ItemEnchantments enchantments = sellItem.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY);

        if (enchantments.isEmpty()) {
            return false;
        }

        for (Holder<Enchantment> enchantment : enchantments.keySet()) {
            if (!TARGETS.contains(enchantment.unwrapKey().orElse(null))) {
                continue;
            }

            int level = enchantments.getLevel(enchantment);

            int maxLevel = enchantment.value().getMaxLevel();

            if (level != maxLevel) continue;

            boolean doublePrice = enchantment.is(EnchantmentTags.DOUBLE_TRADE_PRICE);

            int lowest = 2 + 3 * level;
            int highest = 6 + 13 * level;

            if (doublePrice) {
                lowest = 2 * lowest;
                highest = 2 * highest;
            }

            highest = Math.min(highest, 64);

            float maxAcceptablePrice = Mth.lerp(0.33333334F, (float)lowest, (float)highest);

            if (emeraldPrice < maxAcceptablePrice) {
                return true;
            }
        }

        return false;
    }
}
