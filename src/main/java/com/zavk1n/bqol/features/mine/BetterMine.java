package com.zavk1n.bqol.features.mine;

import com.zavk1n.bqol.BQoL;
import com.zavk1n.bqol.config.MainConfig;
import com.zavk1n.bqol.features.mine.funtime.FunTimeProcess;
import com.zavk1n.bqol.features.mine.holyworld.HolyWorldProcess;
import com.zavk1n.bqol.features.mine.faketime.FakeTimeProcess;
import com.zavk1n.bqol.utils.chat.Chat;
import com.zavk1n.bqol.utils.liteapi.LiteApiManager;

import com.zavk1n.bqol.utils.serverchecker.ServerChecker;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

import java.util.Locale;

@Environment(EnvType.CLIENT)
public class BetterMine {
    private MinecraftClient mc() {
        if (client == null) {
            client = MinecraftClient.getInstance();
        }

        return client;
    }

    private BetterMine() {
        holyWorldProcess = new HolyWorldProcess();
        funTimeProcess = new FunTimeProcess();
        fakeTimeProcess = new FakeTimeProcess();
    }

    private MinecraftClient client;
    private static BetterMine instance;
    private final MainConfig config = MainConfig.getInstance();

    private final BlockedFeatures blocked = new BlockedFeatures();
    private static class BlockedFeatures {
        boolean main;
        boolean holyWorld;
        boolean holyWorldMineHelper;
        boolean funTime;
        boolean funTimeMineHelper;
        boolean fillCube;
        boolean fillCubeMineHelper;
        boolean fakeTime;
        boolean fakeTimeMineHelper;
    }

    private final HolyWorldProcess holyWorldProcess;
    private final FunTimeProcess funTimeProcess;
    private final FakeTimeProcess fakeTimeProcess;

    public int MESSAGE_COLOR = 0xC7C2FF;

    public static void initialize() {
        if (instance != null) {
            return;
        }
        instance = new BetterMine();
        instance.refreshBlockedStatusInternal();
        BQoL.LOGGER.info("Better Mine initialized");
    }

    public static BetterMine getInstance() {
        if (instance == null) {
            initialize();
        }

        return instance;
    }

    public static void refreshBlockedStatus() {
        if (instance != null) {
            instance.refreshBlockedStatusInternal();
        }
    }

    public static boolean isEnabled() {
        return instance != null && instance.isEnabledInternal();
    }

    public static void setEnabled(boolean enabled) {
        if (instance != null) {
            instance.setEnabledInternal(enabled);
        }
    }

    public static boolean isHolyWorldEnabled() {
        return instance != null && instance.isHolyWorldEnabledInternal();
    }

    public static void setHolyWorldEnabled(boolean enabled) {
        if (instance != null) {
            instance.setHolyWorldEnabledInternal(enabled);
        }
    }

    public static boolean isHolyWorldMineHelperEnabled() {
        return instance != null && instance.isHolyWorldMineHelperEnabledInternal();
    }

    public static void setHolyWorldMineHelperEnabled(boolean enabled) {
        if (instance != null) {
            instance.setHolyWorldMineHelperEnabledInternal(enabled);
        }
    }

    public static boolean isFunTimeEnabled() {
        return instance != null && instance.isFunTimeEnabledInternal();
    }

    public static void setFunTimeEnabled(boolean enabled) {
        if (instance != null) {
            instance.setFunTimeEnabledInternal(enabled);
        }
    }

    public static boolean isFunTimeMineHelperEnabled() {
        return instance != null && instance.isFunTimeMineHelperEnabledInternal();
    }

    public static void setFunTimeMineHelperEnabled(boolean enabled) {
        if (instance != null) {
            instance.setFunTimeMineHelperEnabledInternal(enabled);
        }
    }

    public static boolean isFakeTimeEnabled() {
        return instance != null && instance.isFakeTimeEnabledInternal();
    }

    public static void setFakeTimeEnabled(boolean enabled) {
        if (instance != null) {
            instance.setFakeTimeEnabledInternal(enabled);
        }
    }

    public static boolean isFakeTimeMineHelperEnabled() {
        return instance != null && instance.isFakeTimeMineHelperEnabledInternal();
    }

    public static void setFakeTimeMineHelperEnabled(boolean enabled) {
        if (instance != null) {
            instance.setFakeTimeMineHelperEnabledInternal(enabled);
        }
    }

