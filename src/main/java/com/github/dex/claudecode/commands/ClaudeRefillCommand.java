package com.github.dex.claudecode.commands;

import com.github.dex.claudecode.tokens.ClaudeTokenManager;
import com.github.dex.claudecode.util.ClaudeEnchantmentUtil;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.item.ItemStack;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import static net.minecraft.server.command.CommandManager.literal;

public final class ClaudeRefillCommand {
    private ClaudeRefillCommand() {
    }

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> register(dispatcher));
    }

    private static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(literal("claude_refill")
                .executes(context -> refillHand(context.getSource()))
                .then(literal("all")
                        .executes(context -> refillAll(context.getSource()))));
    }

    private static int refillHand(ServerCommandSource source) throws CommandSyntaxException {
        ServerPlayerEntity player = source.getPlayerOrThrow();
        ItemStack stack = player.getMainHandStack();
        if (!ClaudeTokenManager.refill(stack)) {
            source.sendError(Text.translatable("commands.claudecode.refill.hand.empty"));
            return 0;
        }

        source.sendFeedback(() -> Text.translatable("commands.claudecode.refill.hand.success"), false);
        return 1;
    }

    private static int refillAll(ServerCommandSource source) throws CommandSyntaxException {
        ServerPlayerEntity player = source.getPlayerOrThrow();
        int refilled = 0;

        for (int i = 0; i < player.getInventory().size(); i++) {
            ItemStack stack = player.getInventory().getStack(i);
            if (ClaudeEnchantmentUtil.hasClaudeCode(stack) && ClaudeTokenManager.refill(stack)) {
                refilled++;
            }
        }

        if (refilled == 0) {
            source.sendError(Text.translatable("commands.claudecode.refill.all.empty"));
            return 0;
        }

        int count = refilled;
        source.sendFeedback(() -> Text.translatable("commands.claudecode.refill.all.success", count), false);
        return refilled;
    }
}
