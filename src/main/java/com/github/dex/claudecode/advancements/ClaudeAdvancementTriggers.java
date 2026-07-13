package com.github.dex.claudecode.advancements;

import com.github.dex.claudecode.ClaudeCodeMod;
import net.minecraft.advancement.criterion.Criterion;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.network.ServerPlayerEntity;

public final class ClaudeAdvancementTriggers {
    public static final ClaudeBookObtainedCriterion CLAUDE_BOOK_OBTAINED =
            register("claude_book_obtained", new ClaudeBookObtainedCriterion());
    public static final ClaudeSimpleCriterion RATE_LIMITED =
            register("rate_limited", new ClaudeSimpleCriterion());
    public static final ClaudeSimpleCriterion RECOVERY_COMPLETE =
            register("recovery_complete", new ClaudeSimpleCriterion());
    public static final ClaudeSimpleCriterion EXTENDED_THINKING_USED =
            register("extended_thinking_used", new ClaudeSimpleCriterion());
    public static final ClaudeTokensSpentCriterion TOKENS_SPENT =
            register("tokens_spent", new ClaudeTokensSpentCriterion());
    public static final ClaudeSimpleCriterion MASTER =
            register("master", new ClaudeSimpleCriterion());

    private ClaudeAdvancementTriggers() {
    }

    public static void register() {
        ClaudeStats.register();
    }

    public static void triggerExtendedThinking(ServerPlayerEntity player) {
        EXTENDED_THINKING_USED.trigger(player);
    }

    private static <T extends Criterion<?>> T register(String path, T criterion) {
        return Registry.register(Registries.CRITERION, ClaudeCodeMod.id(path), criterion);
    }
}
