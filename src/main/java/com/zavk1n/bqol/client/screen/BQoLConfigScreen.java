package com.zavk1n.bqol.client.screen;

import com.zavk1n.bqol.config.MainConfig;
import com.zavk1n.bqol.features.BetterAntiInvisible;
import com.zavk1n.bqol.features.chat.BetterChat;
import com.zavk1n.bqol.features.clicker.BetterClicker;
import com.zavk1n.bqol.features.rct.BetterRCT;
import com.zavk1n.bqol.utils.binds.FeatureKeybindManager;
import com.zavk1n.bqol.client.screen.featurescreen.*;
import com.zavk1n.bqol.client.screen.featurescreen.mine.MineConfigScreen;
import com.zavk1n.bqol.client.screen.featurescreen.particles.ParticlesConfigScreen;
import com.zavk1n.bqol.client.screen.featurescreen.sounds.SoundsConfigScreen;
import com.zavk1n.bqol.client.screen.featurescreen.speheres.SpheresConfigScreen;
import com.zavk1n.bqol.client.screen.featurescreen.totems.TotemsConfigScreen;
import com.zavk1n.bqol.features.*;
import com.zavk1n.bqol.features.mine.BetterMine;
import com.zavk1n.bqol.features.spheres.BetterSpheres;
import com.zavk1n.bqol.features.totems.BetterTotems;
import com.zavk1n.bqol.utils.liteapi.LiteApiManager;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

class FeaturePanel {

    String title;
    String description;
    String configKey;

    Text titleText;
    Text descriptionText;

    int titleWidth;

    boolean enabled;
    boolean hasConfig;

    int x;
    int y;
    int originalY;

    ButtonWidget toggleButton;
    ButtonWidget configButton;
    ButtonWidget keybindButton;

    KeyBinding keyBinding;

    Text lastKeybindText;
    int lastKeybindWidth = -1;

    FeaturePanel(
        String title,
        String description,
        String configKey,
        boolean enabled,
        int x,
        int y,
        boolean hasConfig
    ) {
        this.title = title;
        this.description = description;
        this.configKey = configKey;

        this.enabled = enabled;

        this.x = x;
        this.y = y;
        this.originalY = y;

        this.hasConfig = hasConfig;

        this.titleText = Text.literal(title);
        this.descriptionText = Text.literal(description);
    }
}

public class BQoLConfigScreen extends MainConfigScreen {

    private final Screen parent;
    private final MainConfig config = MainConfig.getInstance();

    private final List<FeaturePanel> featurePanels = new ArrayList<>();
    private final List<FeaturePanel> filteredPanels = new ArrayList<>();

    private TextFieldWidget searchField;

    private float lastAppliedScrollOffset = Float.NaN;

    private static final int PANEL_START_Y = 55;
    private static final int PANEL_SPACING = 45;

    private static final int TEXT_COLUMN_WIDTH = 260;

    private static final int TOGGLE_WIDTH = 80;
    private static final int CONFIG_WIDTH = 80;
    private static final int KEYBIND_WIDTH = 100;

    private static final int COLUMN_GAP = 12;
    private static final int BUTTON_GAP = 8;

    private static final int SEARCH_WIDTH = 150;
    private static final int SEARCH_HEIGHT = 20;

    private static final int GRID_OFFSET_X = -70;
    private static final int SCROLLBAR_WIDTH = 6;
    private static final int SEARCH_GAP_FROM_SCROLLBAR = 40;

    public BQoLConfigScreen(Screen parent) {
        super(Text.literal("BQoL Configuration"), parent);

        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();

        clearChildren();

        featurePanels.clear();
        filteredPanels.clear();

        resetScroll();

        boolean isConnected = client != null
            && client.world != null
            && client.player != null;

        if (!isConnected) {
            addDrawableChild(ButtonWidget.builder(Text.literal("Not connected to server"), button -> {})
                .dimensions(width / 2 - 100, height / 2 - 10, 200, 20)
                .build()
            );

            return;
        }

        createFeaturePanels();
        createFeatureButtons();
        createSearchField();

        applySearchFilter();

        rebuildUI();

        addDrawableChild(ButtonWidget.builder(Text.literal("Save & Back"),
                button -> {
                config.save();

                if (client != null) {
                    client.setScreen(parent);
                }
                })
                .dimensions(width / 2 - 50, height - 40, 100, 25)
                .build());

    }

