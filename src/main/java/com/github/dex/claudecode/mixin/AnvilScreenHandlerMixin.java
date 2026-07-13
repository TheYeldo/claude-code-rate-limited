package com.github.dex.claudecode.mixin;

import com.github.dex.claudecode.util.ClaudeEnchantmentUtil;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.AnvilScreenHandler;
import net.minecraft.screen.Property;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnvilScreenHandler.class)
public abstract class AnvilScreenHandlerMixin {
    @Shadow
    private Property levelCost;

    @Inject(method = "updateResult", at = @At("TAIL"))
    private void claudecode$preventMaxBookMerge(CallbackInfo ci) {
        Inventory input = ((ForgingScreenHandlerAccessor) this).claudecode$getInput();
        Inventory output = ((ForgingScreenHandlerAccessor) this).claudecode$getOutput();

        ItemStack left = input.getStack(0);
        ItemStack right = input.getStack(1);
        ItemStack result = output.getStack(0);

        boolean mergingTwoProBooks = left.isOf(Items.ENCHANTED_BOOK)
                && right.isOf(Items.ENCHANTED_BOOK)
                && ClaudeEnchantmentUtil.getStoredClaudeLevel(left) == 2
                && ClaudeEnchantmentUtil.getStoredClaudeLevel(right) == 2;

        if (mergingTwoProBooks && ClaudeEnchantmentUtil.getStoredClaudeLevel(result) >= 3) {
            output.setStack(0, ItemStack.EMPTY);
            levelCost.set(0);
        }
    }
}
