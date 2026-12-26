package com.zavk1n.bqol.utils.liteapi;

import com.google.gson.*;
import com.zavk1n.bqol.BQoL;
import com.zavk1n.bqol.config.MainConfig;
import com.zavk1n.bqol.features.*;

import com.zavk1n.bqol.features.BetterAntiInvisible;
import com.zavk1n.bqol.features.chat.BetterChat;
import com.zavk1n.bqol.features.BetterClicker;
import com.zavk1n.bqol.features.mine.BetterMine;
import com.zavk1n.bqol.features.rct.BetterRCT;
import com.zavk1n.bqol.features.spheres.BetterSpheres;
import com.zavk1n.bqol.features.totems.BetterTotems;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

public final class LiteApiManager {
    private static final Identifier CHANNEL = Identifier.of("liteapi", "feature-control");
    private static final String CLIENT_ID = "bqol";
    private static final Gson GSON = new GsonBuilder()
        .registerTypeAdapter(CheckFeaturesRequest.class, new FeatureCheckerSerializer())
        .registerTypeAdapter(CheckFeaturesResponse.class, new FeatureCheckerDeserializer())
        .create();

    private static final ConcurrentHashMap<String, CompletableFuture<CheckFeaturesResponse>> pending = new ConcurrentHashMap<>();
    private static Set<String> blockedFeatures = new HashSet<>();

    private static final Set<String> manuallyBlockedFeatures = ConcurrentHashMap.newKeySet();

    private static final List<String> FEATURES = List.of(
            /// Better Movement
            "better_movement",

            "better_movement_default",
            "better_movement_stair_up",
            "better_movement_water_sprint",
            "better_movement_bridge_guard",

            /// Better Interact
            "better_interact",

            "better_interact_click_through",
            "better_interact_auto_signs",
            "better_interact_anti_signs",
            "better_interact_safe_harvest",
            "better_interact_boat_item_view",

            /// Better Clicker
            "better_clicker",

            /// Better Gamma
            "better_gamma",

            /// Better Hurt Cam
            "better_hurt_cam",

            /// Better Third Person
            "better_third_person",

            /// Better RRLS
            "better_rrls",

            /// Better Holograms
            "better_holograms",

            "better_holograms_visible_armor_stand",
            "better_holograms_anti_holograms",
            "better_holograms_raycasting",

            /// Better Sounds
            "better_sounds",

            /// Better Tnt
            "better_tnt",

            "better_tnt_timer_tnt",
            "better_tnt_alert",
            "better_tnt_alert_show_xyz",
            "better_tnt_alert_show_blocks",
            "better_tnt_explosion_area",

            /// Better Chat
            "better_chat",

            "better_chat_stack_messages",
            "better_chat_animation",
            "better_chat_more_history",
            "better_chat_heads",
            "better_chat_ping",
            "better_chat_copying_messages",
            "better_chat_timestamps",
            "better_chat_anti_direct",
            "better_chat_kill_message",

            /// Better Zoom
            "better_zoom",

            /// Better Prefixes
            "better_prefixes",

            "better_prefixes_name_protect",
            "better_prefixes_donate",
            "better_prefixes_title",

            /// Better Durability
            "better_durability",

            "better_durability_armor",
            "better_durability_weapon",

            /// Better Hit Color
            "better_hit_color",

            /// Better Hitboxes
            "better_hitboxes",

            /// Better Sky
            "better_sky",

            /// Shulker Particles
            "better_particles",

            "better_particles_shulkers",
            "better_particles_totems",

            /// Better Liquid
            "better_liquid",

            "better_liquid_water_color",
            "better_liquid_lava_color",
            "better_liquid_water_transparency",
            "better_liquid_lava_transparency",
            "better_liquid_water_color_intensity",
            "better_liquid_lava_color_intensity",

            /// Better Fog
            "better_fog",

            "better_fog_color",
            "better_fog_distance",
            "better_fog_no_fog",
            "better_fog_night_vision",
            "better_fog_no_blindness",

            /// Better Health
            "better_health",

            /// No Render
            "no_render",

            /// Better Totems
            "better_totems",
            "better_totems_counter",

            "better_totems_holyworld",
            "better_totems_reallyworld",

            /// Better Spheres
            "better_spheres",

            "better_spheres_holyworld",
            "better_spheres_holyworld_golden",

            "better_spheres_reallyworld",

            /// Better Duels
            "better_duels",

            "better_duels_noobPvP",
            "better_duels_aormio",
            "better_duels_prostotrainer",

            /// Better RCT
            "better_rct",

            "better_rct_holyworld",
            "better_rct_fillcube",
            "better_rct_reallyworld",
            "better_rct_faketime",

            /// Better Mine
            "better_mine",

            "better_mine_holyworld",
            "better_mine_holyworld_mine_helper",
            "better_mine_funtime",
            "better_mine_funtime_mine_helper",
            "better_mine_faketime",
            "better_mine_faketime_mine_helper",

            /// Better Anti Invisible
            "better_anti_invisible",

            /// Better Hit Counter
            "better_hit_counter"
    );

