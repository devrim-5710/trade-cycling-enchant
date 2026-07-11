package com.henkelmax.trade_cycling_enchant.mixin;

import com.henkelmax.trade_cycling_enchant.gui.EnchantmentSearchPanel;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.client.input.MouseButtonEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MerchantScreen.class)
public abstract class TradingScreenMixin implements EnchantmentSearchPanel.Provider {
    @Unique
    private EnchantmentSearchPanel tradeCyclingEnchant$searchPanel;

    @Inject(method = "init", at = @At("TAIL"))
    private void onInit(CallbackInfo ci) {
        tradeCyclingEnchant$searchPanel = new EnchantmentSearchPanel((MerchantScreen)(Object)this);
        tradeCyclingEnchant$searchPanel.init();
    }

    @Inject(method = "extractContents", at = @At("TAIL"))
    private void onExtractContents(GuiGraphicsExtractor gfx, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (tradeCyclingEnchant$searchPanel != null) {
            tradeCyclingEnchant$searchPanel.render(gfx, mouseX, mouseY, delta);
        }
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void onMouseClicked(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
        if (tradeCyclingEnchant$searchPanel != null && tradeCyclingEnchant$searchPanel.mouseClicked(event, doubleClick)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "mouseDragged", at = @At("HEAD"), cancellable = true)
    private void onMouseDragged(MouseButtonEvent event, double deltaX, double deltaY, CallbackInfoReturnable<Boolean> cir) {
        if (tradeCyclingEnchant$searchPanel != null && tradeCyclingEnchant$searchPanel.mouseDragged(event, deltaX, deltaY)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "mouseReleased", at = @At("HEAD"), cancellable = true)
    private void onMouseReleased(MouseButtonEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (tradeCyclingEnchant$searchPanel != null && tradeCyclingEnchant$searchPanel.mouseReleased(event)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "mouseScrolled", at = @At("HEAD"), cancellable = true)
    private void onMouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount, CallbackInfoReturnable<Boolean> cir) {
        if (tradeCyclingEnchant$searchPanel != null && tradeCyclingEnchant$searchPanel.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount)) {
            cir.setReturnValue(true);
        }
    }

    @Override
    public EnchantmentSearchPanel getSearchPanel() {
        return tradeCyclingEnchant$searchPanel;
    }
}
