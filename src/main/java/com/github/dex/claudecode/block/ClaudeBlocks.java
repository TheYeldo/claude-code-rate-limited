package com.github.dex.claudecode.block;

import com.github.dex.claudecode.ClaudeCodeMod;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;

public final class ClaudeBlocks {
    public static final ClaudeTerminalBlock CLAUDE_TERMINAL = registerBlock("claude_terminal",
            new ClaudeTerminalBlock(AbstractBlock.Settings.create()
                    .strength(5.0F, 1200.0F)
                    .requiresTool()
                    .sounds(BlockSoundGroup.METAL)
                    .luminance(state -> 6)
                    .nonOpaque()));

    public static final BlockItem CLAUDE_TERMINAL_ITEM = registerBlockItem("claude_terminal", CLAUDE_TERMINAL);

    private ClaudeBlocks() {
    }

    public static void register() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FUNCTIONAL)
                .register(entries -> entries.add(CLAUDE_TERMINAL_ITEM));
    }

    private static <T extends Block> T registerBlock(String path, T block) {
        return Registry.register(Registries.BLOCK, ClaudeCodeMod.id(path), block);
    }

    private static BlockItem registerBlockItem(String path, Block block) {
        return Registry.register(Registries.ITEM, ClaudeCodeMod.id(path), new BlockItem(block, new Item.Settings()));
    }
}