    private static long lastRequestTime = 0;
    private static final long RATE_LIMIT_MS = 10_000;

    private record LiteApiPayload(byte[] data) implements CustomPayload {

        private static final Id<LiteApiPayload> ID =
            new Id<>(CHANNEL);

        private static final PacketCodec<RegistryByteBuf, LiteApiPayload> CODEC =
            PacketCodec.of(
                (payload, buf) -> buf.writeByteArray(payload.data()), buf -> {
                    byte[] bytes = new byte[buf.readableBytes()];
                    buf.readBytes(bytes);
                    return new LiteApiPayload(bytes);
                }
            );

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public static void register() {
        PayloadTypeRegistry.playC2S().register(LiteApiPayload.ID, LiteApiPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(LiteApiPayload.ID, LiteApiPayload.CODEC);

        ClientPlayNetworking.registerGlobalReceiver(LiteApiPayload.ID, (payload, context) -> {
            String json = new String(payload.data(), StandardCharsets.UTF_8);
            context.client().execute(() -> handleResponse(json));
        });

        BQoL.LOGGER.info("LiteApi: feature-control payload registered");
    }

    public static CompletableFuture<CheckFeaturesResponse> sendRequest() {
        long now = System.currentTimeMillis();

        if (now - lastRequestTime < RATE_LIMIT_MS) {
            BQoL.LOGGER.warn("LiteApi: rate limited, skipping request");
            return CompletableFuture.completedFuture(null);
        }

        return sendRequestWithRetry(2, RATE_LIMIT_MS);
    }

    private static CompletableFuture<CheckFeaturesResponse> sendRequestWithRetry(int maxAttempts, long delayMs) {
        return sendRequestInternal(maxAttempts, delayMs, 0);
    }

    private static CompletableFuture<CheckFeaturesResponse> sendRequestInternal(int maxAttempts, long delayMs, int attempt) {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client == null || client.getNetworkHandler() == null) {
            BQoL.LOGGER.warn("LiteApi: not connected, skipping request");
            return CompletableFuture.completedFuture(null);
        }

        CheckFeaturesRequest request = new CheckFeaturesRequest(CLIENT_ID, FEATURES);
        CompletableFuture<CheckFeaturesResponse> responseFuture = new CompletableFuture<>();

        pending.put(request.id(), responseFuture);

        String json = GSON.toJson(request);

        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeBytes(json.getBytes(StandardCharsets.UTF_8));

        byte[] bytes = new byte[buf.readableBytes()];

        buf.readBytes(bytes);

        ClientPlayNetworking.send(new LiteApiPayload(bytes));

        lastRequestTime = System.currentTimeMillis();

        BQoL.LOGGER.info("LiteApi: sent request id={}, attempt={}", request.id(), attempt + 1);

        return responseFuture
            .orTimeout(5, TimeUnit.SECONDS)
            .handle((response, throwable) -> {

                pending.remove(request.id());

                if (throwable == null) {
                    return response;
                }

                BQoL.LOGGER.warn("LiteApi: request {} timed out (attempt {})", request.id(), attempt + 1);

                if (attempt + 1 >= maxAttempts) {
                    return null;
                }

                CompletableFuture<CheckFeaturesResponse> retry =
                    new CompletableFuture<>();

                CompletableFuture
                    .delayedExecutor(delayMs, TimeUnit.MILLISECONDS)
                    .execute(() ->
                        sendRequestInternal(
                            maxAttempts,
                            delayMs,
                            attempt + 1
                        ).thenAccept(retry::complete)
                    );

                return retry.join();
            })
            .thenCompose(response -> {

                if (response == null) {
                    return CompletableFuture.completedFuture(null);
                }

                if (response.isOk()) {
                    return CompletableFuture.completedFuture(response);
                }

                switch (response.error()) {

                    case "BAD_REQUEST":
                    case "RATE_LIMITED":
                        BQoL.LOGGER.warn("LiteApi: request rejected ({}){}", response.error(), response.message() != null ? ": " + response.message() : "");
                        return CompletableFuture.completedFuture(response);

                    case "NOT_FOUND":
                        BQoL.LOGGER.error("LiteApi: server does not support checkFeatures()");
                        return CompletableFuture.completedFuture(response);

                    case "INTERNAL_ERROR":
                        if (attempt + 1 >= maxAttempts) {
                            return CompletableFuture.completedFuture(response);
                        }

                        CompletableFuture<CheckFeaturesResponse> retry = new CompletableFuture<>();
                        CompletableFuture
                            .delayedExecutor(delayMs, TimeUnit.MILLISECONDS)
                            .execute(() -> sendRequestInternal(maxAttempts, delayMs, attempt + 1)
                                .thenAccept(retry::complete)
                            );

                        return retry;

                    default:
                        return CompletableFuture.completedFuture(response);
                }
            });
    }

