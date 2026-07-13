package com.github.dex.claudecode.events;

import com.github.dex.claudecode.config.ClaudeCodeConfig;
import com.github.dex.claudecode.tokens.ClaudeTokenManager;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

public final class ClaudeCombatEvents {
    private ClaudeCombatEvents() {
    }

    public static void register() {
        AttackEntityCallback.EVENT.register(ClaudeCombatEvents::onAttackEntity);
        ServerLivingEntityEvents.ALLOW_DAMAGE.register(ClaudeCombatEvents::allowDamage);
        ServerLivingEntityEvents.AFTER_DAMAGE.register(ClaudeCombatEvents::afterDamage);
        ServerTickEvents.END_SERVER_TICK.register(server -> server.getPlayerManager()
                .getPlayerList()
                .forEach(ClaudeTokenManager::maintainInventory));
    }

    private static ActionResult onAttackEntity(PlayerEntity player, World world, Hand hand, Entity entity, net.minecraft.util.hit.EntityHitResult hitResult) {
        if (world.isClient() || hand != Hand.MAIN_HAND || !(player instanceof ServerPlayerEntity serverPlayer)) {
            return ActionResult.PASS;
        }

        if (!(entity instanceof LivingEntity)) {
            return ActionResult.PASS;
        }

        if (ClaudeTokenManager.isBlocked(player.getMainHandStack(), world.getTime())) {
            ClaudeTokenManager.sendBlockedMessage(serverPlayer, ClaudeTokenManager.BlockedAction.WEAPON);
            return ActionResult.FAIL;
        }

        int cost = isCriticalHit(player, entity)
                ? ClaudeCodeConfig.CRITICAL_ATTACK_COST
                : ClaudeCodeConfig.NORMAL_ATTACK_COST;
        ClaudeTokenManager.consume(serverPlayer, player.getMainHandStack(), cost, world.getTime());
        return ActionResult.PASS;
    }

    private static boolean allowDamage(LivingEntity entity, net.minecraft.entity.damage.DamageSource source, float amount) {
        if (entity instanceof ServerPlayerEntity player) {
            ClaudeTokenManager.maintainInventory(player);
        }
        return true;
    }

    private static void afterDamage(LivingEntity entity, net.minecraft.entity.damage.DamageSource source, float baseDamageTaken, float damageTaken, boolean blocked) {
        if (blocked || damageTaken <= 0.0F || !(entity instanceof ServerPlayerEntity player)) {
            return;
        }

        ClaudeTokenManager.consumeArmorDamage(player, source, damageTaken);
    }

    private static boolean isCriticalHit(PlayerEntity player, Entity target) {
        return target instanceof LivingEntity
                && player.getAttackCooldownProgress(0.5F) > 0.9F
                && player.fallDistance > 0.0F
                && !player.isOnGround()
                && !player.isClimbing()
                && !player.isTouchingWater()
                && !player.hasStatusEffect(StatusEffects.BLINDNESS)
                && !player.hasVehicle()
                && !player.isSprinting();
    }
}
