package com.github.dex.claudecode.config;

public final class ClaudeCodeConfig {
    public static final int MAX_LEVEL = 3;

    public static final int LEVEL_ONE_TOKENS = 60;
    public static final int LEVEL_TWO_TOKENS = 150;
    public static final int LEVEL_THREE_TOKENS = 350;

    public static final int LEVEL_ONE_FULL_RECOVERY_TICKS = 20 * 60 * 20;
    public static final int LEVEL_TWO_FULL_RECOVERY_TICKS = 15 * 60 * 20;
    public static final int LEVEL_THREE_FULL_RECOVERY_TICKS = 10 * 60 * 20;
    public static final int RECOVERY_DELAY_TICKS = 30 * 20;
    public static final double REENABLE_PERCENT = 0.10D;

    public static final int NORMAL_ATTACK_COST = 1;
    public static final int CRITICAL_ATTACK_COST = 2;

    public static final int ARMOR_WEAK_DAMAGE_COST = 1;
    public static final int ARMOR_MEDIUM_DAMAGE_COST = 2;
    public static final int ARMOR_EXPLOSION_DAMAGE_COST = 5;
    public static final float MEDIUM_DAMAGE_THRESHOLD = 4.0F;

    public static final int WEAKNESS_TICKS = 15 * 20;
    public static final int DARKNESS_TICKS = 5 * 20;
    public static final float RATE_LIMIT_HEALTH_DAMAGE = 4.0F;
    public static final float MIN_RATE_LIMIT_HEALTH = 1.0F;

    private ClaudeCodeConfig() {
    }

    public static int maxTokensForLevel(int level) {
        return switch (clampLevel(level)) {
            case 1 -> LEVEL_ONE_TOKENS;
            case 2 -> LEVEL_TWO_TOKENS;
            default -> LEVEL_THREE_TOKENS;
        };
    }

    public static int fullRecoveryTicksForLevel(int level) {
        return switch (clampLevel(level)) {
            case 1 -> LEVEL_ONE_FULL_RECOVERY_TICKS;
            case 2 -> LEVEL_TWO_FULL_RECOVERY_TICKS;
            default -> LEVEL_THREE_FULL_RECOVERY_TICKS;
        };
    }

    public static int activationThresholdForLevel(int level) {
        return Math.max(1, (int) Math.ceil(maxTokensForLevel(level) * REENABLE_PERCENT));
    }

    public static long recoveryTicksPerToken(int level) {
        return Math.max(1L, (long) Math.ceil(fullRecoveryTicksForLevel(level) / (double) maxTokensForLevel(level)));
    }

    private static int clampLevel(int level) {
        return Math.max(1, Math.min(MAX_LEVEL, level));
    }
}
