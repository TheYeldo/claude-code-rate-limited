package com.github.dex.claudecode.tokens;

import com.github.dex.claudecode.advancements.ClaudeAdvancementTracker;
import com.github.dex.claudecode.advancements.ClaudeAdvancementTriggers;
import com.github.dex.claudecode.components.ClaudeComponents;
import com.github.dex.claudecode.components.ClaudeTokensComponent;
import com.github.dex.claudecode.config.ClaudeCodeConfig;
import com.github.dex.claudecode.util.ClaudeEnchantmentUtil;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.UnbreakableComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class ClaudeTokenManager {
    public enum BlockedAction {
        WEAPON("message.claudecode.blocked.weapon"),
        TOOL("message.claudecode.blocked.tool"),
        ARMOR("message.claudecode.blocked.armor"),
        ITEM("message.claudecode.blocked.item");

        private final String translationKey;

        BlockedAction(String translationKey) {
            this.translationKey = translationKey;
        }
    }

    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.FEET,
            EquipmentSlot.LEGS,
            EquipmentSlot.CHEST,
            EquipmentSlot.HEAD
    };

    private ClaudeTokenManager() {
    }

    public static ClaudeTokensComponent getView(ItemStack stack) {
        int level = ClaudeEnchantmentUtil.getAppliedClaudeLevel(stack);
        if (level <= 0) {
            return null;
        }

        int maxTokens = ClaudeCodeConfig.maxTokensForLevel(level);
        ClaudeTokensComponent component = stack.get(ClaudeComponents.TOKENS);
        if (component == null) {
            return ClaudeTokensComponent.full(maxTokens);
        }

        return normalized(component, level, maxTokens);
    }

    public static ClaudeTokensComponent ensureState(ItemStack stack) {
        return ensureState(stack, -1L);
    }

    public static ClaudeTokensComponent ensureState(ItemStack stack, long worldTime) {
        int level = ClaudeEnchantmentUtil.getAppliedClaudeLevel(stack);
        if (level <= 0) {
            cleanupUnenchanted(stack);
            return null;
        }

        int maxTokens = ClaudeCodeConfig.maxTokensForLevel(level);
        ClaudeTokensComponent component = stack.get(ClaudeComponents.TOKENS);
        if (component == null) {
            component = ClaudeTokensComponent.full(maxTokens);
            stack.set(ClaudeComponents.TOKENS, component);
        } else {
            ClaudeTokensComponent normalized = applyRecovery(normalized(component, level, maxTokens), level, worldTime);
            if (!normalized.equals(component)) {
                component = normalized;
                stack.set(ClaudeComponents.TOKENS, component);
            }
        }

        return syncDurabilityProtection(stack, component);
    }

    public static boolean refill(ItemStack stack) {
        int level = ClaudeEnchantmentUtil.getAppliedClaudeLevel(stack);
        if (level <= 0) {
            return false;
        }

        ClaudeTokensComponent previous = stack.get(ClaudeComponents.TOKENS);
        boolean durabilityProtected = previous != null && previous.durabilityProtected();
        ClaudeTokensComponent component = new ClaudeTokensComponent(
                ClaudeCodeConfig.maxTokensForLevel(level),
                ClaudeCodeConfig.maxTokensForLevel(level),
                false,
                durabilityProtected,
                -1L,
                -1L
        );
        stack.set(ClaudeComponents.TOKENS, component);
        syncDurabilityProtection(stack, component);
        return true;
    }

    public static boolean consume(ServerPlayerEntity player, ItemStack stack, int cost) {
        return consume(player, stack, cost, player.getWorld().getTime());
    }

    public static boolean consume(ServerPlayerEntity player, ItemStack stack, int cost, long worldTime) {
        if (cost <= 0) {
            return false;
        }

        ClaudeTokensComponent current = ensureState(stack, worldTime);
        if (current == null) {
            return false;
        }

        if (current.rateLimited()) {
            return false;
        }

        int level = ClaudeEnchantmentUtil.getAppliedClaudeLevel(stack);
        int remaining = Math.max(0, current.tokens() - cost);
        int spent = current.tokens() - remaining;
        boolean becameRateLimited = remaining <= 0;
        int warningThreshold = ClaudeCodeConfig.activationThresholdForLevel(level);
        boolean crossedWarningThreshold = current.tokens() > warningThreshold
                && remaining <= warningThreshold
                && remaining > 0;
        ClaudeTokensComponent next = current.withTokens(remaining).withRateLimited(becameRateLimited);
        if (becameRateLimited) {
            long interval = ClaudeCodeConfig.recoveryTicksPerToken(level);
            next = next.withRecovery(worldTime, worldTime + ClaudeCodeConfig.RECOVERY_DELAY_TICKS + interval);
        } else if (remaining < current.maxTokens() && next.nextRecoveryAt() < 0L) {
            next = next.withRecovery(-1L, worldTime + ClaudeCodeConfig.recoveryTicksPerToken(level));
        }
        stack.set(ClaudeComponents.TOKENS, next);
        syncDurabilityProtection(stack, next);
        ClaudeAdvancementTracker.recordTokensSpent(player, spent);

        if (becameRateLimited) {
            ClaudeAdvancementTriggers.RATE_LIMITED.trigger(player);
            applyRateLimit(player);
            return true;
        }
        if (crossedWarningThreshold) {
            sendLowTokenWarning(player, remaining, current.maxTokens());
        }

        return false;
    }

    public static void consumeArmorDamage(ServerPlayerEntity player, DamageSource source, float damageTaken) {
        int cost = armorCost(source, damageTaken);
        long worldTime = player.getWorld().getTime();
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            consume(player, player.getEquippedStack(slot), cost, worldTime);
        }
    }

    public static void maintainInventory(ServerPlayerEntity player) {
        long worldTime = player.getWorld().getTime();
        for (int i = 0; i < player.getInventory().size(); i++) {
            ItemStack stack = player.getInventory().getStack(i);
            ClaudeAdvancementTracker.checkInventory(player, stack);
            if (ClaudeEnchantmentUtil.hasAppliedClaudeCode(stack)) {
                ensureState(stack, worldTime);
            } else {
                cleanupUnenchanted(stack);
            }
        }

        if (player.isUsingItem() && isBlocked(player.getActiveItem(), worldTime)) {
            player.clearActiveItem();
        }
    }

    public static boolean isBlocked(ItemStack stack, long worldTime) {
        ClaudeTokensComponent component = ensureState(stack, worldTime);
        return component != null && component.rateLimited();
    }

    public static boolean isBlockedView(ItemStack stack) {
        ClaudeTokensComponent component = getView(stack);
        return component != null && component.rateLimited();
    }

    public static void sendBlockedMessage(ServerPlayerEntity player, BlockedAction action) {
        MutableText message = Text.empty()
                .append(Text.translatable(action.translationKey))
                .append(Text.literal(" "))
                .append(Text.translatable("message.claudecode.usage_limit_reached"))
                .append(Text.literal(" "))
                .append(Text.translatable("message.claudecode.available_after_10"));
        player.sendMessage(message.formatted(Formatting.RED), true);
    }

    private static int armorCost(DamageSource source, float damageTaken) {
        if (source.isIn(DamageTypeTags.IS_EXPLOSION)) {
            return ClaudeCodeConfig.ARMOR_EXPLOSION_DAMAGE_COST;
        }

        return damageTaken >= ClaudeCodeConfig.MEDIUM_DAMAGE_THRESHOLD
                ? ClaudeCodeConfig.ARMOR_MEDIUM_DAMAGE_COST
                : ClaudeCodeConfig.ARMOR_WEAK_DAMAGE_COST;
    }

    private static ClaudeTokensComponent normalized(ClaudeTokensComponent component, int level, int maxTokens) {
        int tokens = Math.max(0, Math.min(maxTokens, component.tokens()));
        boolean rateLimited = component.rateLimited();
        if (tokens <= 0) {
            rateLimited = true;
        } else if (tokens >= ClaudeCodeConfig.activationThresholdForLevel(level)) {
            rateLimited = false;
        }
        return new ClaudeTokensComponent(
                tokens,
                maxTokens,
                rateLimited,
                component.durabilityProtected(),
                component.depletedAt(),
                component.nextRecoveryAt()
        );
    }

    private static ClaudeTokensComponent applyRecovery(ClaudeTokensComponent component, int level, long worldTime) {
        if (worldTime < 0L || component.tokens() >= component.maxTokens()) {
            return component.tokens() >= component.maxTokens()
                    ? new ClaudeTokensComponent(component.maxTokens(), component.maxTokens(), false, component.durabilityProtected(), -1L, -1L)
                    : component;
        }

        long interval = ClaudeCodeConfig.recoveryTicksPerToken(level);
        long depletedAt = component.depletedAt();
        long nextRecoveryAt = component.nextRecoveryAt();

        if (component.tokens() <= 0 && nextRecoveryAt < 0L) {
            depletedAt = worldTime;
            nextRecoveryAt = worldTime + ClaudeCodeConfig.RECOVERY_DELAY_TICKS + interval;
        } else if (component.tokens() > 0 && nextRecoveryAt < 0L) {
            nextRecoveryAt = worldTime + interval;
        }

        int tokens = component.tokens();
        if (nextRecoveryAt >= 0L && worldTime >= nextRecoveryAt) {
            long recovered = 1L + ((worldTime - nextRecoveryAt) / interval);
            tokens = (int) Math.min(component.maxTokens(), tokens + recovered);
            nextRecoveryAt = tokens >= component.maxTokens()
                    ? -1L
                    : nextRecoveryAt + recovered * interval;
            if (tokens > 0) {
                depletedAt = -1L;
            }
        }

        boolean rateLimited = tokens <= 0 || component.rateLimited();
        if (tokens >= ClaudeCodeConfig.activationThresholdForLevel(level)) {
            rateLimited = false;
        }
        if (tokens >= component.maxTokens()) {
            depletedAt = -1L;
            nextRecoveryAt = -1L;
        }

        return new ClaudeTokensComponent(
                tokens,
                component.maxTokens(),
                rateLimited,
                component.durabilityProtected(),
                depletedAt,
                nextRecoveryAt
        );
    }

    private static ClaudeTokensComponent syncDurabilityProtection(ItemStack stack, ClaudeTokensComponent component) {
        boolean active = component.tokens() > 0 && !component.rateLimited();
        if (!stack.isDamageable()) {
            return component;
        }

        if (active) {
            if (!stack.contains(DataComponentTypes.UNBREAKABLE) || component.durabilityProtected()) {
                stack.set(DataComponentTypes.UNBREAKABLE, new UnbreakableComponent(false));
                ClaudeTokensComponent next = component.withDurabilityProtected(true);
                stack.set(ClaudeComponents.TOKENS, next);
                return next;
            }
            return component;
        }

        if (component.durabilityProtected()) {
            stack.remove(DataComponentTypes.UNBREAKABLE);
            ClaudeTokensComponent next = component.withDurabilityProtected(false);
            stack.set(ClaudeComponents.TOKENS, next);
            return next;
        }

        return component;
    }

    private static void cleanupUnenchanted(ItemStack stack) {
        ClaudeTokensComponent component = stack.get(ClaudeComponents.TOKENS);
        if (component == null) {
            return;
        }

        if (component.durabilityProtected()) {
            stack.remove(DataComponentTypes.UNBREAKABLE);
        }
        stack.remove(ClaudeComponents.TOKENS);
    }

    private static void applyRateLimit(ServerPlayerEntity player) {
        player.sendMessage(Text.translatable("message.claudecode.rate_limit")
                .formatted(Formatting.RED, Formatting.BOLD), true);
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, ClaudeCodeConfig.WEAKNESS_TICKS, 0));
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, ClaudeCodeConfig.DARKNESS_TICKS, 0));
        player.setHealth(Math.max(
                ClaudeCodeConfig.MIN_RATE_LIMIT_HEALTH,
                player.getHealth() - ClaudeCodeConfig.RATE_LIMIT_HEALTH_DAMAGE
        ));
    }

    private static void sendLowTokenWarning(ServerPlayerEntity player, int tokens, int maxTokens) {
        int percent = maxTokens <= 0 ? 0 : Math.max(0, (tokens * 100) / maxTokens);
        player.sendMessage(Text.translatable("message.claudecode.limit_warning", tokens, maxTokens, percent)
                .formatted(Formatting.GOLD), true);
    }
}