    private static void handleResponse(String json) {
        try {
            JsonObject root = JsonParser.parseString(json).getAsJsonObject();

            if (root.has("event")) {
                BQoL.LOGGER.debug("LiteApi: ignoring push event '{}'", root.get("event").getAsString());
                return;
            }

            CheckFeaturesResponse response = GSON.fromJson(root, CheckFeaturesResponse.class);
            CompletableFuture<CheckFeaturesResponse> future = pending.remove(response.id());

            if (future == null) {
                BQoL.LOGGER.warn("LiteApi: received response for unknown request id={}", response.id());
                return;
            }

            future.complete(response);

            if (response.isOk()) {
                updateBlocklist(new HashSet<>(response.blocklist()));

                BQoL.LOGGER.info(
                    "LiteApi: received response id={}, blocklist size={}",
                    response.id(),
                    response.blocklist().size()
                );
            } else { BQoL.LOGGER.info("LiteApi: not received responce :(");
            }

        } catch (JsonParseException e) {
            BQoL.LOGGER.warn("LiteApi: failed to parse response: {}", e.getMessage());
        } catch (Exception e) {
            BQoL.LOGGER.error("LiteApi: failed to handle response", e);
        }
    }

    public static void updateBlocklist (Set<String> newBlocked) {
        blockedFeatures = new HashSet<>(newBlocked);

        BQoL.LOGGER.info("LiteApi: blocked features updated: {}", getBlockedFeatures());

        applyBlockingModules();
    }

    public static void manualBlock(String featureId) {
        if (featureId == null || featureId.isBlank()) {
            return;
        }

        manuallyBlockedFeatures.add(featureId);

        BQoL.LOGGER.info("LiteApi: manually blocked feature {}", featureId);

        applyBlockingModules();
    }

    public static void manualUnblock(String featureId) {
        if (featureId == null || featureId.isBlank()) {
            return;
        }

        manuallyBlockedFeatures.remove(featureId);

        BQoL.LOGGER.info("LiteApi: manually unblocked feature {}", featureId);

        applyBlockingModules();
    }