    public static HolyWorldProcess getHolyWorldMineHelper() {
        return getInstance().holyWorldProcess;
    }
    public static FunTimeProcess getFunTimeMineHelper() {
        return getInstance().funTimeProcess;
    }
    public static FakeTimeProcess getFakeTimeMineHelper() { return getInstance().fakeTimeProcess; }

    private void refreshBlockedStatusInternal() {
        blocked.main = LiteApiManager.isFeatureBlocked("better_mine");
        blocked.holyWorld = LiteApiManager.isFeatureBlocked("better_mine_holyworld");
        blocked.holyWorldMineHelper = LiteApiManager.isFeatureBlocked("better_mine_holyworld_mine_helper");
        blocked.funTime = LiteApiManager.isFeatureBlocked("better_mine_funtime");
        blocked.funTimeMineHelper = LiteApiManager.isFeatureBlocked("better_mine_funtime_mine_helper");
        blocked.fakeTime = LiteApiManager.isFeatureBlocked("better_mine_faketime");
        blocked.fakeTimeMineHelper = LiteApiManager.isFeatureBlocked("better_mine_faketime_mine_helper");
    }

    private boolean isEnabledInternal() {
        return config.isBetterMineEnabled() && !blocked.main;
    }

    private void setEnabledInternal(boolean enabled) {
        config.setBetterMineEnabled(enabled);

        refreshBlockedStatusInternal();

        if (!enabled) {
            holyWorldProcess.stopSilently();
        }
    }

    private boolean isHolyWorldEnabledInternal() {
        return isEnabledInternal()
            && config.isBetterMineHolyWorldEnabled()
            && !blocked.holyWorld;
    }

    private void setHolyWorldEnabledInternal(boolean enabled) {
        config.setBetterMineHolyWorldEnabled(enabled);

        if (!enabled) {
            holyWorldProcess.stopSilently();
        }
    }

    private boolean isHolyWorldMineHelperEnabledInternal() {
        return isHolyWorldEnabledInternal()
            && config.isHolyWorldMineHelperEnabled()
            && !blocked.holyWorldMineHelper;
    }

    private void setHolyWorldMineHelperEnabledInternal(boolean enabled) {
        config.setHolyWorldMineHelperEnabled(enabled);

        if (!enabled) {
            holyWorldProcess.stopSilently();
        }
    }

    private boolean isFunTimeEnabledInternal() {
        return isEnabledInternal()
            && config.isBetterMineFunTimeEnabled()
            && !blocked.funTime;
    }

    private void setFunTimeEnabledInternal(boolean enabled) {
        config.setBetterMineFunTimeEnabled(enabled);

        if (!enabled) {
            funTimeProcess.stopSilently();
        }
    }

    private boolean isFunTimeMineHelperEnabledInternal() {
        return isFunTimeEnabledInternal()
            && config.isFunTimeMineHelperEnabled()
            && !blocked.funTimeMineHelper;
    }

    private void setFunTimeMineHelperEnabledInternal(boolean enabled) {
        config.setFunTimeMineHelperEnabled(enabled);

        if (!enabled) {
            funTimeProcess.stopSilently();
        }
    }

    private boolean isFakeTimeEnabledInternal() {
        return isEnabledInternal()
            && config.isBetterMineFakeTimeEnabled()
            && !blocked.fakeTime;
    }

    private void setFakeTimeEnabledInternal(boolean enabled) {
        config.setBetterMineFakeTimeEnabled(enabled);

        if (!enabled) {
            fakeTimeProcess.stopSilently();
        }
    }

    private boolean isFakeTimeMineHelperEnabledInternal() {
        return isFakeTimeEnabledInternal()
            && config.isFakeTimeMineHelperEnabled()
            && !blocked.fakeTimeMineHelper;
    }

    private void setFakeTimeMineHelperEnabledInternal(boolean enabled) {
        config.setFakeTimeMineHelperEnabled(enabled);

        if (!enabled) {
            fakeTimeProcess.stopSilently();
        }
    }

