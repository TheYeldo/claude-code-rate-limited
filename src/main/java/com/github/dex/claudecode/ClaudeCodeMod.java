package com.github.dex.claudecode;

import com.github.dex.claudecode.advancements.ClaudeAdvancementTriggers;
import com.github.dex.claudecode.block.ClaudeBlocks;
import com.github.dex.claudecode.blockentity.ClaudeBlockEntities;
import com.github.dex.claudecode.commands.ClaudeRefillCommand;
import com.github.dex.claudecode.components.ClaudeComponents;
import com.github.dex.claudecode.events.ClaudeActionEvents;
import com.github.dex.claudecode.enchantments.ClaudeEnchantments;
import com.github.dex.claudecode.events.ClaudeCombatEvents;
import com.github.dex.claudecode.events.ClaudeLootEvents;
import com.github.dex.claudecode.network.ClaudeTerminalNetworking;
import com.github.dex.claudecode.screenhandler.ClaudeScreenHandlers;
import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;

public final class ClaudeCodeMod implements ModInitializer {
    public static final String MOD_ID = "claudecode";

    @Override
    public void onInitialize() {
        ClaudeAdvancementTriggers.register();
        ClaudeComponents.register();
        ClaudeEnchantments.initialize();
        ClaudeBlocks.register();
        ClaudeBlockEntities.register();
        ClaudeScreenHandlers.register();
        ClaudeTerminalNetworking.registerServer();
        ClaudeRefillCommand.register();
        ClaudeActionEvents.register();
        ClaudeCombatEvents.register();
        ClaudeLootEvents.register();
    }

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }
}
