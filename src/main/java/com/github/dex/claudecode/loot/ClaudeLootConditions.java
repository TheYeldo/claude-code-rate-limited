package com.github.dex.claudecode.loot;

import com.github.dex.claudecode.ClaudeCodeMod;
import net.minecraft.loot.condition.LootConditionType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public final class ClaudeLootConditions {
    public static final LootConditionType END_SHIP_ELYTRA_NEARBY = Registry.register(
            Registries.LOOT_CONDITION_TYPE,
            ClaudeCodeMod.id("end_ship_elytra_nearby"),
            new LootConditionType(EndShipElytraNearbyLootCondition.CODEC)
    );

    private ClaudeLootConditions() {
    }

    public static void register() {
    }
}