    private void createSearchField() {
        int scrollbarX = getScrollbarX();

        int searchX = scrollbarX + SCROLLBAR_WIDTH + SEARCH_GAP_FROM_SCROLLBAR;
        int searchY = getContentTop();

        searchField = new TextFieldWidget(textRenderer, searchX, searchY, SEARCH_WIDTH, SEARCH_HEIGHT, Text.literal("Search"));
        searchField.setMaxLength(100);

        searchField.setPlaceholder(Text.literal("Search...")
            .styled(style -> style.withColor(0xFF888888))
        );
        searchField.setChangedListener(query -> {
            applySearchFilter();
        });

        addDrawableChild(searchField);
    }

    private void createFeaturePanels() {
        featurePanels.add(new FeaturePanel(
                "Better Movement",
                "Advanced Movement modes.",
                "better_movement",
                config.isBetterMovementEnabled(),
                getTextColumnX(),
                PANEL_START_Y,
                true
            )
        );

        featurePanels.add(new FeaturePanel(
                "Better Interact",
                "Various interaction improvements.",
                "better_interact",
                config.isBetterInteractEnabled(),
                getTextColumnX(),
                PANEL_START_Y,
                true
            )
        );

        featurePanels.add(new FeaturePanel(
                "Better Clicker",
                "Improvements to action macros.",
                "better_clicker",
                config.isBetterClickerEnabled(),
                getTextColumnX(),
                PANEL_START_Y,
                false
            )
        );

        featurePanels.add(new FeaturePanel(
                "Better Gamma",
                "Improved ambient brightness.",
                "better_gamma",
                config.isBetterGammaEnabled(),
                getTextColumnX(),
                PANEL_START_Y,
                false
            )
        );

        featurePanels.add(new FeaturePanel(
                "Better Hurt Cam",
                "Disables camera shakng.",
                "better_hurt_cam",
                config.isBetterHurtCamEnabled(),
                getTextColumnX(),
                PANEL_START_Y,
                false
            )
        );

        featurePanels.add(new FeaturePanel(
                "Better Third Person",
                "Improved third-person camera.",
                "better_third_person",
                config.isBetterThirdPersonEnabled(),
                getTextColumnX(),
                PANEL_START_Y,
                false
            )
        );

        featurePanels.add(new FeaturePanel(
                "Better RRLS",
                "Remove Reloading Screen.",
                "better_rrls",
                config.isBetterRRLSEnabled(),
                getTextColumnX(),
                PANEL_START_Y,
                false
            )
        );

        featurePanels.add(new FeaturePanel(
                "Better Holograms",
                "Tweaks for holograms.",
                "better_holograms",
                config.isBetterHologramsEnabled(),
                getTextColumnX(),
                PANEL_START_Y,
                true
            )
        );

        featurePanels.add(new FeaturePanel(
                "Better Sounds",
                "Sounds management.",
                "better_sounds",
                config.isBetterSoundsEnabled(),
                getTextColumnX(),
                PANEL_START_Y,
                true
            )
        );

        featurePanels.add(new FeaturePanel(
                "Better Tnt",
                "Smart addons for TNT.",
                "better_tnt",
                config.isBetterTntEnabled(),
                getTextColumnX(),
                PANEL_START_Y,
                true
            )
        );

        featurePanels.add(new FeaturePanel(
                "Better Chat",
                "Chat improvements.",
                "better_chat",
                config.isBetterChatEnabled(),
                getTextColumnX(),
                PANEL_START_Y,
                true
            )
        );

        featurePanels.add(new FeaturePanel(
                "Better Zoom",
                "Default zoom like in shooters.",
                "better_zoom",
                config.isBetterZoomEnabled(),
                getTextColumnX(),
                PANEL_START_Y,
                false
            )
        );

        featurePanels.add(new FeaturePanel(
                "Better Prefixes",
                "Customize your nickname.",
                "better_prefixes",
                config.isBetterPrefixesEnabled(),
                getTextColumnX(),
                PANEL_START_Y,
                true
            )
        );

        featurePanels.add(new FeaturePanel(
                "Better Durability",
                "Now you can track enemy armor.",
                "better_durability",
                config.isBetterDurabilityEnabled(),
                getTextColumnX(),
                PANEL_START_Y,
                true
            )
        );

        featurePanels.add(new FeaturePanel(
                "Better Hit Color",
                "Customize your color while hit.",
                "better_hit_color",
                config.isBetterHitColorEnabled(),
                getTextColumnX(),
                PANEL_START_Y,
                true
            )
        );

        featurePanels.add(new FeaturePanel(
                "Better Hitbloxes",
                "Customize your hitboxes.",
                "better_hitboxes",
                config.isBetterHitboxesEnabled(),
                getTextColumnX(),
                PANEL_START_Y,
                true
            )
        );

        featurePanels.add(new FeaturePanel(
                "Better Sky",
                "Customization for sky.",
                "better_sky",
                config.isBetterSkyEnabled(),
                getTextColumnX(),
                PANEL_START_Y,
                true
            )
        );

        featurePanels.add(new FeaturePanel(
                "Better Particles",
                "Custom particles for items.",
                "better_particles",
                config.isBetterParticlesEnabled(),
                getTextColumnX(),
                PANEL_START_Y,
                true
            )
        );

        featurePanels.add(new FeaturePanel(
                "Better Liquid",
                "Settings for different types of liquids.",
                "better_liquid",
                config.isBetterLiquidEnabled(),
                getTextColumnX(),
                PANEL_START_Y,
                true
            )
        );

        featurePanels.add(new FeaturePanel(
                "Better Fog",
                "Variably customizable fog.",
                "better_fog",
                config.isBetterFogEnabled(),
                getTextColumnX(),
                PANEL_START_Y,
                true
            )
        );

        featurePanels.add(new FeaturePanel(
                "Better Health",
                "Custom indicator displaying players health.",
                "better_health",
                config.isBetterHealthEnabled(),
                getTextColumnX(),
                PANEL_START_Y,
                true
            )
        );

        featurePanels.add(new FeaturePanel(
                "No Render",
                "Disables the rendering of various things.",
                "no_render",
                config.isNoRenderEnabled(),
                getTextColumnX(),
                PANEL_START_Y,
                true
            )
        );

        featurePanels.add(new FeaturePanel(
                "Better TP",
                "Automatic scripts for /tp.",
                "better_tp",
                config.isBetterTPEnabled(),
                getTextColumnX(),
                PANEL_START_Y,
                true
            )
        );

        featurePanels.add(new FeaturePanel(
                "Better Totems",
                "Addons for totems.",
                "better_totems",
                config.isBetterTotemsEnabled(),
                getTextColumnX(),
                PANEL_START_Y,
                true
            )
        );

        featurePanels.add(new FeaturePanel(
                "Better Spheres",
                "Customization for server spheres.",
                "better_spheres",
                config.isBetterSpheresEnabled(),
                getTextColumnX(),
                PANEL_START_Y,
                true
            )
        );

        featurePanels.add(new FeaturePanel(
                "Better RCT",
                "Auto Reconnect utility.",
                "better_rct",
                config.isBetterRCTEnabled(),
                getTextColumnX(),
                PANEL_START_Y,
                true
            )
        );

        featurePanels.add(new FeaturePanel(
                "Better Mine",
                "Smart assistant for auto-mines on servers.",
                "better_mine",
                config.isBetterMineEnabled(),
                getTextColumnX(),
                PANEL_START_Y,
                true
            )
        );

        featurePanels.add(new FeaturePanel(
                "Better Anti Invisible",
                "INDIRECTLY reveals the player's invisibility.",
                "better_anti_invisible",
                config.isBetterAntiInvisibleEnabled(),
                getTextColumnX(),
                PANEL_START_Y,
                false
            )
        );

        featurePanels.add(new FeaturePanel(
                "Better Hit Counter",
                "Your personal combo hit counter.",
                "better_hit_counter",
                config.isBetterHitCounterEnabled(),
                getTextColumnX(),
                PANEL_START_Y,
                false
            )
        );

        featurePanels.removeIf(panel -> isModuleBlocked(panel.configKey));

        for (FeaturePanel panel : featurePanels) {
            panel.keyBinding = FeatureKeybindManager.getFeatureKeyBinding(panel.configKey);
        }
    }

