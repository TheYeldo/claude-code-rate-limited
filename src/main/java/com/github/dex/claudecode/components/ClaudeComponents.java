package com.github.dex.claudecode.components;

import com.github.dex.claudecode.ClaudeCodeMod;
import net.minecraft.component.ComponentType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public final class ClaudeComponents {
    public static final ComponentType<ClaudeTokensComponent> TOKENS = Registry.register(
            Registries.DATA_COMPONENT_TYPE,
            ClaudeCodeMod.id("tokens"),
            ComponentType.<ClaudeTokensComponent>builder()
                    .codec(ClaudeTokensComponent.CODEC)
                    .packetCodec(ClaudeTokensComponent.PACKET_CODEC)
                    .build()
    );

    private ClaudeComponents() {
    }

    public static void register() {
    }
}
