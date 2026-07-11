package com.henkelmax.trade_cycling_enchant;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TradeCyclingEnchantMod implements ClientModInitializer {
    public static final String MOD_ID = "trade-cycling-enchant";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    
    @Override
    public void onInitializeClient() {
        LOGGER.info("Trade Cycling Enchant mod initializing...");
        LOGGER.info("Trade Cycling Enchant mod initialized!");
    }
}