    private void applySearchFilter() {
        if (searchField == null) {
            return;
        }

        String query = searchField.getText()
            .trim()
            .toLowerCase(Locale.ROOT);

        filteredPanels.clear();

        if (query.isEmpty()) {
            filteredPanels.addAll(featurePanels);
        } else {
            for (FeaturePanel panel : featurePanels) {
                String title = panel.title.toLowerCase(Locale.ROOT);

                if (title.contains(query)) {
                    filteredPanels.add(panel);
                }
            }

            filteredPanels.sort(Comparator.comparingInt(panel -> getSearchPriority(panel, query)));
        }

        resetScroll();

        rebuildFilteredButtons();

        updateMaxScrollForFilteredPanels();

        rebuildUI();
    }

    private int getSearchPriority(FeaturePanel panel, String query) {
        String title = panel.title.toLowerCase(Locale.ROOT);

        if (title.equals(query)) {
            return 0;
        }

        if (title.startsWith(query)) {
            return 1;
        }

        for (String word : title.split("\\s+")) {
            if (word.startsWith(query)) {
                return 2;
            }
        }

        if (title.contains(query)) {
            return 3;
        }

        return 4;
    }

    private void createFeatureButtons() {
        for (FeaturePanel panel : featurePanels) {
            panel.x = getTextColumnX();

            panel.titleWidth = textRenderer.getWidth(panel.titleText);

            createButtons(panel);
        }
    }

