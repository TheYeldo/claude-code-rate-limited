package com.github.dex.claudecode.loot;

import com.mojang.serialization.MapCodec;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.item.Items;
import net.minecraft.loot.condition.LootCondition;
import net.minecraft.loot.condition.LootConditionType;
import net.minecraft.loot.context.LootContext;
import net.minecraft.loot.context.LootContextParameter;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.util.TypeFilter;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.Set;

public final class EndShipElytraNearbyLootCondition implements LootCondition {
    public static final MapCodec<EndShipElytraNearbyLootCondition> CODEC =
            MapCodec.unit(EndShipElytraNearbyLootCondition::new);

    @Override
    public LootConditionType getType() {
        return ClaudeLootConditions.END_SHIP_ELYTRA_NEARBY;
    }

    @Override
    public Set<LootContextParameter<?>> getRequiredParameters() {
        return Set.of(LootContextParameters.ORIGIN);
    }

    @Override
    public boolean test(LootContext context) {
        Vec3d origin = context.get(LootContextParameters.ORIGIN);
        Box searchBox = Box.of(origin, 24.0D, 16.0D, 24.0D);
        return !context.getWorld()
                .getEntitiesByType(
                        TypeFilter.instanceOf(ItemFrameEntity.class),
                        searchBox,
                        frame -> frame.getHeldItemStack().isOf(Items.ELYTRA)
                )
                .isEmpty();
    }

    public static LootCondition.Builder builder() {
        return EndShipElytraNearbyLootCondition::new;
    }
}
