package com.github.dex.claudecode.blockentity;

import com.github.dex.claudecode.ClaudeCodeMod;
import com.github.dex.claudecode.block.ClaudeBlocks;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public final class ClaudeBlockEntities {
    public static final BlockEntityType<ClaudeTerminalBlockEntity> CLAUDE_TERMINAL =
            Registry.register(Registries.BLOCK_ENTITY_TYPE, ClaudeCodeMod.id("claude_terminal"),
                    FabricBlockEntityTypeBuilder.create(ClaudeTerminalBlockEntity::new, ClaudeBlocks.CLAUDE_TERMINAL).build());

    private ClaudeBlockEntities() {
    }

    public static void register() {
    }
}