    private void rebuildFilteredButtons() {
        for (FeaturePanel panel : featurePanels) {
            boolean visible = filteredPanels.contains(panel);

            if (panel.toggleButton != null) {
                panel.toggleButton.visible = visible;
            }

            if (panel.configButton != null) {
                panel.configButton.visible = visible;
            }

            if (panel.keybindButton != null) {
                panel.keybindButton.visible = visible;
            }
        }
    }

    private int getGridWidth() {
        return TEXT_COLUMN_WIDTH
            + COLUMN_GAP
            + TOGGLE_WIDTH
            + BUTTON_GAP
            + CONFIG_WIDTH
            + BUTTON_GAP
            + KEYBIND_WIDTH;
    }

    private int getGridStartX() {
        return (width - getGridWidth()) / 2 + GRID_OFFSET_X;
    }

    private int getTextColumnX() {
        return getGridStartX();
    }

    private int getButtonsStartX() {
        return getTextColumnX() + TEXT_COLUMN_WIDTH + COLUMN_GAP;
    }

    public int getScrollbarX() {
        return getGridStartX() + getGridWidth() + 15;
    }

    private void openConfigScreen(FeaturePanel panel) {
        if (client == null) {
            return;
        }

        switch (panel.configKey) {
            case "better_movement" -> client.setScreen(new MovementConfigScreen(this));
            case "better_interact" -> client.setScreen(new InteractConfigScreen(this));
            case "better_holograms" -> client.setScreen(new HologramsConfigScreen(this));
            case "better_sounds" -> client.setScreen(new SoundsConfigScreen(this));
            case "better_tnt" -> client.setScreen(new TNTConfigScreen(this));
            case "better_chat" -> client.setScreen(new ChatConfigScreen(this));
            case "better_prefixes" -> client.setScreen(new PrefixesConfigScreen(this));
            case "better_durability" -> client.setScreen(new DurabilityConfigScreen(this));
            case "better_hit_color" -> client.setScreen(new HitColorConfigScreen(this));
            case "better_hitboxes" -> client.setScreen(new HitboxesConfigScreen(this));
            case "better_sky" -> client.setScreen(new SkyConfigScreen(this));
            case "better_particles" -> client.setScreen(new ParticlesConfigScreen(this));
            case "better_liquid" -> client.setScreen(new LiquidConfigScreen(this));
            case "better_fog" -> client.setScreen(new FogConfigScreen(this));
            case "better_health" -> client.setScreen(new HealthConfigScreen(this));
            case "no_render" -> client.setScreen(new NoRenderConfigScreen(this));
            case "better_tp" -> client.setScreen(new TPConfigScreen(this));
            case "better_totems" -> client.setScreen(new TotemsConfigScreen(this));
            case "better_spheres" -> client.setScreen(new SpheresConfigScreen(this));
            case "better_rct" -> client.setScreen(new RCTConfigScreen(this));
            case "better_mine" -> client.setScreen(new MineConfigScreen(this));
        }
    }

