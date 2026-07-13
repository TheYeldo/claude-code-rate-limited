package com.github.dex.claudecode.mixin;

import com.github.dex.claudecode.tokens.ClaudeTokenManager;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BiConsumer;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    @Inject(method = "applyAttributeModifiers", at = @At("HEAD"), cancellable = true)
    private void claudecode$skipRateLimitedArmorAttributes(
            EquipmentSlot slot,
            BiConsumer<RegistryEntry<EntityAttribute>, EntityAttributeModifier> attributeModifierConsumer,
            CallbackInfo ci
    ) {
        if (slot.isArmorSlot() && ClaudeTokenManager.isBlockedView((ItemStack) (Object) this)) {
            ci.cancel();
        }
    }
}
