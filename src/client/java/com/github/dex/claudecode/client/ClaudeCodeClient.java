package com.github.dex.claudecode.client;

import com.github.dex.claudecode.screen.ClaudeTerminalScreen;
import com.github.dex.claudecode.screenhandler.ClaudeScreenHandlers;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.client.gui.screen.ingame.HandledScreens;

public final class ClaudeCodeClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> ClaudeTooltip.append(stack, lines));
        HandledScreens.register(ClaudeScreenHandlers.CLAUDE_TERMINAL, ClaudeTerminalScreen::new);
    }
}