    private boolean isModuleBlocked(String configKey) {
        String liteId = switch (configKey) {

            case "better_movement" -> "better_movement";
            case "better_interact" -> "better_interact";
            case "better_clicker" -> "better_clicker";
            case "better_gamma" -> "better_gamma";
            case "better_hurt_cam" -> "better_hurt_cam";
            case "better_third_person" -> "better_third_person";
            case "better_rrls" -> "better_rrls";
            case "better_holograms" -> "better_holograms";
            case "better_sounds" -> "better_sounds";
            case "better_tnt" -> "better_tnt";
            case "better_chat" -> "better_chat";
            case "better_zoom" -> "better_zoom";
            case "better_prefixes" -> "better_prefixes";
            case "better_durability" -> "better_durability";
            case "better_hit_color" -> "better_hit_color";
            case "better_hitboxes" -> "better_hitboxes";
            case "better_sky" -> "better_sky";
            case "better_particles" -> "better_particles";
            case "better_fog" -> "better_fog";
            case "better_liquid" -> "better_liquid";
            case "better_health" -> "better_health";
            case "no_render" -> "no_render";
            case "better_tp" -> "better_tp";
            case "better_totems" -> "better_totems";
            case "better_spheres" -> "better_spheres";
            case "better_rct" -> "better_rct";
            case "better_mine" -> "better_mine";
            case "better_anti_invisible" -> "better_anti_invisible";
            case "better_hit_counter" -> "better_hit_counter";

            default -> null;
        };

        return liteId != null && LiteApiManager.isFeatureBlocked(liteId);
    }

    private void rebuildUI() {
        int y = PANEL_START_Y - (int) scrollOffset;

        for (FeaturePanel panel : filteredPanels) {
            panel.x = getTextColumnX();
            panel.y = y;

            if (panel.toggleButton != null) {
                panel.toggleButton.setY(y - 3);
            }

            if (panel.configButton != null) {
                panel.configButton.setY(y - 3);
            }

            if (panel.keybindButton != null) {
                panel.keybindButton.setY(y - 3);
            }

            y += PANEL_SPACING;
        }

        updateMaxScrollForFilteredPanels();
        lastAppliedScrollOffset = scrollOffset;
    }

    private void updateMaxScrollForFilteredPanels() {
        int contentBottomY = PANEL_START_Y;

        if (!filteredPanels.isEmpty()) {
            contentBottomY = PANEL_START_Y + (filteredPanels.size() - 1) * PANEL_SPACING + 30;
        }

        setMaxScroll(Math.max(0F, contentBottomY - getContentBottom()));
    }

