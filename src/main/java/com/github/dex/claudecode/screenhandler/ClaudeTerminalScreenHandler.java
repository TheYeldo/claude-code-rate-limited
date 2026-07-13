package com.github.dex.claudecode.screenhandler;

import com.github.dex.claudecode.block.ClaudeBlocks;
import com.github.dex.claudecode.blockentity.ClaudeTerminalBlockEntity;
import com.github.dex.claudecode.util.ClaudeTerminalUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ArrayPropertyDelegate;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.network.ServerPlayerEntity;

public final class ClaudeTerminalScreenHandler extends ScreenHandler {
    public static final int RUN_RECOVERY_BUTTON = 0;
    public static final int INPUT_SLOT_X = 90;
    public static final int INPUT_SLOT_Y = 38;

    private static final int PLAYER_INVENTORY_START = 1;
    private static final int PLAYER_INVENTORY_END = 28;
    private static final int HOTBAR_START = 28;
    private static final int HOTBAR_END = 37;

    private final Inventory inventory;
    private final PropertyDelegate properties;
    private final ScreenHandlerContext context;
    private final ClaudeTerminalBlockEntity terminal;

    public ClaudeTerminalScreenHandler(int syncId, PlayerInventory playerInventory) {
        this(syncId, playerInventory, new SimpleInventory(1),
                new ArrayPropertyDelegate(ClaudeTerminalBlockEntity.PROPERTY_COUNT),
                ScreenHandlerContext.EMPTY, null);
    }

    public ClaudeTerminalScreenHandler(int syncId, PlayerInventory playerInventory, ClaudeTerminalBlockEntity terminal,
                                       PropertyDelegate properties) {
        this(syncId, playerInventory, terminal, properties,
                ScreenHandlerContext.create(terminal.getWorld(), terminal.getPos()), terminal);
    }

    private ClaudeTerminalScreenHandler(int syncId, PlayerInventory playerInventory, Inventory inventory,
                                        PropertyDelegate properties, ScreenHandlerContext context,
                                        ClaudeTerminalBlockEntity terminal) {
        super(ClaudeScreenHandlers.CLAUDE_TERMINAL, syncId);
        checkSize(inventory, 1);
        checkDataCount(properties, ClaudeTerminalBlockEntity.PROPERTY_COUNT);
        this.inventory = inventory;
        this.properties = properties;
        this.context = context;
        this.terminal = terminal;
        inventory.onOpen(playerInventory.player);

        addSlot(new Slot(inventory, ClaudeTerminalBlockEntity.SLOT_ITEM, INPUT_SLOT_X, INPUT_SLOT_Y) {
            @Override
            public boolean canInsert(ItemStack stack) {
                return !isRecovering() && inventory.isValid(ClaudeTerminalBlockEntity.SLOT_ITEM, stack);
            }

            @Override
            public boolean canTakeItems(PlayerEntity playerEntity) {
                return !isRecovering();
            }

            @Override
            public int getMaxItemCount() {
                return 1;
            }
        });

        addPlayerInventory(playerInventory);
        addProperties(properties);
    }

    @Override
    public boolean onButtonClick(PlayerEntity player, int id) {
        if (id == RUN_RECOVERY_BUTTON && terminal != null && player instanceof ServerPlayerEntity serverPlayer) {
            terminal.startRecovery(serverPlayer);
            return true;
        }
        return super.onButtonClick(player, id);
    }

    @Override
    public ItemStack quickMove(PlayerEntity player, int slotIndex) {
        Slot slot = slots.get(slotIndex);
        if (!slot.hasStack()) {
            return ItemStack.EMPTY;
        }

        ItemStack stack = slot.getStack();
        ItemStack original = stack.copy();

        if (slotIndex == 0) {
            if (isRecovering() || !insertItem(stack, PLAYER_INVENTORY_START, HOTBAR_END, true)) {
                return ItemStack.EMPTY;
            }
        } else if (ClaudeTerminalUtil.isRecoverableClaudeItem(stack) && !isRecovering() && !getSlot(0).hasStack()) {
            if (!insertItem(stack, 0, 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (slotIndex >= PLAYER_INVENTORY_START && slotIndex < PLAYER_INVENTORY_END) {
            if (!insertItem(stack, HOTBAR_START, HOTBAR_END, false)) {
                return ItemStack.EMPTY;
            }
        } else if (slotIndex >= HOTBAR_START && slotIndex < HOTBAR_END) {
            if (!insertItem(stack, PLAYER_INVENTORY_START, PLAYER_INVENTORY_END, false)) {
                return ItemStack.EMPTY;
            }
        } else {
            return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) {
            slot.setStack(ItemStack.EMPTY);
        } else {
            slot.markDirty();
        }

        if (stack.getCount() == original.getCount()) {
            return ItemStack.EMPTY;
        }

        slot.onTakeItem(player, stack);
        return original;
    }

    @Override
    public boolean canUse(PlayerEntity player) {
        return canUse(context, player, ClaudeBlocks.CLAUDE_TERMINAL);
    }

    @Override
    public void onClosed(PlayerEntity player) {
        super.onClosed(player);
        inventory.onClose(player);
    }

    public int getTokens() {
        return properties.get(ClaudeTerminalBlockEntity.PROPERTY_TOKENS);
    }

    public int getMaxTokens() {
        return properties.get(ClaudeTerminalBlockEntity.PROPERTY_MAX_TOKENS);
    }

    public boolean isRateLimited() {
        return properties.get(ClaudeTerminalBlockEntity.PROPERTY_RATE_LIMITED) > 0;
    }

    public boolean isRecovering() {
        return properties.get(ClaudeTerminalBlockEntity.PROPERTY_RECOVERING) > 0;
    }

    public int getProgressPermille() {
        return properties.get(ClaudeTerminalBlockEntity.PROPERTY_PROGRESS);
    }

    public int getRemainingTicks() {
        return properties.get(ClaudeTerminalBlockEntity.PROPERTY_REMAINING_TICKS);
    }

    public int getXpCost() {
        return properties.get(ClaudeTerminalBlockEntity.PROPERTY_XP_COST);
    }

    public int getClaudeLevel() {
        return properties.get(ClaudeTerminalBlockEntity.PROPERTY_LEVEL);
    }

    public boolean isCompleteDisplayed() {
        return properties.get(ClaudeTerminalBlockEntity.PROPERTY_COMPLETE) > 0;
    }

    public boolean canRunRecovery() {
        return !isRecovering() && getMaxTokens() > 0 && getTokens() < getMaxTokens();
    }

    private void addPlayerInventory(PlayerInventory playerInventory) {
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(playerInventory, column + row * 9 + 9, 17 + column * 18, 164 + row * 18));
            }
        }

        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(playerInventory, column, 17 + column * 18, 222));
        }
    }
}
