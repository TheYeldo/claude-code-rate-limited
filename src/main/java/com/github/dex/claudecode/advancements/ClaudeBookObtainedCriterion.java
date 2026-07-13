package com.github.dex.claudecode.advancements;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.advancement.criterion.AbstractCriterion;
import net.minecraft.predicate.entity.EntityPredicate;
import net.minecraft.predicate.entity.LootContextPredicate;
import net.minecraft.server.network.ServerPlayerEntity;

public final class ClaudeBookObtainedCriterion extends AbstractCriterion<ClaudeBookObtainedCriterion.Conditions> {
    @Override
    public Codec<Conditions> getConditionsCodec() {
        return Conditions.CODEC;
    }

    public void trigger(ServerPlayerEntity player, int level) {
        trigger(player, conditions -> level >= conditions.minLevel());
        ClaudeAdvancementTracker.tryGrantMaster(player);
    }

    public record Conditions(Optional<LootContextPredicate> player, int minLevel) implements AbstractCriterion.Conditions {
        public static final Codec<Conditions> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                EntityPredicate.LOOT_CONTEXT_PREDICATE_CODEC.optionalFieldOf("player").forGetter(Conditions::player),
                Codec.INT.optionalFieldOf("min_level", 1).forGetter(Conditions::minLevel)
        ).apply(instance, Conditions::new));
    }
}
