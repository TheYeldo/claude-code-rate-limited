package com.github.dex.claudecode.events;

import com.github.dex.claudecode.enchantments.ClaudeEnchantments;
import com.github.dex.claudecode.loot.ClaudeLootConditions;
import com.github.dex.claudecode.loot.EndShipElytraNearbyLootCondition;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.Items;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.LootTables;
import net.minecraft.loot.condition.RandomChanceLootCondition;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.loot.function.SetEnchantmentsLootFunction;
import net.minecraft.loot.provider.number.ConstantLootNumberProvider;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.entry.RegistryEntry;

import java.util.Set;

public final class ClaudeLootEvents {
    private static final float COMMON_BOOK_CHANCE = 0.08F;
    private static final float DUNGEON_LEVEL_ONE_CHANCE = 0.08F;
    private static final float DUNGEON_LEVEL_TWO_CHANCE = 0.02F;
    private static final float RARE_BOOK_CHANCE = 0.03F;
    private static final float BASTION_MAX_CHANCE = 0.08F;
    private static final float END_SHIP_MAX_CHANCE = 0.15F;

    private static final Set<RegistryKey<LootTable>> LEVEL_ONE_TABLES = Set.of(
            LootTables.ABANDONED_MINESHAFT_CHEST,
            LootTables.DESERT_PYRAMID_CHEST,
            LootTables.RUINED_PORTAL_CHEST
    );

    private static final Set<RegistryKey<LootTable>> LEVEL_TWO_TABLES = Set.of(
            LootTables.NETHER_BRIDGE_CHEST,
            LootTables.STRONGHOLD_LIBRARY_CHEST,
            LootTables.STRONGHOLD_CROSSING_CHEST,
            LootTables.STRONGHOLD_CORRIDOR_CHEST,
            LootTables.ANCIENT_CITY_CHEST,
            LootTables.BASTION_TREASURE_CHEST
    );

    private ClaudeLootEvents() {
    }

    public static void register() {
        ClaudeLootConditions.register();
        LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
            if (!source.isBuiltin()) {
                return;
            }

            RegistryEntry.Reference<Enchantment> enchantment = registries
                    .getWrapperOrThrow(RegistryKeys.ENCHANTMENT)
                    .getOrThrow(ClaudeEnchantments.CLAUDE_CODE);

            if (key.equals(LootTables.SIMPLE_DUNGEON_CHEST)) {
                addClaudeBook(tableBuilder, enchantment, 1, DUNGEON_LEVEL_ONE_CHANCE);
                addClaudeBook(tableBuilder, enchantment, 2, DUNGEON_LEVEL_TWO_CHANCE);
                return;
            }

            if (LEVEL_ONE_TABLES.contains(key)) {
                addClaudeBook(tableBuilder, enchantment, 1, COMMON_BOOK_CHANCE);
            }

            if (LEVEL_TWO_TABLES.contains(key)) {
                addClaudeBook(tableBuilder, enchantment, 2, RARE_BOOK_CHANCE);
            }

            if (key.equals(LootTables.BASTION_TREASURE_CHEST)) {
                addClaudeBook(tableBuilder, enchantment, 3, BASTION_MAX_CHANCE);
            }

            if (key.equals(LootTables.END_CITY_TREASURE_CHEST)) {
                addClaudeBookNearElytra(tableBuilder, enchantment);
            }
        });
    }

    private static void addClaudeBook(
            LootTable.Builder tableBuilder,
            RegistryEntry<Enchantment> enchantment,
            int level,
            float chance
    ) {
        tableBuilder.pool(LootPool.builder()
                .rolls(ConstantLootNumberProvider.create(1.0F))
                .conditionally(RandomChanceLootCondition.builder(chance))
                .with(ItemEntry.builder(Items.BOOK)
                        .apply(new SetEnchantmentsLootFunction.Builder()
                                .enchantment(enchantment, ConstantLootNumberProvider.create(level)))));
    }

    private static void addClaudeBookNearElytra(
            LootTable.Builder tableBuilder,
            RegistryEntry<Enchantment> enchantment
    ) {
        tableBuilder.pool(LootPool.builder()
                .rolls(ConstantLootNumberProvider.create(1.0F))
                .conditionally(RandomChanceLootCondition.builder(END_SHIP_MAX_CHANCE))
                .conditionally(EndShipElytraNearbyLootCondition.builder())
                .with(ItemEntry.builder(Items.BOOK)
                        .apply(new SetEnchantmentsLootFunction.Builder()
                                .enchantment(enchantment, ConstantLootNumberProvider.create(3.0F)))));
    }
}
