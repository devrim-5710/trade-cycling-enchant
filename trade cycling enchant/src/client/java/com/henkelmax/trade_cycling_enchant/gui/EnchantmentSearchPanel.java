package com.henkelmax.trade_cycling_enchant.gui;

import com.henkelmax.trade_cycling_enchant.EnchantmentList;
import com.henkelmax.trade_cycling_enchant.TradeCycleHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class EnchantmentSearchPanel {
    private final MerchantScreen screen;
    private int panelX;
    private int panelY;
    private int panelWidth;
    private int panelHeight;

    private Button startButton;
    private Button stopButton;

    private List<EnchantmentList.EnchantmentEntry> allEnchantments;
    private List<EnchantmentList.EnchantmentEntry> filteredEnchantments;
    private EnchantmentList.EnchantmentEntry selectedEnchantment;
    private int selectedLevel;
    private int scrollOffset;
    private int listY;
    private int listHeight;
    private int maxVisible;

    private int speedDelay = 250;
    private boolean draggingSlider;

    private static final int ENTRY_HEIGHT = 14;
    private static final int LEVEL_BUTTON_HEIGHT = 14;
    private static final int LEVEL_BUTTON_WIDTH = 22;
    private static final int PADDING = 6;
    private static final int MIN_PANEL_WIDTH = 150;
    private static final int MAX_PANEL_WIDTH = 200;

    private static final int COL_BG = 0xF0101014;
    private static final int COL_BG_LIGHTER = 0xFC1C1C22;
    private static final int COL_BORDER = 0xFF3A3A40;
    private static final int COL_BORDER_LIGHT = 0xFF4A4A52;
    private static final int COL_ACCENT = 0xFF5B8BD6;
    private static final int COL_ACCENT_DIM = 0xFF2A4466;
    private static final int COL_TEXT = 0xFFE0E0E0;
    private static final int COL_TEXT_DIM = 0xFF888888;
    private static final int COL_TEXT_BRIGHT = 0xFFFFFFFF;
    private static final int COL_HOVER = 0x30FFFFFF;
    private static final int COL_SELECT = 0xFF2E5090;
    private static final int COL_LIST_BG = 0xFC0C0C10;
    private static final int COL_SCROLLBAR = 0xFF555560;
    private static final int COL_SCROLLBAR_BG = 0xFF1A1A1E;
    private static final int COL_GREEN = 0xFF5AD67A;
    private static final int COL_RED = 0xFFD65A5A;
    private static final int COL_LEVEL_SEL = 0xFF4477CC;
    private static final int COL_LEVEL_UNSEL = 0xFF28282E;
    private static final int COL_LEVEL_HOVER = 0xFF3A3A44;
    private static final int COL_SPEED_BG = 0xFF1E1E24;
    private static final int COL_SPEED_TRACK = 0xFF333340;
    private static final int COL_SPEED_FILL = 0xFF5B8BD6;

    public EnchantmentSearchPanel(MerchantScreen screen) {
        this.screen = screen;
        this.scrollOffset = 0;
        this.selectedLevel = 1;
    }

    public void init() {
        EnchantmentList.init();
        this.allEnchantments = new ArrayList<>(EnchantmentList.getAll());
        this.filteredEnchantments = new ArrayList<>(allEnchantments);

        int guiRight = screen.width / 2 + 176;
        this.panelWidth = Math.max(MIN_PANEL_WIDTH, Math.min(MAX_PANEL_WIDTH, screen.width - guiRight - 4));
        if (panelWidth < MIN_PANEL_WIDTH) panelWidth = MIN_PANEL_WIDTH;
        this.panelX = screen.width - panelWidth - 2;
        this.panelY = Math.max(4, screen.height / 2 - 120);

        maxVisible = 12;
        listHeight = maxVisible * ENTRY_HEIGHT + 4;
        panelHeight = listHeight + 60;
        if (panelY + panelHeight > screen.height - 4) {
            panelHeight = screen.height - panelY - 4;
            maxVisible = Math.max(3, (panelHeight - 60 - 4) / ENTRY_HEIGHT);
            listHeight = maxVisible * ENTRY_HEIGHT + 4;
        }

        startButton = Button.builder(
            Component.translatable("trade-cycling-enchant.search.start"),
            button -> startCycling()
        ).bounds(panelX + PADDING + 1, panelY + 28, panelWidth / 2 - PADDING - 3, 16).build();

        stopButton = Button.builder(
            Component.translatable("trade-cycling-enchant.search.stop"),
            button -> stopCycling()
        ).bounds(panelX + panelWidth / 2 + 2, panelY + 28, panelWidth / 2 - PADDING - 3, 16).build();
        stopButton.active = false;

        this.listY = panelY + 50;
    }

    private void startCycling() {
        if (selectedEnchantment != null && !TradeCycleHandler.getInstance().isCycling()) {
            TradeCycleHandler.getInstance().setCycleDelay(speedDelay);
            TradeCycleHandler.getInstance().startCycling(selectedEnchantment.enchantment());
        }
    }

    private void stopCycling() {
        TradeCycleHandler.getInstance().stopCycling();
    }

    private void updateSliderFromMouse(double mouseX) {
        int sliderX = panelX + PADDING;
        int sliderW = panelWidth - PADDING * 2;
        float ratio = (float)(mouseX - sliderX) / sliderW;
        ratio = Math.max(0, Math.min(1, ratio));
        speedDelay = Math.round(50 + (1.0f - ratio) * 1950);
        if (speedDelay < 50) speedDelay = 50;
        if (speedDelay > 2000) speedDelay = 2000;
        TradeCycleHandler.getInstance().setCycleDelay(speedDelay);
    }

    public void render(GuiGraphicsExtractor gfx, int mouseX, int mouseY, float delta) {
        boolean cycling = TradeCycleHandler.getInstance().isCycling();
        startButton.active = !cycling && selectedEnchantment != null;
        stopButton.active = cycling;

        renderPanelBg(gfx);
        renderTitle(gfx);
        renderButtons(gfx);
        renderList(gfx, mouseX, mouseY);
        renderScrollbar(gfx);
        renderSpeedSlider(gfx, mouseX, mouseY);
        renderSelectedInfo(gfx);
        renderLevelButtons(gfx, mouseX, mouseY);
        renderCyclingStatus(gfx);
    }

    private void renderPanelBg(GuiGraphicsExtractor gfx) {
        gfx.fill(panelX - 1, panelY - 1, panelX + panelWidth + 1, panelY + panelHeight + 1, 0xF0080810);
        gfx.fill(panelX, panelY, panelX + panelWidth, panelY + panelHeight, COL_BG);
        gfx.fill(panelX + 1, panelY + 1, panelX + panelWidth - 1, panelY + 2, COL_BORDER);
    }

    private void renderTitle(GuiGraphicsExtractor gfx) {
        String title = "\u2726 " + Component.translatable("trade-cycling-enchant.search.title").getString();
        gfx.text(Minecraft.getInstance().font, title, panelX + PADDING, panelY + 8, COL_ACCENT, false);
        gfx.fill(panelX + PADDING, panelY + 20, panelX + panelWidth - PADDING, panelY + 21, COL_BORDER);
    }

    private void renderButtons(GuiGraphicsExtractor gfx) {
        renderBtn(gfx, startButton, COL_ACCENT_DIM, COL_GREEN);
        renderBtn(gfx, stopButton, 0xFF552222, COL_RED);
    }

    private void renderBtn(GuiGraphicsExtractor gfx, Button btn, int offBg, int onBg) {
        int x = btn.getX(), y = btn.getY(), w = btn.getWidth(), h = btn.getHeight();
        int bg = btn.active ? onBg : offBg;
        gfx.fill(x, y, x + w, y + h, bg);
        gfx.fill(x, y, x + w, y + 1, btn.active ? 0x40FFFFFF : COL_BORDER);
        Component label = btn.getMessage();
        int tw = Minecraft.getInstance().font.width(label);
        gfx.text(Minecraft.getInstance().font, label,
            x + (w - tw) / 2, y + (h - 8) / 2,
            btn.active ? COL_TEXT_BRIGHT : COL_TEXT_DIM, false);
    }

    private void renderList(GuiGraphicsExtractor gfx, int mouseX, int mouseY) {
        gfx.fill(panelX + PADDING, listY, panelX + panelWidth - PADDING, listY + listHeight, COL_LIST_BG);
        gfx.fill(panelX + PADDING, listY, panelX + panelWidth - PADDING, listY + 1, COL_BORDER);

        if (filteredEnchantments.isEmpty()) {
            String nr = Component.translatable("trade-cycling-enchant.search.no_results").getString();
            gfx.text(Minecraft.getInstance().font, nr,
                panelX + panelWidth / 2 - Minecraft.getInstance().font.width(nr) / 2,
                listY + listHeight / 2 - 4, COL_TEXT_DIM, false);
            return;
        }

        int maxScroll = Math.max(0, filteredEnchantments.size() - maxVisible);
        scrollOffset = Math.min(scrollOffset, maxScroll);

        for (int i = 0; i < Math.min(maxVisible, filteredEnchantments.size()); i++) {
            int index = i + scrollOffset;
            if (index >= filteredEnchantments.size()) break;

            EnchantmentList.EnchantmentEntry entry = filteredEnchantments.get(index);
            int ey = listY + 2 + (i * ENTRY_HEIGHT);
            boolean sel = selectedEnchantment != null && selectedEnchantment.equals(entry);
            boolean hov = mouseX >= panelX + PADDING && mouseX <= panelX + panelWidth - PADDING &&
                         mouseY >= ey && mouseY <= ey + ENTRY_HEIGHT - 1;

            if (sel) {
                gfx.fill(panelX + PADDING, ey, panelX + panelWidth - PADDING, ey + ENTRY_HEIGHT - 1, COL_SELECT);
                gfx.fill(panelX + PADDING, ey, panelX + PADDING + 2, ey + ENTRY_HEIGHT - 1, COL_ACCENT);
            } else if (hov) {
                gfx.fill(panelX + PADDING, ey, panelX + panelWidth - PADDING, ey + ENTRY_HEIGHT - 1, COL_HOVER);
            }

            String name = entry.name();
            int maxChars = (panelWidth - 40) / 6;
            if (name.length() > maxChars) name = name.substring(0, maxChars - 2) + "..";

            int tc = sel ? COL_TEXT_BRIGHT : (hov ? COL_TEXT : COL_TEXT_DIM);
            gfx.text(Minecraft.getInstance().font, name, panelX + PADDING + 4, ey + 3, tc, false);

            if (entry.maxLevel() > 1) {
                String lv = toRoman(entry.maxLevel());
                int lw = Minecraft.getInstance().font.width(lv);
                gfx.text(Minecraft.getInstance().font, lv,
                    panelX + panelWidth - PADDING - lw - 4, ey + 3,
                    sel ? COL_ACCENT : COL_TEXT_DIM, false);
            }
        }
    }

    private void renderScrollbar(GuiGraphicsExtractor gfx) {
        int sbx = panelX + panelWidth - PADDING - 3;
        gfx.fill(sbx, listY + 1, sbx + 2, listY + listHeight - 1, COL_SCROLLBAR_BG);
        if (filteredEnchantments != null && filteredEnchantments.size() > maxVisible) {
            int ms = filteredEnchantments.size() - maxVisible;
            int sbh = Math.max(10, (int)((float)maxVisible / filteredEnchantments.size() * (listHeight - 4)));
            int sby = listY + 2 + (int)((float)scrollOffset / ms * (listHeight - 4 - sbh));
            gfx.fill(sbx, sby, sbx + 2, sby + sbh, COL_SCROLLBAR);
        }
    }

    private void renderSpeedSlider(GuiGraphicsExtractor gfx, int mouseX, int mouseY) {
        int sy = listY + listHeight + 4;
        int sliderX = panelX + PADDING;
        int sliderW = panelWidth - PADDING * 2;
        int sliderH = 6;
        int barY = sy + 12;
        int barCenterY = barY + sliderH / 2;

        gfx.text(Minecraft.getInstance().font,
            Component.translatable("trade-cycling-enchant.search.speed"),
            sliderX, sy - 1, COL_TEXT_DIM, false);

        boolean isHover = mouseX >= sliderX && mouseX <= sliderX + sliderW &&
                         mouseY >= barY - 4 && mouseY <= barY + sliderH + 4;

        int trackBg = (isHover || draggingSlider) ? 0xFF2A2A34 : COL_SPEED_BG;
        gfx.fill(sliderX, barY, sliderX + sliderW, barY + sliderH, trackBg);
        gfx.fill(sliderX, barY, sliderX + sliderW, barY + 1, 0x18000000);

        float ratio = 1.0f - (float)(speedDelay - 50) / 1950.0f;
        int fillW = (int)(ratio * sliderW);

        int gradStart = 0xFF3A5A8A;
        int gradEnd = COL_SPEED_FILL;
        int steps = Math.max(1, fillW);
        for (int i = 0; i < steps; i++) {
            float t = (float) i / steps;
            int r = (int)( ((gradStart >> 16) & 0xFF) * (1-t) + ((gradEnd >> 16) & 0xFF) * t );
            int g = (int)( ((gradStart >> 8) & 0xFF) * (1-t) + ((gradEnd >> 8) & 0xFF) * t );
            int b = (int)( (gradStart & 0xFF) * (1-t) + (gradEnd & 0xFF) * t );
            int c = 0xFF000000 | (r << 16) | (g << 8) | b;
            gfx.fill(sliderX + i, barCenterY - 1, sliderX + i + 1, barCenterY + 1, c);
        }

        int knobX = sliderX + fillW;
        int knobR = 5;

        for (int dy = -knobR; dy <= knobR; dy++) {
            int span = (int)Math.sqrt(knobR * knobR - dy * dy);
            int kc = (isHover || draggingSlider) ? 0xFFD8D8D8 : COL_TEXT;
            gfx.fill(knobX - span, barCenterY + dy - 1, knobX + span, barCenterY + dy, kc);
        }

        gfx.fill(knobX - knobR, barCenterY - knobR - 1, knobX + knobR, barCenterY - knobR, COL_ACCENT);
        gfx.fill(knobX - 1, barCenterY - knobR - 1, knobX + 1, barCenterY - 2, 0x805B8BD6);

        if (isHover || draggingSlider) {
            for (int dy = -knobR; dy <= knobR; dy++) {
                int span = (int)Math.sqrt(knobR * knobR - dy * dy);
                gfx.fill(knobX - span, barCenterY + dy - 1, knobX + span, barCenterY + dy, 0x15FFFFFF);
            }
        }
    }

    private void renderSelectedInfo(GuiGraphicsExtractor gfx) {
        int iy = listY + listHeight + 26;
        if (selectedEnchantment != null) {
            String name = selectedEnchantment.name();
            int maxChars = (panelWidth - 16) / 6;
            if (name.length() > maxChars) name = name.substring(0, maxChars - 2) + "..";
            String display = name + (selectedEnchantment.maxLevel() > 1 ? " " + toRoman(selectedLevel) : "");
            gfx.text(Minecraft.getInstance().font, display, panelX + PADDING, iy, COL_ACCENT, false);
        }
    }

    private void renderLevelButtons(GuiGraphicsExtractor gfx, int mouseX, int mouseY) {
        if (selectedEnchantment == null || selectedEnchantment.maxLevel() <= 1) return;

        int ly = listY + listHeight + 38;
        int lc = selectedEnchantment.maxLevel();
        int tw = lc * LEVEL_BUTTON_WIDTH + (lc - 1) * 2;
        int lx = panelX + (panelWidth - tw) / 2;

        gfx.text(Minecraft.getInstance().font, "Lv.", panelX + PADDING, ly + 3, COL_TEXT_DIM, false);

        for (int l = 1; l <= lc; l++) {
            int bx = lx + (l - 1) * (LEVEL_BUTTON_WIDTH + 2);
            boolean isSel = (selectedLevel == l);
            boolean isHov = mouseX >= bx && mouseX <= bx + LEVEL_BUTTON_WIDTH &&
                           mouseY >= ly && mouseY <= ly + LEVEL_BUTTON_HEIGHT;

            int bg = isSel ? COL_LEVEL_SEL : (isHov ? COL_LEVEL_HOVER : COL_LEVEL_UNSEL);
            int bd = isSel ? COL_ACCENT : COL_BORDER;
            int tc = isSel ? COL_TEXT_BRIGHT : (isHov ? COL_TEXT : COL_TEXT_DIM);

            gfx.fill(bx, ly, bx + LEVEL_BUTTON_WIDTH, ly + LEVEL_BUTTON_HEIGHT, bg);
            gfx.fill(bx, ly, bx + LEVEL_BUTTON_WIDTH, ly + 1, bd);

            String rm = toRoman(l);
            int rw = Minecraft.getInstance().font.width(rm);
            gfx.text(Minecraft.getInstance().font, rm,
                bx + (LEVEL_BUTTON_WIDTH - rw) / 2, ly + 3, tc, false);
        }
    }

    private void renderCyclingStatus(GuiGraphicsExtractor gfx) {
        if (!TradeCycleHandler.getInstance().isCycling()) return;

        int stY = panelY + panelHeight - 14;
        int count = TradeCycleHandler.getInstance().getCycleCount();
        String st = "\u25cf " + count;

        gfx.fill(panelX + PADDING, stY - 2, panelX + panelWidth - PADDING, stY + 10, 0x305AD67A);
        gfx.text(Minecraft.getInstance().font, st, panelX + PADDING, stY, COL_GREEN, false);
    }

    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x();
        double my = event.y();

        if (startButton != null && startButton.mouseClicked(event, doubleClick)) return true;
        if (stopButton != null && stopButton.mouseClicked(event, doubleClick)) return true;

        if (mx >= panelX + PADDING && mx <= panelX + panelWidth - PADDING &&
            my >= listY && my <= listY + listHeight) {
            int index = (int) ((my - listY - 2) / ENTRY_HEIGHT) + scrollOffset;
            if (index >= 0 && index < filteredEnchantments.size()) {
                EnchantmentList.EnchantmentEntry entry = filteredEnchantments.get(index);
                if (selectedEnchantment != null && selectedEnchantment.equals(entry)) {
                    selectedEnchantment = null;
                    selectedLevel = 1;
                } else {
                    selectedEnchantment = entry;
                    selectedLevel = 1;
                }
                return true;
            }
        }

        int sy = listY + listHeight + 4;
        int sliderX = panelX + PADDING;
        int sliderW = panelWidth - PADDING * 2;
        int sliderH = 6;
        int barCenterY = sy + 12 + sliderH / 2;
        if (mx >= sliderX && mx <= sliderX + sliderW && my >= barCenterY - 8 && my <= barCenterY + 8) {
            draggingSlider = true;
            updateSliderFromMouse(mx);
            return true;
        }

        if (selectedEnchantment != null && selectedEnchantment.maxLevel() > 1) {
            int ly = listY + listHeight + 38;
            int lc = selectedEnchantment.maxLevel();
            int tw = lc * LEVEL_BUTTON_WIDTH + (lc - 1) * 2;
            int lx = panelX + (panelWidth - tw) / 2;
            for (int l = 1; l <= lc; l++) {
                int bx = lx + (l - 1) * (LEVEL_BUTTON_WIDTH + 2);
                if (mx >= bx && mx <= bx + LEVEL_BUTTON_WIDTH &&
                    my >= ly && my <= ly + LEVEL_BUTTON_HEIGHT) {
                    selectedLevel = l;
                    return true;
                }
            }
        }

        return false;
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (mouseX >= panelX + PADDING && mouseX <= panelX + panelWidth - PADDING &&
            mouseY >= listY && mouseY <= listY + listHeight) {
            scrollOffset -= (int) verticalAmount;
            scrollOffset = Math.max(0, Math.min(scrollOffset,
                Math.max(0, filteredEnchantments.size() - maxVisible)));
            return true;
        }
        return false;
    }

    public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY) {
        if (draggingSlider) {
            updateSliderFromMouse(event.x());
            return true;
        }
        return false;
    }

    public boolean mouseReleased(MouseButtonEvent event) {
        if (draggingSlider) {
            draggingSlider = false;
            return true;
        }
        return false;
    }

    private String toRoman(int num) {
        return switch (num) {
            case 1 -> "I";
            case 2 -> "II";
            case 3 -> "III";
            case 4 -> "IV";
            case 5 -> "V";
            case 6 -> "VI";
            case 7 -> "VII";
            case 8 -> "VIII";
            case 9 -> "IX";
            case 10 -> "X";
            default -> String.valueOf(num);
        };
    }

    public interface Provider {
        EnchantmentSearchPanel getSearchPanel();
    }
}
