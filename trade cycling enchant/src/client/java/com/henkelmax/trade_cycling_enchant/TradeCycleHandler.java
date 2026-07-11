package com.henkelmax.trade_cycling_enchant;

import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import java.lang.reflect.Method;

public class TradeCycleHandler {
    private static TradeCycleHandler instance;
    private volatile boolean isCycling;
    private volatile int cycleCount;
    private volatile int cycleDelay = 250;
    private Identifier targetEnchantmentId;
    private Method cycleMethod;

    private TradeCycleHandler() {
        this.isCycling = false;
        this.cycleCount = 0;
        findCycleMethod();
    }

    public static TradeCycleHandler getInstance() {
        if (instance == null) {
            instance = new TradeCycleHandler();
        }
        return instance;
    }

    private void findCycleMethod() {
        try {
            Class<?> clazz = Class.forName("de.maxhenkel.tradecycling.FabricTradeCyclingClientMod");
            cycleMethod = clazz.getMethod("sendCycleTradesPacket");
            TradeCyclingEnchantMod.LOGGER.info("Found Trade Cycling packet method");
        } catch (Exception e) {
            TradeCyclingEnchantMod.LOGGER.warn("Could not find Trade Cycling mod");
        }
    }

    public void startCycling(Enchantment enchantment) {
        if (isCycling) return;

        Identifier id = resolveEnchantmentId(enchantment);
        if (id == null) {
            TradeCyclingEnchantMod.LOGGER.error("Could not resolve enchantment ID");
            return;
        }

        this.targetEnchantmentId = id;
        this.isCycling = true;
        this.cycleCount = 0;

        TradeCyclingEnchantMod.LOGGER.info("Starting cycle for: {}", id);

        new Thread(this::cycleThread).start();
    }

    private Identifier resolveEnchantmentId(Enchantment ench) {
        var client = Minecraft.getInstance();
        if (client.level == null) return null;

        try {
            var lookup = client.level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            final Identifier[] found = {null};
            String targetName = ench.description().getString();
            lookup.listElements().forEach(holder -> {
                if (holder.value() == ench || holder.value().description().getString().equals(targetName)) {
                    holder.unwrapKey().ifPresent(key -> found[0] = key.identifier());
                }
            });
            return found[0];
        } catch (Exception e) {
            return null;
        }
    }

    public void stopCycling() {
        this.isCycling = false;
        this.targetEnchantmentId = null;
        this.cycleCount = 0;
    }

    public void setCycleDelay(int delay) {
        this.cycleDelay = Math.max(50, Math.min(2000, delay));
    }

    public int getCycleDelay() {
        return cycleDelay;
    }

    private void cycleThread() {
        Minecraft client = Minecraft.getInstance();

        while (isCycling) {
            try {
                Thread.sleep(cycleDelay);

                if (client.player == null) {
                    stopCycling();
                    return;
                }

                if (hasTargetEnchantment(client)) {
                    TradeCyclingEnchantMod.LOGGER.info("Target found after {} cycles!", cycleCount);
                    client.execute(() ->
                        client.gui.hud.setOverlayMessage(
                            Component.literal("\u00a7a\u2714 Target enchantment found!"), false));
                    isCycling = false;
                    return;
                }

                sendCyclePacket();
                cycleCount++;

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                stopCycling();
                return;
            } catch (Exception e) {
                TradeCyclingEnchantMod.LOGGER.error("Error during cycling", e);
                stopCycling();
                return;
            }
        }
    }

    private boolean hasTargetEnchantment(Minecraft client) {
        if (client.player == null) return false;

        AbstractContainerMenu menu = client.player.containerMenu;
        if (menu instanceof MerchantMenu merchantMenu) {
            MerchantOffers offers = merchantMenu.getOffers();
            for (int i = 0; i < offers.size(); i++) {
                if (offerMatchesTarget(offers.get(i))) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean offerMatchesTarget(MerchantOffer offer) {
        ItemStack result = offer.getResult();
        if (result.isEmpty()) return false;

        if (result.is(Items.ENCHANTED_BOOK)) {
            ItemEnchantments storedEnchantments = result.get(DataComponents.STORED_ENCHANTMENTS);
            if (storedEnchantments != null && !storedEnchantments.isEmpty()) {
                for (var entry : storedEnchantments.entrySet()) {
                    var holder = entry.getKey();
                    var keyOpt = holder.unwrapKey();
                    if (keyOpt.isPresent() && keyOpt.get().identifier().equals(targetEnchantmentId)) {
                        return true;
                    }
                }
            }

            ItemEnchantments appliedEnchantments = result.get(DataComponents.ENCHANTMENTS);
            if (appliedEnchantments != null && !appliedEnchantments.isEmpty()) {
                for (var entry : appliedEnchantments.entrySet()) {
                    var holder = entry.getKey();
                    var keyOpt = holder.unwrapKey();
                    if (keyOpt.isPresent() && keyOpt.get().identifier().equals(targetEnchantmentId)) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    private void sendCyclePacket() {
        try {
            if (cycleMethod != null) {
                Object inst = Class.forName("de.maxhenkel.tradecycling.FabricTradeCyclingClientMod")
                    .getMethod("instance")
                    .invoke(null);
                cycleMethod.invoke(inst);
            }
        } catch (Exception e) {
            TradeCyclingEnchantMod.LOGGER.error("Failed to send cycle packet", e);
            stopCycling();
        }
    }

    public boolean isCycling() {
        return isCycling;
    }

    public int getCycleCount() {
        return cycleCount;
    }
}
