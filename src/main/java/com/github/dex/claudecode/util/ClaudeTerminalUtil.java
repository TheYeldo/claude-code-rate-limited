package com.github.dex.claudecode.util;

import net.minecraft.item.ItemStack;

public final class ClaudeTerminalUtil {
    public static final int LEVEL_ONE_XP_COST = 3;
    public static final int LEVEL_TWO_XP_COST = 7;
    public static final int LEVEL_THREE_XP_COST = 15;

    private static final int LEVEL_ONE_FULL_RECOVERY_TICKS = 10 * 20;
    private static final int LEVEL_TWO_FULL_RECOVERY_TICKS = 15 * 20;
    private static final int LEVEL_THREE_FULL_RECOVERY_TICKS = 20 * 20;
    private static final int MIN_RECOVERY_TICKS = 3 * 20;

    private ClaudeTerminalUtil() {
    }

    public static boolean isRecoverableClaudeItem(ItemStack stack) {
        return ClaudeEnchantmentUtil.hasAppliedClaudeCode(stack);
    }

    public static int xpCostForLevel(int level) {
        return switch (level) {
            case 1 -> LEVEL_ONE_XP_COST;
            case 2 -> LEVEL_TWO_XP_COST;
            case 3 -> LEVEL_THREE_XP_COST;
            default -> 0;
        };
    }

    public static int fullRecoveryTicksForLevel(int level) {
        return switch (level) {
            case 1 -> LEVEL_ONE_FULL_RECOVERY_TICKS;
            case 2 -> LEVEL_TWO_FULL_RECOVERY_TICKS;
            case 3 -> LEVEL_THREE_FULL_RECOVERY_TICKS;
            default -> 0;
        };
    }

    public static int recoveryTicksForMissingTokens(int level, int tokens, int maxTokens) {
        if (level <= 0 || maxTokens <= 0 || tokens >= maxTokens) {
            return 0;
        }

        int missingTokens = Math.max(1, maxTokens - Math.max(0, tokens));
        int fullTicks = fullRecoveryTicksForLevel(level);
        int scaledTicks = (int) Math.ceil(fullTicks * (missingTokens / (double) maxTokens));
        return Math.max(MIN_RECOVERY_TICKS, scaledTicks);
    }

    public static int progressPermille(long elapsedTicks, int durationTicks) {
        if (durationTicks <= 0) {
            return 0;
        }
        return (int) Math.max(0, Math.min(1000, (elapsedTicks * 1000L) / durationTicks));
    }
}