    private void toggleFeature(FeaturePanel panel) {
        switch (panel.configKey) {

            case "better_movement" -> {
                panel.enabled = !panel.enabled;
                config.setBetterMovementEnabled(panel.enabled);
                BetterMovement.setEnabled(panel.enabled);
            }

            case "better_interact" -> {
                panel.enabled = !panel.enabled;
                config.setBetterInteractEnabled(panel.enabled);
                BetterInteract.setEnabled(panel.enabled);
            }

            case "better_clicker" -> {
                panel.enabled = !panel.enabled;
                config.setBetterClickerEnabled(panel.enabled);
                BetterClicker.setEnabled(panel.enabled);
            }

            case "better_gamma" -> {
                panel.enabled = !panel.enabled;
                config.setBetterGammaEnabled(panel.enabled);
                BetterGamma.setEnabled(panel.enabled);
            }

            case "better_hurt_cam" -> {
                panel.enabled = !panel.enabled;
                config.setBetterHurtCamEnabled(panel.enabled);
                BetterHurtCam.setEnabled(panel.enabled);
            }

            case "better_third_person" -> {
                panel.enabled = !panel.enabled;
                config.setBetterThirdPersonEnabled(panel.enabled);
                BetterThirdPerson.setEnabled(panel.enabled);
            }

            case "better_rrls" -> {
                panel.enabled = !panel.enabled;
                config.setBetterRRLSEnabled(panel.enabled);
                BetterRRLS.setEnabled(panel.enabled);
            }

            case "better_holograms" -> {
                panel.enabled = !panel.enabled;
                config.setBetterHologramsEnabled(panel.enabled);
                BetterHolograms.setEnabled(panel.enabled);
            }

            case "better_sounds" -> {
                panel.enabled = !panel.enabled;
                config.setBetterSoundsEnabled(panel.enabled);
                BetterSounds.setEnabled(panel.enabled);
            }

            case "better_tnt" -> {
                panel.enabled = !panel.enabled;
                config.setBetterTntEnabled(panel.enabled);
                BetterTnt.setEnabled(panel.enabled);
            }

            case "better_chat" -> {
                panel.enabled = !panel.enabled;
                config.setBetterChatEnabled(panel.enabled);
                BetterChat.setEnabled(panel.enabled);
            }

            case "better_zoom" -> {
                panel.enabled = !panel.enabled;
                config.setBetterZoomEnabled(panel.enabled);
                BetterZoom.setEnabled(panel.enabled);
            }

            case "better_prefixes" -> {
                panel.enabled = !panel.enabled;
                config.setBetterPrefixesEnabled(panel.enabled);
                BetterPrefixes.setEnabled(panel.enabled);
            }

            case "better_durability" -> {
                panel.enabled = !panel.enabled;
                config.setBetterDurabilityEnabled(panel.enabled);
                BetterDurability.setEnabled(panel.enabled);
            }

            case "better_hit_color" -> {
                panel.enabled = !panel.enabled;
                config.setBetterHitColorEnabled(panel.enabled);
                BetterHitColor.setEnabled(panel.enabled);
            }

            case "better_hitboxes" -> {
                panel.enabled = !panel.enabled;
                config.setBetterHitboxesEnabled(panel.enabled);
                BetterHitboxes.setEnabled(panel.enabled);
            }

            case "better_sky" -> {
                panel.enabled = !panel.enabled;
                config.setBetterSkyEnabled(panel.enabled);
                BetterSky.setEnabled(panel.enabled);
            }

            case "better_particles" -> {
                panel.enabled = !panel.enabled;
                config.setBetterParticlesEnabled(panel.enabled);
                BetterParticles.setEnabled(panel.enabled);
            }

            case "better_liquid" -> {
                panel.enabled = !panel.enabled;
                config.setBetterLiquidEnabled(panel.enabled);
                BetterLiquid.setEnabled(panel.enabled);
            }

            case "better_fog" -> {
                panel.enabled = !panel.enabled;
                config.setBetterFogEnabled(panel.enabled);
                BetterFog.setEnabled(panel.enabled);
            }

            case "better_health" -> {
                panel.enabled = !panel.enabled;
                config.setBetterHealthEnabled(panel.enabled);
                BetterHealth.setEnabled(panel.enabled);

                if (!panel.enabled) {
                    BetterHealth.resetDisplay();
                }
            }

            case "no_render" -> {
                panel.enabled = !panel.enabled;
                config.setNoRenderEnabled(panel.enabled);
                NoRender.setEnabled(panel.enabled);
            }

            case "better_tp" -> {
                panel.enabled = !panel.enabled;
                config.setBetterTPEnabled(panel.enabled);
                BetterTP.setEnabled(panel.enabled);
            }

            case "better_totems" -> {
                panel.enabled = !panel.enabled;
                config.setBetterTotemsEnabled(panel.enabled);
                BetterTotems.setEnabled(panel.enabled);
            }

            case "better_spheres" -> {
                panel.enabled = !panel.enabled;
                config.setBetterSpheresEnabled(panel.enabled);
                BetterSpheres.setEnabled(panel.enabled);
            }

            case "better_rct" -> {
                panel.enabled = !panel.enabled;
                config.setBetterRCTEnabled(panel.enabled);
                BetterRCT.setEnabled(panel.enabled);
            }

            case "better_mine" -> {
                panel.enabled = !panel.enabled;
                config.setBetterMineEnabled(panel.enabled);
                BetterMine.setEnabled(panel.enabled);
            }

            case "better_anti_invisible" -> {
                panel.enabled = !panel.enabled;
                config.setBetterAntiInvisibleEnabled(panel.enabled);
                BetterAntiInvisible.setEnabled(panel.enabled);
            }

            case "better_hit_counter" -> {
                panel.enabled = !panel.enabled;
                config.setBetterHitCounterEnabled(panel.enabled);
                BetterHitCounter.setEnabled(panel.enabled);
            }
        }

        config.save();

        updateButtonsText(panel);
    }

