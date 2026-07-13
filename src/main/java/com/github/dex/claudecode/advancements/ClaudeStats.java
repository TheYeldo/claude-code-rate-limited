package com.github.dex.claudecode.advancements;

import com.github.dex.claudecode.ClaudeCodeMod;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.stat.StatFormatter;
import net.minecraft.stat.Stats;
import net.minecraft.util.Identifier;

public final class ClaudeStats {
    public static final Identifier TOKENS_SPENT = ClaudeCodeMod.id("tokens_spent");

    private ClaudeStats() {
    }

    public static void register() {
        Registry.register(Registries.CUSTOM_STAT, TOKENS_SPENT, TOKENS_SPENT);
        Stats.CUSTOM.getOrCreateStat(TOKENS_SPENT, StatFormatter.DEFAULT);
    }
}
