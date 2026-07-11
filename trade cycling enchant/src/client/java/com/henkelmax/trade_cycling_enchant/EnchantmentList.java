package com.henkelmax.trade_cycling_enchant;

import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.enchantment.Enchantment;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class EnchantmentList {
    private static List<EnchantmentEntry> enchantments;

    public static void init() {
        var client = Minecraft.getInstance();
        if (client.level == null) return;

        enchantments = new ArrayList<>();

        client.level.registryAccess()
            .lookupOrThrow(Registries.ENCHANTMENT)
            .listElements()
            .forEach(holder -> {
                Enchantment ench = holder.value();
                holder.unwrapKey().ifPresent(key -> {
                    Identifier id = key.identifier();
                    String name = ench.description().getString();
                    int maxLevel = ench.getMaxLevel();
                    enchantments.add(new EnchantmentEntry(id, name, ench, maxLevel));
                });
            });
    }

    public static List<EnchantmentEntry> getAll() {
        if (enchantments == null) {
            init();
        }
        if (enchantments == null) {
            return Collections.emptyList();
        }
        return enchantments;
    }

    public static List<EnchantmentEntry> search(String query) {
        if (query == null || query.isEmpty()) {
            return getAll();
        }
        String lowerQuery = query.toLowerCase();
        return getAll().stream()
            .filter(entry -> entry.name().toLowerCase().contains(lowerQuery) ||
                           entry.id().toString().toLowerCase().contains(lowerQuery))
            .collect(Collectors.toList());
    }

    public record EnchantmentEntry(Identifier id, String name, Enchantment enchantment, int maxLevel) {
        @Override
        public String toString() {
            return name;
        }
    }
}
