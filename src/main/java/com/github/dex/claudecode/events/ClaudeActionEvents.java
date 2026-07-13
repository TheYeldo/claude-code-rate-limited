package com.github.dex.claudecode.events;

import com.github.dex.claudecode.tokens.ClaudeTokenManager;
import com.github.dex.claudecode.util.ClaudeItemClassifier;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public final class ClaudeActionEvents {
    private ClaudeActionEvents() {
    }

    public static void register() {
        AttackBlockCallback.EVENT.register((player, world, hand, pos, direction) -> {
            if (hand != Hand.MAIN_HAND) {
                return ActionResult.PASS;
            }
            return failIfBlocked(player, world, player.getStackInHand(hand), ClaudeTokenManager.BlockedAction.TOOL);
        });

        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, blockEntity) ->
                failIfBlocked(player, world, player.getMainHandStack(), ClaudeTokenManager.BlockedAction.TOOL) != ActionResult.FAIL);

        UseItemCallback.EVENT.register((player, world, hand) -> {
            ItemStack stack = player.getStackInHand(hand);
            ActionResult result = failIfBlocked(player, world, stack, ClaudeItemClassifier.classifyBlockedAction(stack));
            return result == ActionResult.FAIL ? TypedActionResult.fail(stack) : TypedActionResult.pass(stack);
        });

        UseBlockCallback.EVENT.register((player, world, hand, hitResult) ->
                failIfBlocked(player, world, player.getStackInHand(hand), ClaudeItemClassifier.classifyBlockedAction(player.getStackInHand(hand))));

        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) ->
                failIfBlocked(player, world, player.getStackInHand(hand), ClaudeItemClassifier.classifyBlockedAction(player.getStackInHand(hand))));
    }

    private static ActionResult failIfBlocked(PlayerEntity player, World world, ItemStack stack, ClaudeTokenManager.BlockedAction action) {
        boolean blocked = world.isClient()
                ? ClaudeTokenManager.isBlockedView(stack)
                : player instanceof ServerPlayerEntity serverPlayer && ClaudeTokenManager.isBlocked(stack, world.getTime());

        if (!blocked) {
            return ActionResult.PASS;
        }

        if (!world.isClient() && player instanceof ServerPlayerEntity serverPlayer) {
            ClaudeTokenManager.sendBlockedMessage(serverPlayer, action);
        }

        return ActionResult.FAIL;
    }
}