    private void createButtons(FeaturePanel panel) {
        int buttonHeight = 25;

        int buttonsStartX = getButtonsStartX();

        panel.toggleButton = ButtonWidget.builder(panel.enabled ? Text.literal("Enabled")
                    .styled(style -> style.withColor(ACCENT_COLOR)) : Text.literal("Disabled"),
                button -> toggleFeature(panel))
            .dimensions(buttonsStartX, panel.y - 3, TOGGLE_WIDTH, buttonHeight)
            .build();

        addDrawableChild(panel.toggleButton);

        int nextX = buttonsStartX + TOGGLE_WIDTH + BUTTON_GAP;

        if (panel.hasConfig && !isModuleBlocked(panel.configKey)) {
            panel.configButton = ButtonWidget.builder(Text.literal("Config"),
                    button -> openConfigScreen(panel))
                .dimensions(nextX, panel.y - 3, CONFIG_WIDTH, buttonHeight)
                .build();

            addDrawableChild(panel.configButton);

            nextX += CONFIG_WIDTH + BUTTON_GAP;
        }

        if (panel.keyBinding != null) {
            int keybindWidth = getKeybindButtonWidth(panel);

            panel.keybindButton = ButtonWidget.builder(getKeybindButtonText(panel),
                    button -> {
                        FeatureKeybindManager.startKeybindListening(panel.configKey);
                        refreshKeybindButtons();
                    })
                .dimensions(nextX, panel.y - 3, keybindWidth, buttonHeight)
                .build();

            panel.lastKeybindText = getKeybindButtonText(panel);
            panel.lastKeybindWidth = keybindWidth;
            addDrawableChild(panel.keybindButton);
        }
    }

    private int getKeybindButtonWidth(FeaturePanel panel) {
        Text text = getKeybindButtonText(panel);

        int textWidth = textRenderer.getWidth(text);

        return MathHelper.clamp(textWidth + 20, 55, 130);
    }

    private Text getKeybindButtonText(FeaturePanel panel) {
        if (FeatureKeybindManager.isKeybindListening(panel.configKey)) {
            return Text.literal("Press key...")
                .styled(style -> style.withColor(ACCENT_COLOR));
        }

        if (panel.keyBinding == null) {
            return Text.literal("Key Unbound");
        }

        return Text.literal("Bind: " + getEnglishKeyName(panel.keyBinding));
    }

