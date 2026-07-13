package com.github.dex.claudecode.advancements;

import com.github.dex.claudecode.ClaudeCodeMod;
import com.github.dex.claudecode.util.ClaudeEnchantmentUtil;
import java.util.List;
import net.minecraft.advancement.AdvancementEntry;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.stat.Stats;
import net.minecraft.util.Identifier;

public final class ClaudeAdvancementTracker {
    private static final Identifier MASTER_ID = ClaudeCodeMod.id("master_of_claude");
    private static final List<Identifier> REQUIRED_FOR_MASTER = List.of(
            ClaudeCodeMod.id("root"),
            ClaudeCodeMod.id("first_prompt"),
            ClaudeCodeMod.id("professional_user"),
            ClaudeCodeMod.id("maximum_plan"),
            ClaudeCodeMod.id("rate_limited"),
            ClaudeCodeMod.id("recovery_complete"),
            ClaudeCodeMod.id("extended_thinking"),
            ClaudeCodeMod.id("token_economy")
    );

    private ClaudeAdvancementTracker() {
    }

    public static void checkInventory(ServerPlayerEntity player, ItemStack stack) {
        if (!isClaudeBook(stack)) {
            return;
        }

        int level = ClaudeEnchantmentUtil.getClaudeLevel(stack);
        if (level > 0) {
            ClaudeAdvancementTriggers.CLAUDE_BOOK_OBTAINED.trigger(player, level);
        }
    }

    public static void recordTokensSpent(ServerPlayerEntity player, int amount) {
        if (amount <= 0) {
            return;
        }

        player.increaseStat(Stats.CUSTOM.getOrCreateStat(ClaudeStats.TOKENS_SPENT), amount);
        int total = player.getStatHandler().getStat(Stats.CUSTOM, ClaudeStats.TOKENS_SPENT);
        ClaudeAdvancementTriggers.TOKENS_SPENT.trigger(player, total);
    }

    public static void tryGrantMaster(ServerPlayerEntity player) {
        AdvancementEntry master = player.server.getAdvancementLoader().get(MASTER_ID);
        if (master == null || player.getAdvancementTracker().getProgress(master).isDone()) {
            return;
        }

        for (Identifier id : REQUIRED_FOR_MASTER) {
            AdvancementEntry entry = player.server.getAdvancementLoader().get(id);
            if (entry == null || !player.getAdvancementTracker().getProgress(entry).isDone()) {
                return;
            }
        }

        ClaudeAdvancementTriggers.MASTER.trigger(player);
    }

    private static boolean isClaudeBook(ItemStack stack) {
        return stack.isOf(Items.BOOK) || stack.isOf(Items.ENCHANTED_BOOK);
    }
}
