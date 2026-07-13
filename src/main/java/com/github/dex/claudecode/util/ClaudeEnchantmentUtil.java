package com.github.dex.claudecode.util;

import com.github.dex.claudecode.enchantments.ClaudeEnchantments;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;

public final class ClaudeEnchantmentUtil {
    private ClaudeEnchantmentUtil() {
    }

    public static int getClaudeLevel(ItemStack stack) {
        return Math.max(getAppliedClaudeLevel(stack), getStoredClaudeLevel(stack));
    }

    public static int getAppliedClaudeLevel(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return 0;
        }

        return getLevel(EnchantmentHelper.getEnchantments(stack));
    }

    public static int getStoredClaudeLevel(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return 0;
        }

        return getLevel(stack.getOrDefault(DataComponentTypes.STORED_ENCHANTMENTS, ItemEnchantmentsComponent.DEFAULT));
    }

    public static boolean hasAppliedClaudeCode(ItemStack stack) {
        return getAppliedClaudeLevel(stack) > 0;
    }

    public static boolean hasClaudeCode(ItemStack stack) {
        return getClaudeLevel(stack) > 0;
    }

    private static int getLevel(ItemEnchantmentsComponent enchantments) {
        for (Object2IntMap.Entry<RegistryEntry<Enchantment>> entry : enchantments.getEnchantmentEntries()) {
            if (entry.getKey().matchesKey(ClaudeEnchantments.CLAUDE_CODE)) {
                return entry.getIntValue();
            }
        }

        return 0;
    }
}
