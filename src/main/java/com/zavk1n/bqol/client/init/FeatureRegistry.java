package com.zavk1n.bqol.client.init;

import com.zavk1n.bqol.features.*;

import com.zavk1n.bqol.features.BetterAntiInvisible;
import com.zavk1n.bqol.features.chat.BetterChat;
import com.zavk1n.bqol.features.clicker.BetterClicker;
import com.zavk1n.bqol.features.mine.BetterMine;
import com.zavk1n.bqol.features.rct.BetterRCT;
import com.zavk1n.bqol.features.spheres.BetterSpheres;
import com.zavk1n.bqol.features.totems.BetterTotems;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum FeatureRegistry {
    BETTER_MOVEMENT(
        BetterMovement::initialize,
        BetterMovement::update,
        BetterMovement::refreshBlockedStatus
    ),
    BETTER_INTERACT(
        BetterInteract::initialize,
        BetterInteract::refreshBlockedStatus
    ),
    BETTER_CLICKER (
        BetterClicker::initialize,
        BetterClicker::refreshBlockedStatus
    ),
    BETTER_GAMMA(
        BetterGamma::initialize,
        BetterGamma::refreshBlockedStatus
    ),
    BETTER_HURT_CAM(
        BetterHurtCam::initialize,
        BetterHurtCam::refreshBlockedStatus
    ),
    BETTER_THIRD_PERSON(
        BetterThirdPerson::initialize,
        BetterThirdPerson::refreshBlockedStatus
    ),
    BETTER_RRLS(
        BetterRRLS::initialize,
        BetterRRLS::refreshBlockedStatus
    ),
    BETTER_HOLOGRAMS(
        BetterHolograms::initialize,
        BetterHolograms::refreshBlockedStatus
    ),
    BETTER_SOUNDS(
        BetterSounds::initialize,
        BetterSounds::refreshBlockedStatus
    ),
    BETTER_TNT(
        BetterTnt::initialize,
        BetterTnt::refreshBlockedStatus
    ),
    BETTER_CHAT(
        BetterChat::initialize,
        BetterChat::refreshBlockedStatus
    ),
    BETTER_ZOOM(
        BetterZoom::initialize,
        BetterZoom::tick,
        BetterZoom::refreshBlockedStatus
    ),
    BETTER_PREFIXES(
        BetterPrefixes::initialize,
        BetterPrefixes::refreshBlockedStatus
    ),
    BETTER_DURABILTY(
        BetterDurability::initialize,
        BetterDurability::refreshBlockedStatus
    ),
    BETTER_HIT_COLOR(
        BetterHitColor::initialize,
        BetterHitColor::refreshBlockedStatus
    ),
    BETTER_HITBOXES(
        BetterHitboxes::initialize,
        BetterHitboxes::refreshBlockedStatus
    ),
    BETTER_SKY(
        BetterSky::initialize,
        BetterSky::refreshBlockedStatus
    ),
    BETTER_PARTICLES(
        BetterParticles::initialize,
        BetterParticles::onTick,
        BetterParticles::refreshBlockedStatus
    ),
    BETTER_LIQUID(
        BetterLiquid::initialize,
        BetterLiquid::refreshBlockedStatus
    ),
    BETTER_FOG(
        BetterFog::initialize,
        BetterFog::refreshBlockedStatus
    ),
    BETTER_HEALTH(
        BetterHealth::initialize,
        BetterHealth::refreshBlockedStatus
    ),
    NO_RENDER(
        NoRender::initialize,
        NoRender::refreshBlockedStatus
    ),
    BETTER_TP(
        BetterTP::initialize,
        BetterTP::refreshBlockedStatus
    ),
    BETTER_TOTEMS(
        BetterTotems::initialize,
        BetterTotems::refreshBlockedStatus
    ),
    BETTER_SPHERES(
        BetterSpheres::initialize,
        BetterSpheres::refreshBlockedStatus
    ),
    BETTER_RCT(
        BetterRCT::initialize,
        BetterRCT::refreshBlockedStatus
    ),
    BETTER_MINE(
        BetterMine::initialize,
        BetterMine::refreshBlockedStatus
    ),
    BETTER_ANTI_INVISIBLE (
        BetterAntiInvisible::initialize,
        BetterAntiInvisible::refreshBlockedStatus
    ),
    BETTER_HIT_COUNTER(
        BetterHitCounter::initialize,
        BetterHitCounter::refreshBlockedStatus
    );

    private static final FeatureRegistry[] VALUES = values();
    private static final FeatureRegistry[] TICKABLE_FEATURES = createTickableFeatures();

    private final Runnable initializer;
    private final Runnable tickHandler;
    private final Runnable blockedStatusRefresher;

    private boolean initialized;

    FeatureRegistry(Runnable initializer, Runnable blockedStatusRefresher) {
        this(initializer, null, blockedStatusRefresher);
    }

    FeatureRegistry(Runnable initializer, Runnable tickHandler, Runnable blockedStatusRefresher) {
        this.initializer = initializer;
        this.tickHandler = tickHandler;
        this.blockedStatusRefresher = blockedStatusRefresher;
    }

    private void init() {
        if (initialized) {
            return;
        }

        initializer.run();
        initialized = true;
    }

    public void tick() {
        if (tickHandler != null) {
            tickHandler.run();
        }
    }

    public void refreshBlockedStatus() {
        blockedStatusRefresher.run();
    }

    public static synchronized void initializeAll() {
        for (FeatureRegistry feature : VALUES) {
            feature.init();
        }

        refreshAllBlockedStatus();
    }

    public static void refreshAllBlockedStatus() {
        for (FeatureRegistry feature : VALUES) {
            feature.refreshBlockedStatus();
        }
    }

    private static FeatureRegistry[] createTickableFeatures() {
        int count = 0;

        for (FeatureRegistry feature : VALUES) {
            if (feature.tickHandler != null) {
                count++;
            }
        }

        FeatureRegistry[] result = new FeatureRegistry[count];
        int index = 0;

        for (FeatureRegistry feature : VALUES) {
            if (feature.tickHandler != null) {
                result[index++] = feature;
            }
        }

        return result;
    }

    public static void tickAll() {
        for (FeatureRegistry feature : TICKABLE_FEATURES) {
            feature.tickHandler.run();
        }
    }
}