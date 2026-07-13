package com.github.dex.claudecode.screenhandler;

import com.github.dex.claudecode.ClaudeCodeMod;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.resource.featuretoggle.FeatureFlags;
import net.minecraft.screen.ScreenHandlerType;

public final class ClaudeScreenHandlers {
    public static final ScreenHandlerType<ClaudeTerminalScreenHandler> CLAUDE_TERMINAL =
            Registry.register(Registries.SCREEN_HANDLER, ClaudeCodeMod.id("claude_terminal"),
                    new ScreenHandlerType<>(ClaudeTerminalScreenHandler::new, FeatureFlags.VANILLA_FEATURES));

    private ClaudeScreenHandlers() {
    }

    public static void register() {
    }
}
