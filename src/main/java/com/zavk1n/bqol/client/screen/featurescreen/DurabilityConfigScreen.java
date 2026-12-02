package com.zavk1n.bqol.client.screen.featurescreen;

import com.zavk1n.bqol.client.screen.MainConfigScreen;
import com.zavk1n.bqol.features.BetterDurability;
import com.zavk1n.bqol.utils.liteapi.LiteApiManager;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class DurabilityConfigScreen extends MainConfigScreen{
    private ButtonWidget armorBtn, toolBtn;

    private static final int BUTTON_WIDTH = 80, BUTTON_HEIGHT = 25, SPACING = 45;
    private boolean changed = false;

    public DurabilityConfigScreen(Screen parent) {
        super(Text.literal("Better Durability Settings"), parent);
    }

    @Override
    protected void init() {
        if (LiteApiManager.isFeatureBlocked("better_durability")) {
            close();
            return;
        }

        super.init();
        rebuildUI();
    }

    private void rebuildUI() {
        clearChildren();

        armorBtn = null;
        toolBtn = null;

        int rightX = width / 2 + 50;
        int y = 60;

        if (!LiteApiManager.isFeatureBlocked("better_durability_armor")) {
            armorBtn = ButtonWidget.builder(
                    Text.literal(config.isBetterDurabilityArmor() ? "Enabled" : "Disabled"),
                    button -> {
                        boolean state = !config.isBetterDurabilityArmor();
                        config.setBetterDurabilityArmor(state);
                        changed = true;
                        updateButton(armorBtn, state);
                        save();
                    })
                .dimensions(rightX, y - 3, BUTTON_WIDTH, BUTTON_HEIGHT)
                .build();

            addDrawableChild(armorBtn);
            y += SPACING;
        }

        if (!LiteApiManager.isFeatureBlocked("better_durability_tool")) {
            toolBtn = ButtonWidget.builder(
                    Text.literal(config.isBetterDurabilityTool() ? "Enabled" : "Disabled"),
                    button -> {
                        boolean state = !config.isBetterDurabilityTool();
                        config.setBetterDurabilityTool(state);
                        changed = true;
                        updateButton(toolBtn, state);
                        save();
                    })
                .dimensions(rightX, y - 3, BUTTON_WIDTH, BUTTON_HEIGHT)
                .build();

            addDrawableChild(toolBtn);
        }

        addDrawableChild(ButtonWidget.builder(Text.literal("Save & Back"), button -> close())
            .dimensions(width / 2 - 50, height - 40, 100, 25)
            .build()
        );

        updateAllButtons();
    }

    private void updateAllButtons() {
        if (armorBtn != null) {
            updateButton(armorBtn, config.isBetterDurabilityArmor());
        }

        if (toolBtn != null) {
            updateButton(toolBtn, config.isBetterDurabilityTool());
        }
    }

    private void updateButton(ButtonWidget btn, boolean enabled) {
        btn.setMessage(Text.literal(enabled ? "Enabled" : "Disabled")
            .styled(s -> s.withColor(enabled ? ACCENT_COLOR : 0xFFFFFF)));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);

        int leftX = width / 4;
        int y = 60;

        if (!LiteApiManager.isFeatureBlocked("better_durability_armor")) {
            renderLabel(context, leftX, y, mouseX, mouseY,
                "Armor",
                "Custom armor coloring depend durability."
            );
            y += SPACING;
        }

        if (!LiteApiManager.isFeatureBlocked("better_durability_tool")) {
            renderLabel(context, leftX, y, mouseX, mouseY,
                "Tool",
                "Custom tool coloring depend durability."
            );
        }
    }

    private void renderLabel(DrawContext context, int x, int y, int mouseX, int mouseY, String title, String desc) {
        int titleWidth = textRenderer.getWidth(title);

        boolean hovered = mouseX >= x &&
            mouseX <= x + titleWidth &&
            mouseY >= y &&
            mouseY <= y + textRenderer.fontHeight;

        int color = hovered ? ACCENT_COLOR : 0xFFFFFFFF;

        context.drawText(textRenderer, Text.literal(title), x, y, color, false);
        context.drawText(textRenderer, Text.literal(desc), x, y + 12, 0xFF888888, false);
    }

    private void save() {
        config.save();
        BetterDurability.refreshBlockedStatus();

        changed = false;
    }

    @Override
    public void close() {
        if (changed) {
            save();
        }

        if (client != null) {
            client.setScreen(parent);
        }
    }
}