package com.github.dex.claudecode.enchantments;

import com.github.dex.claudecode.ClaudeCodeMod;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;

public final class ClaudeEnchantments {
    public static final RegistryKey<Enchantment> CLAUDE_CODE =
            RegistryKey.of(RegistryKeys.ENCHANTMENT, ClaudeCodeMod.id("claude_code"));

    private ClaudeEnchantments() {
    }

    public static void initialize() {
        // The enchantment itself is data-driven in data/claudecode/enchantment/claude_code.json.
    }
}
