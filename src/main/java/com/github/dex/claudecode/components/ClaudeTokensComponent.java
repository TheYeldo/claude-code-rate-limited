package com.github.dex.claudecode.components;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;

public record ClaudeTokensComponent(
        int tokens,
        int maxTokens,
        boolean rateLimited,
        boolean durabilityProtected,
        long depletedAt,
        long nextRecoveryAt
) {
    public static final Codec<ClaudeTokensComponent> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("tokens").forGetter(ClaudeTokensComponent::tokens),
            Codec.INT.fieldOf("max_tokens").forGetter(ClaudeTokensComponent::maxTokens),
            Codec.BOOL.fieldOf("rate_limited").forGetter(ClaudeTokensComponent::rateLimited),
            Codec.BOOL.fieldOf("durability_protected").forGetter(ClaudeTokensComponent::durabilityProtected),
            Codec.LONG.optionalFieldOf("depleted_at", -1L).forGetter(ClaudeTokensComponent::depletedAt),
            Codec.LONG.optionalFieldOf("next_recovery_at", -1L).forGetter(ClaudeTokensComponent::nextRecoveryAt)
    ).apply(instance, ClaudeTokensComponent::new));

    public static final PacketCodec<RegistryByteBuf, ClaudeTokensComponent> PACKET_CODEC = PacketCodec.tuple(
            PacketCodecs.VAR_INT, ClaudeTokensComponent::tokens,
            PacketCodecs.VAR_INT, ClaudeTokensComponent::maxTokens,
            PacketCodecs.BOOL, ClaudeTokensComponent::rateLimited,
            PacketCodecs.BOOL, ClaudeTokensComponent::durabilityProtected,
            PacketCodecs.VAR_LONG, ClaudeTokensComponent::depletedAt,
            PacketCodecs.VAR_LONG, ClaudeTokensComponent::nextRecoveryAt,
            ClaudeTokensComponent::new
    );

    public static ClaudeTokensComponent full(int maxTokens) {
        return new ClaudeTokensComponent(maxTokens, maxTokens, false, false, -1L, -1L);
    }

    public ClaudeTokensComponent withTokens(int value) {
        return new ClaudeTokensComponent(value, maxTokens, rateLimited, durabilityProtected, depletedAt, nextRecoveryAt);
    }

    public ClaudeTokensComponent withRateLimited(boolean value) {
        return new ClaudeTokensComponent(tokens, maxTokens, value, durabilityProtected, depletedAt, nextRecoveryAt);
    }

    public ClaudeTokensComponent withDurabilityProtected(boolean value) {
        return new ClaudeTokensComponent(tokens, maxTokens, rateLimited, value, depletedAt, nextRecoveryAt);
    }

    public ClaudeTokensComponent withMaxTokens(int value) {
        return new ClaudeTokensComponent(Math.min(tokens, value), value, rateLimited, durabilityProtected, depletedAt, nextRecoveryAt);
    }

    public ClaudeTokensComponent withRecovery(long depletedAt, long nextRecoveryAt) {
        return new ClaudeTokensComponent(tokens, maxTokens, rateLimited, durabilityProtected, depletedAt, nextRecoveryAt);
    }
}
