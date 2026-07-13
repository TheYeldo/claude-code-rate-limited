package com.github.dex.claudecode.util;

import com.github.dex.claudecode.tokens.ClaudeTokenManager;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.BowItem;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.ItemTags;

public final class ClaudeItemClassifier {
    private ClaudeItemClassifier() {
    }

    public static ClaudeTokenManager.BlockedAction classifyBlockedAction(ItemStack stack) {
        if (isArmor(stack)) {
            return ClaudeTokenManager.BlockedAction.ARMOR;
        }
        if (isTool(stack)) {
            return ClaudeTokenManager.BlockedAction.TOOL;
        }
        if (isWeapon(stack)) {
            return ClaudeTokenManager.BlockedAction.WEAPON;
        }
        return ClaudeTokenManager.BlockedAction.ITEM;
    }

    public static boolean isArmor(ItemStack stack) {
        return stack.getItem() instanceof ArmorItem || stack.isIn(ItemTags.ARMOR_ENCHANTABLE);
    }

    public static boolean isTool(ItemStack stack) {
        return stack.isIn(ItemTags.AXES)
                || stack.isIn(ItemTags.PICKAXES)
                || stack.isIn(ItemTags.SHOVELS)
                || stack.isIn(ItemTags.HOES);
    }

    public static boolean isWeapon(ItemStack stack) {
        return stack.isIn(ItemTags.SWORDS)
                || stack.isIn(ItemTags.AXES)
                || stack.getItem() instanceof BowItem
                || stack.getItem() instanceof CrossbowItem
                || stack.isOf(Items.SHIELD);
    }
}