    /// Применение блокировок модулей
    private static void applyBlockingModules() {
        MainConfig config = MainConfig.getInstance();
        MinecraftClient client = MinecraftClient.getInstance();

        /// Better Movement
        if (isFeatureBlocked("better_movement")) config.setBetterMovementEnabled(false);

        if (isFeatureBlocked("better_movement_default")) config.setBetterMovementDefault(false);
        if (isFeatureBlocked("better_movement_stair_up")) config.setBetterMovementStairUp(false);
        if (isFeatureBlocked("better_movement_water_sprint")) config.setBetterMovementWaterSprint(false);
        if (isFeatureBlocked("better_movement_bridge_guard")) config.setBetterMovementBridgeGuard(false);

        BetterMovement.refreshBlockedStatus();

        /// Better Interact
        if (isFeatureBlocked("better_interact")) config.setBetterInteractEnabled(false);

        if (isFeatureBlocked("better_interact_click_through")) config.setBetterInteractClickThrough(false);
        if (isFeatureBlocked("better_interact_anti_signs")) config.setBetterInteractAntiSigns(false);
        if (isFeatureBlocked("better_interact_auto_signs")) config.setBetterInteractAutoSigns(false);
        if (isFeatureBlocked("better_interact_safe_harvest")) config.setBetterInteractSafeHarvest(false);
        if (isFeatureBlocked("better_interact_boat_item_view")) config.setBetterInteractBoatItemView(false);

        BetterInteract.refreshBlockedStatus();

        /// Better Clicker
        if (isFeatureBlocked("better_clicker")) config.setBetterClickerEnabled(false);

        BetterClicker.refreshBlockedStatus();

        /// Better Gamma
        if (isFeatureBlocked("better_gamma")) config.setBetterGammaEnabled(false);

        BetterGamma.refreshBlockedStatus();

        /// Better Hurt Cam
        if (isFeatureBlocked("better_hurt_cam")) config.setBetterHurtCamEnabled(false);

        BetterHurtCam.refreshBlockedStatus();

        /// Better Third Person
        if (isFeatureBlocked("better_third_person")) config.setBetterThirdPersonEnabled(false);

        BetterThirdPerson.refreshBlockedStatus();

        /// Better RRLS
        if (isFeatureBlocked("better_rrls")) config.setBetterRRLSEnabled(false);

        BetterRRLS.refreshBlockedStatus();

        /// Better Holograms
        if (isFeatureBlocked("better_holograms")) config.setBetterHologramsEnabled(false);

        if (isFeatureBlocked("better_holograms_visible_armor_stand")) config.setBetterHologramsVisibleArmorStand(false);
        if (isFeatureBlocked("better_holograms_anti_holograms")) config.setBetterHologramsAntiHolograms(false);
        if (isFeatureBlocked("better_holograms_raycasting")) config.setBetterHologramsRaycasting(false);

        BetterHolograms.refreshBlockedStatus();

        /// Better Sounds
        if (isFeatureBlocked("better_sounds")) config.setBetterSoundsEnabled(false);

        BetterSounds.refreshBlockedStatus();

        /// Better Tnt
        if (isFeatureBlocked("better_tnt")) config.setBetterTntEnabled(false);

        if (isFeatureBlocked("better_tnt_timer_tnt")) config.setBetterTntTimer(false);
        if (isFeatureBlocked("better_tnt_alert")) config.setBetterTntAlert(false);
        if (isFeatureBlocked("better_tnt_alert_show_xyz")) config.setBetterTntAlertShowXYZ(false);
        if (isFeatureBlocked("better_tnt_alert_show_blocks")) config.setBetterTntAlertShowBlocks(false);
        if (isFeatureBlocked("better_tnt_explosion_area")) config.setBetterTntExplosionArea(false);

        BetterTnt.refreshBlockedStatus();

        /// Better Chat
        if (isFeatureBlocked("better_chat")) config.setBetterChatEnabled(false);

        if (isFeatureBlocked("better_chat_stack_messages")) config.setBetterChatStackMessages(false);
        if (isFeatureBlocked("better_chat_animation")) config.setBetterChatAnimation(false);
        if (isFeatureBlocked("better_chat_more_history")) config.setBetterChatMoreHistory(false);
        if (isFeatureBlocked("better_chat_heads")) config.setBetterChatHeads(false);
        if (isFeatureBlocked("better_chat_ping")) config.setBetterChatPing(false);
        if (isFeatureBlocked("better_chat_copying_messages")) config.setBetterChatCopyingMessages(false);
        if (isFeatureBlocked("better_chat_timestamps")) config.setBetterChatTimestamps(false);
        if (isFeatureBlocked("better_chat_anti_direct")) config.setBetterChatAntiDirect(false);
        if (isFeatureBlocked("better_chat_kill_message")) config.setBetterChatKillMessage(false);

        BetterChat.refreshBlockedStatus();

        /// Better Zoom
        if (isFeatureBlocked("better_zoom")) config.setBetterZoomEnabled(false);

        BetterZoom.refreshBlockedStatus();

        /// Better Prefixes
        if (isFeatureBlocked("better_prefixes")) config.setBetterPrefixesEnabled(false);

        if (isFeatureBlocked("better_prefixes_name_protect")) config.setBetterPrefixesNameProtect(false);
        if (isFeatureBlocked("better_prefixes_donate")) config.setBetterPrefixesDonate(false);
        if (isFeatureBlocked("better_prefixes_title")) config.setBetterPrefixesTitle(false);

        BetterPrefixes.refreshBlockedStatus();

        /// Better Durability
        if (isFeatureBlocked("better_durability")) config.setBetterDurabilityEnabled(false);

        if (isFeatureBlocked("better_durability_armor")) config.setBetterDurabilityArmor(false);
        if (isFeatureBlocked("better_durability_weapon")) config.setBetterDurabilityTool(false);

        BetterDurability.refreshBlockedStatus();

        /// Better Hit Color
        if (isFeatureBlocked("better_hit_color")) config.setBetterHitColorEnabled(false);

        BetterHitColor.refreshBlockedStatus();

        /// Better Hitboxes
        if (isFeatureBlocked("better_hitboxes")) config.setBetterHitboxesEnabled(false);

        BetterHitboxes.refreshBlockedStatus();

        /// Better Totems
        if (isFeatureBlocked("better_totems")) config.setBetterTotemsEnabled(false);
        if (isFeatureBlocked("better_totems_counter")) config.setBetterTotemsCounterEnabled(false);

        if (isFeatureBlocked("better_totems_holyworld")) config.setHolyWorldTotemsEnabled(false);
        if (isFeatureBlocked("better_totems_reallyworld")) config.setReallyWorldTotemsEnabled(false);

        BetterTotems.refreshBlockedStatus();

        /// Better Spheres
        if (isFeatureBlocked("better_spheres")) config.setBetterSpheresEnabled(false);

        if (isFeatureBlocked("better_spheres_holyworld")) {
            config.setHolyWorldSpheresEnabled(false);
            config.setHWGoldenSpheres(false);
        }
        if (isFeatureBlocked("better_spheres_holyworld_golden")) config.setHWGoldenSpheres(false);
        if (isFeatureBlocked("better_spheres_reallyworld")) config.setReallyWorldSpheresEnabled(false);

        BetterSpheres.refreshBlockedStatus();

        /// Better Sky
        if (isFeatureBlocked("better_sky")) config.setBetterSkyEnabled(false);

        BetterSky.refreshBlockedStatus();

        /// Better Particles
        if (isFeatureBlocked("better_particles")) config.setBetterParticlesEnabled(false);

        if (isFeatureBlocked("better_particles_shulkers")) config.setBetterParticlesShulkersEnabled(false);
        if (isFeatureBlocked("better_particles_totems")) config.setBetterParticlesShulkersEnabled(false);

        BetterParticles.refreshBlockedStatus();

        /// Better Liquid
        if (isFeatureBlocked("better_liquid")) config.setBetterLiquidEnabled(false);

        if (isFeatureBlocked("better_liquid_water_color")) config.setBetterLiquidWaterColorEnabled(false);
        if (isFeatureBlocked("better_liquid_lava_color")) config.setBetterLiquidLavaColorEnabled(false);

        if (isFeatureBlocked("better_liquid_water_transparency")) config.setBetterLiquidWaterTransparencyEnabled(false);
        if (isFeatureBlocked("better_liquid_lava_transparency")) config.setBetterLiquidLavaTransparencyEnabled(false);

        if (isFeatureBlocked("better_liquid_water_color_intensity")) config.setBetterLiquidWaterColorIntensityEnabled(false);
        if (isFeatureBlocked("better_liquid_lava_color_intensity")) config.setBetterLiquidLavaColorIntensityEnabled(false);

        BetterLiquid.refreshBlockedStatus();

        /// Better Fog
        if (isFeatureBlocked("better_fog")) {
            config.setBetterFogEnabled(false);
            if (client != null && client.worldRenderer != null) client.worldRenderer.reload();
        }

        if (isFeatureBlocked("better_fog_color")) config.setBetterFogColor(0x000000);
        if (isFeatureBlocked("better_fog_distance")) config.setBetterFogDistance(16);
        if (isFeatureBlocked("better_fog_no_fog")) config.setBetterFogNoFog(false);
        if (isFeatureBlocked("better_fog_night_vision")) config.setBetterFogNightVision(false);
        if (isFeatureBlocked("better_fog_no_blindness")) config.setBetterFogNoBlindness(false);

        BetterFog.refreshBlockedStatus();

        /// Better Health
        if (isFeatureBlocked("better_health")) {
            config.setBetterHealthEnabled(false);
            BetterHealth.resetDisplay();
        }

        BetterHealth.refreshBlockedStatus();

        /// No Renders
        if (isFeatureBlocked("no_render")) config.setNoRenderEnabled(false);

        NoRender.refreshBlockedStatus();

        /// Better RCT
        if (isFeatureBlocked("better_rct")) config.setBetterRCTEnabled(false);

        if (isFeatureBlocked("better_rct_holyworld")) config.setBetterRCTHolyWorld(false);
        if (isFeatureBlocked("better_rct_fillcube")) config.setBetterRCTFillCube(false);
        if (isFeatureBlocked("better_rct_reallyworld")) config.setBetterRCTReallyWorld(false);
        if (isFeatureBlocked("better_rct_faketime")) config.setBetterRCTFakeTime(false);

        BetterRCT.refreshBlockedStatus();

        /// Better Mine
        if (isFeatureBlocked("better_mine")) config.setBetterMineEnabled(false);

        if (isFeatureBlocked("better_mine_holyworld")) config.setBetterMineHolyWorldEnabled(false);
        if (isFeatureBlocked("better_mine_holyworld_mine_helper")) config.setHolyWorldMineHelperEnabled(false);
        if (isFeatureBlocked("better_mine_funtime")) config.setBetterMineFunTimeEnabled(false);
        if (isFeatureBlocked("better_mine_funtime_mine_helper")) config.setFunTimeMineHelperEnabled(false);
        if (isFeatureBlocked("better_mine_faketime")) config.setBetterMineFakeTimeEnabled(false);
        if (isFeatureBlocked("better_mine_faketime_mine_helper")) config.setFakeTimeMineHelperEnabled(false);

        BetterMine.refreshBlockedStatus();

        /// Better Anti Invisible
        if (isFeatureBlocked("better_anti_invisible")) config.setBetterAntiInvisibleEnabled(false);

        BetterAntiInvisible.refreshBlockedStatus();

        /// Better Hit Counter
        if (isFeatureBlocked("better_hit_counter")) config.setBetterHitCounterEnabled(false);

        BetterHitCounter.refreshBlockedStatus();
    }

    public static boolean isFeatureBlocked(String feature) {
        return blockedFeatures.contains(feature) || manuallyBlockedFeatures.contains(feature);
    }

    public static Set<String> getBlockedFeatures() {
        Set<String> result = new HashSet<>(blockedFeatures);

        result.addAll(manuallyBlockedFeatures);

        return Collections.unmodifiableSet(result);
    }

    public static void reset() {
        pending.clear();

        blockedFeatures.clear();

        applyBlockingModules();

        lastRequestTime = 0;

        BQoL.LOGGER.info("LiteApi: reset");
    }
}