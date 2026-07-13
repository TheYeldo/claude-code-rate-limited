package com.github.dex.claudecode.advancements;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.advancement.criterion.AbstractCriterion;
import net.minecraft.predicate.NumberRange;
import net.minecraft.predicate.entity.EntityPredicate;
import net.minecraft.predicate.entity.LootContextPredicate;
import net.minecraft.server.network.ServerPlayerEntity;

public final class ClaudeTokensSpentCriterion extends AbstractCriterion<ClaudeTokensSpentCriterion.Conditions> {
    @Override
    public Codec<Conditions> getConditionsCodec() {
        return Conditions.CODEC;
    }

    public void trigger(ServerPlayerEntity player, int totalTokensSpent) {
        trigger(player, conditions -> conditions.total().test(totalTokensSpent));
        ClaudeAdvancementTracker.tryGrantMaster(player);
    }

    public record Conditions(Optional<LootContextPredicate> player, NumberRange.IntRange total)
            implements AbstractCriterion.Conditions {
        public static final Codec<Conditions> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                EntityPredicate.LOOT_CONTEXT_PREDICATE_CODEC.optionalFieldOf("player").forGetter(Conditions::player),
                NumberRange.IntRange.CODEC.optionalFieldOf("total", NumberRange.IntRange.ANY).forGetter(Conditions::total)
        ).apply(instance, Conditions::new));
    }
}