    public void onTick(MinecraftClient mc) {
        if (!isEnabledInternal()) {
            holyWorldProcess.stopSilently();
            funTimeProcess.stopSilently();
            fakeTimeProcess.stopSilently();
            return;
        }

        if (mc == null || mc.player == null || mc.world == null) {
            holyWorldProcess.stopSilently();
            funTimeProcess.stopSilently();
            fakeTimeProcess.stopSilently();
            return;
        }

        boolean holyWorld = ServerChecker.isHolyWorld();
        boolean funTime = ServerChecker.isFunTime();
        boolean fillCube = ServerChecker.isFillCube();
        boolean fakeTime = ServerChecker.isFakeTime();

        if (holyWorld && isHolyWorldMineHelperEnabledInternal()) {
            holyWorldProcess.tick(mc);
        } else {
            holyWorldProcess.stopSilently();
        }

        if (funTime && isFunTimeMineHelperEnabledInternal()) {
            funTimeProcess.tick(mc);
        } else {
            funTimeProcess.stopSilently();
        }

        if (fakeTime && isFakeTimeMineHelperEnabledInternal()) {
            fakeTimeProcess.tick(mc);
        } else {
            fakeTimeProcess.stopSilently();
        }
    }

    public boolean onChat(String message) {
        if (!isEnabledInternal()) {
            return true;
        }

        return handleCommand(message);
    }

    public boolean onCommand(String command) {
        if (!isEnabledInternal()) {
            return true;
        }

        return handleCommand("/" + command);
    }

    private boolean handleCommand(String message) {
        String trimmed = message.trim();

        if (trimmed.isEmpty()) {
            return true;
        }

        String[] parts = trimmed.split("\\s+");
        String command = parts[0].toLowerCase(Locale.ROOT);

        if (!command.equals(".minehelper")) {
            return true;
        }

        if (ServerChecker.isFunTime()) {
            if (!isFunTimeMineHelperEnabledInternal()) {
                return false;
            }

            return handleMineHelperCommand(parts);
        }

        if (ServerChecker.isHolyWorld()) {
            if (!isHolyWorldMineHelperEnabledInternal()) {
                return false;
            }

            return handleMineHelperCommand(parts);
        }

        if (ServerChecker.isFakeTime()) {
            if (!isFakeTimeMineHelperEnabledInternal()) {
                return false;
            }

            return handleMineHelperCommand(parts);
        }

        return true;
    }

    private boolean handleMineHelperCommand(String[] args) {
        if (ServerChecker.isFunTime() && !isFunTimeMineHelperEnabledInternal()) {
            return false;
        }

        if (ServerChecker.isHolyWorld() && !isHolyWorldMineHelperEnabledInternal()) {
            return false;
        }

        if (ServerChecker.isFakeTime() && !isFakeTimeMineHelperEnabledInternal()) {
            return false;
        }

        if (ServerChecker.isFunTime()) {
            if (args.length != 2) {
                Chat.info(mc(), Text.literal("Использование: .minehelper <default>").styled(style -> style.withColor(MESSAGE_COLOR)));
                return false;
            }

            FunTimeProcess.Mode mode = FunTimeProcess.Mode.from(args[1]);

            if (mode == null) {
                Chat.info(mc(), Text.literal("Доступные режимы: default").styled(style -> style.withColor(MESSAGE_COLOR)));
                return false;
            }

            funTimeProcess.setAnalyzeMode(mode);
            funTimeProcess.start(mode);

            return false;
        }

        if (ServerChecker.isHolyWorld()) {
            if (args.length != 2) {
                Chat.info(mc(), Text.literal("Использование: .minehelper <default/nether>").styled(style -> style.withColor(MESSAGE_COLOR)));
                return false;
            }

            HolyWorldProcess.Mode mode = HolyWorldProcess.Mode.from(args[1]);

            if (mode == null) {
                Chat.info(mc(), Text.literal("Доступные режимы: default, nether").styled(style -> style.withColor(MESSAGE_COLOR)));
                return false;
            }

            holyWorldProcess.setAnalyzeMode(mode);
            holyWorldProcess.start(mode);

            return false;
        }

        if (ServerChecker.isFakeTime()) {
            if (args.length != 2) {
                Chat.info(mc(), Text.literal("Использование: .minehelper <default/nether>").styled(style -> style.withColor(MESSAGE_COLOR)));
                return false;
            }

            FakeTimeProcess.Mode mode = FakeTimeProcess.Mode.from(args[1]);

            if (mode == null) {
                Chat.info(mc(), Text.literal("Доступные режимы: default, nether").styled(style -> style.withColor(MESSAGE_COLOR)));
                return false;
            }

            fakeTimeProcess.setAnalyzeMode(mode);
            fakeTimeProcess.start(mode);

            return false;
        }

        Chat.info(mc(), Text.literal("Mine Helper доступен только на серверах из модулей Better Mine.").styled(style -> style.withColor(MESSAGE_COLOR)));
        return false;
    }
}