    private String getEnglishKeyName(KeyBinding keyBinding) {
        String translationKey = keyBinding.getBoundKeyTranslationKey();

        if (translationKey.startsWith("key.keyboard.")) {
            String key = translationKey.substring("key.keyboard.".length());

            return key.toUpperCase(Locale.ROOT);
        }

        if (translationKey.startsWith("key.mouse.")) {
            String mouseKey = translationKey.substring("key.mouse.".length());

            return switch (mouseKey) {
                case "left" -> "Mouse 1";
                case "right" -> "Mouse 2";
                case "middle" -> "Mouse 3";
                case "4" -> "Mouse 4";
                case "5" -> "Mouse 5";
                case "6" -> "Mouse 6";
                case "7" -> "Mouse 7";
                case "8" -> "Mouse 8";
                default -> "Mouse";
            };
        }

        return translationKey
            .replace("key.", "")
            .toUpperCase(Locale.ROOT);
    }

    private void updateButtonsText(FeaturePanel panel) {
        if (panel.toggleButton == null) {
            return;
        }

        if (panel.enabled) {
            panel.toggleButton.setMessage(Text.literal("Enabled").styled(style -> style.withColor(ACCENT_COLOR)));
        } else {
            panel.toggleButton.setMessage(Text.literal("Disabled"));
        }
    }

    private void refreshKeybindButtons() {
        for (FeaturePanel panel : featurePanels) {
            ButtonWidget button = panel.keybindButton;

            if (button == null) {
                continue;
            }

            Text message = getKeybindButtonText(panel);

            if (!message.equals(panel.lastKeybindText)) {
                panel.lastKeybindText = message;

                button.setMessage(message);

                int newWidth = MathHelper.clamp(textRenderer.getWidth(message) + 20, 55, 130);

                if (newWidth != panel.lastKeybindWidth) {
                    panel.lastKeybindWidth = newWidth;
                    button.setWidth(newWidth);
                }
            }
        }
    }

    private void renderButtonIfVisible(ButtonWidget button, DrawContext context, int mouseX, int mouseY, float delta) {
        int top = button.getY();
        int bottom = top + button.getHeight();

        boolean visible = bottom > getContentTop() && top < getContentBottom();

        button.visible = visible;
        button.active = visible;

        if (visible) {
            button.render(context, mouseX, mouseY, delta);
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        if (Float.compare(lastAppliedScrollOffset, scrollOffset) != 0) {
            rebuildUI();
        }

        refreshKeybindButtons();

        for (FeaturePanel panel : filteredPanels) {
            if (panel.toggleButton != null) {
                panel.toggleButton.visible = false;
            }

            if (panel.configButton != null) {
                panel.configButton.visible = false;
            }

            if (panel.keybindButton != null) {
                panel.keybindButton.visible = false;
            }
        }

        super.render(context, mouseX, mouseY, delta);

        context.enableScissor(0, getContentTop(), width, getContentBottom());

        for (FeaturePanel panel : filteredPanels) {
            if (panel.y + textRenderer.fontHeight < getContentTop() || panel.y > getContentBottom()) {
                continue;
            }

            boolean hovered = mouseX >= panel.x
                && mouseX <= panel.x + panel.titleWidth
                && mouseY >= panel.y
                && mouseY <= panel.y + textRenderer.fontHeight;

            int color = hovered ? ACCENT_COLOR : 0xFFFFFFFF;

            context.drawText(textRenderer, panel.titleText, panel.x, panel.y, color, false);
            context.drawText(textRenderer, panel.descriptionText, panel.x, panel.y + 12, 0xFF888888, false);

            if (panel.toggleButton != null) {
                renderButtonIfVisible(panel.toggleButton, context, mouseX, mouseY, delta);
            }

            if (panel.configButton != null) {
                renderButtonIfVisible(panel.configButton, context, mouseX, mouseY, delta);
            }

            if (panel.keybindButton != null) {
                renderButtonIfVisible(panel.keybindButton, context, mouseX, mouseY, delta);
            }
        }

        context.disableScissor();
    }

    @Override
    public void close() {
        config.save();

        FeatureKeybindManager.stopKeybindListening();

        if (client != null) {
            client.setScreen(parent);
        }
    }

    @Override
    public boolean shouldCloseOnEsc() {
        if (FeatureKeybindManager.isKeybindListening()) {
            return false;
        }

        return true;
    }
}