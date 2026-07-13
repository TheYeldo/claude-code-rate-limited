package com.github.dex.claudecode.client;

import com.github.dex.claudecode.components.ClaudeTokensComponent;
import com.github.dex.claudecode.tokens.ClaudeTokenManager;
import com.github.dex.claudecode.util.ClaudeEnchantmentUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

public final class ClaudeTooltip {
    private ClaudeTooltip() {
    }

    public static void append(ItemStack stack, List<Text> lines) {
        int level = ClaudeEnchantmentUtil.getClaudeLevel(stack);
        ClaudeTokensComponent state = ClaudeTokenManager.getView(stack);
        if (level <= 0 || state == null) {
            return;
        }

        int limitPercent = state.maxTokens() <= 0
                ? 0
                : Math.round(state.tokens() * 100.0F / state.maxTokens());

        lines.add(Text.translatable("tooltip.claudecode.level." + Math.min(level, 3))
                .formatted(Formatting.AQUA));
        lines.add(Text.translatable("tooltip.claudecode.tokens")
                .formatted(Formatting.GRAY));
        lines.add(Text.translatable("tooltip.claudecode.tokens.value", state.tokens(), state.maxTokens())
                .formatted(Formatting.WHITE));
        lines.add(Text.translatable("tooltip.claudecode.limit")
                .formatted(Formatting.GRAY));
        lines.add(Text.translatable("tooltip.claudecode.limit.value", limitPercent)
                .formatted(Formatting.WHITE));
        lines.add(Text.translatable("tooltip.claudecode.status")
                .formatted(Formatting.GRAY));
        lines.add(Text.translatable(state.rateLimited()
                        ? "tooltip.claudecode.status.rate_limited"
                        : "tooltip.claudecode.status.active")
                .formatted(state.rateLimited() ? Formatting.RED : Formatting.GREEN));
        if (state.rateLimited()) {
            lines.add(Text.translatable("tooltip.claudecode.recovery_in_progress")
                    .formatted(Formatting.YELLOW));
            lines.add(Text.translatable("tooltip.claudecode.available_after_10")
                    .formatted(Formatting.DARK_GRAY));
        } else if (state.tokens() < state.maxTokens()) {
            lines.add(Text.translatable("tooltip.claudecode.recovery_in_progress")
                    .formatted(Formatting.YELLOW));
        }
    }
}
