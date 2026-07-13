package com.github.dex.claudecode.blockentity;

import com.github.dex.claudecode.advancements.ClaudeAdvancementTriggers;
import com.github.dex.claudecode.block.ClaudeTerminalBlock;
import com.github.dex.claudecode.components.ClaudeTokensComponent;
import com.github.dex.claudecode.particles.ClaudeTerminalParticles;
import com.github.dex.claudecode.screenhandler.ClaudeTerminalScreenHandler;
import com.github.dex.claudecode.sound.ClaudeTerminalSounds;
import com.github.dex.claudecode.tokens.ClaudeTokenManager;
import com.github.dex.claudecode.util.ClaudeEnchantmentUtil;
import com.github.dex.claudecode.util.ClaudeTerminalUtil;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public final class ClaudeTerminalBlockEntity extends BlockEntity implements Inventory, NamedScreenHandlerFactory {
    public static final int SLOT_ITEM = 0;
    public static final int PROPERTY_TOKENS = 0;
    public static final int PROPERTY_MAX_TOKENS = 1;
    public static final int PROPERTY_RATE_LIMITED = 2;
    public static final int PROPERTY_RECOVERING = 3;
    public static final int PROPERTY_PROGRESS = 4;
    public static final int PROPERTY_REMAINING_TICKS = 5;
    public static final int PROPERTY_XP_COST = 6;
    public static final int PROPERTY_LEVEL = 7;
    public static final int PROPERTY_COMPLETE = 8;
    public static final int PROPERTY_COUNT = 9;

    private static final String ITEM_KEY = "Item";
    private static final String RECOVERING_KEY = "Recovering";
    private static final String STARTED_AT_KEY = "StartedAt";
    private static final String DURATION_KEY = "Duration";
    private static final String INITIAL_TOKENS_KEY = "InitialTokens";
    private static final String TARGET_TOKENS_KEY = "TargetTokens";
    private static final String LEVEL_KEY = "Level";
    private static final String COMPLETE_KEY = "Complete";

    private final DefaultedList<ItemStack> items = DefaultedList.ofSize(1, ItemStack.EMPTY);
    private final PropertyDelegate propertyDelegate = new PropertyDelegate() {
        @Override
        public int get(int index) {
            return switch (index) {
                case PROPERTY_TOKENS -> getDisplayedTokens();
                case PROPERTY_MAX_TOKENS -> getDisplayedMaxTokens();
                case PROPERTY_RATE_LIMITED -> isDisplayedRateLimited() ? 1 : 0;
                case PROPERTY_RECOVERING -> recovering ? 1 : 0;
                case PROPERTY_PROGRESS -> getDisplayedProgressPermille();
                case PROPERTY_REMAINING_TICKS -> getDisplayedRemainingTicks();
                case PROPERTY_XP_COST -> getDisplayedXpCost();
                case PROPERTY_LEVEL -> getDisplayedLevel();
                case PROPERTY_COMPLETE -> completionDisplayed ? 1 : 0;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int size() {
            return PROPERTY_COUNT;
        }
    };

    private boolean recovering;
    private long recoveryStartedAt = -1L;
    private int recoveryDuration;
    private int recoveryInitialTokens;
    private int recoveryTargetTokens;
    private int recoveryLevel;
    private boolean completionDisplayed;
    private int age;

    public ClaudeTerminalBlockEntity(BlockPos pos, BlockState state) {
        super(ClaudeBlockEntities.CLAUDE_TERMINAL, pos, state);
    }

    public static void tick(World world, BlockPos pos, BlockState state, ClaudeTerminalBlockEntity terminal) {
        if (world.isClient || !terminal.recovering) {
            return;
        }

        terminal.tickServer((ServerWorld) world, state);
    }

    public boolean isRecovering() {
        return recovering;
    }

    public void completeIfReady() {
        if (!recovering || world == null || world.isClient) {
            return;
        }

        if (getElapsedTicks() >= recoveryDuration) {
            completeRecovery((ServerWorld) world, getCachedState());
        }
    }

    public void startRecovery(ServerPlayerEntity player) {
        if (world == null || world.isClient) {
            return;
        }

        if (recovering) {
            player.sendMessage(Text.translatable("message.claudecode.terminal.recovery_in_progress").formatted(Formatting.GOLD), true);
            return;
        }

        ItemStack stack = getStack(SLOT_ITEM);
        if (stack.isEmpty()) {
            sendFailure(player, "message.claudecode.terminal.no_item");
            return;
        }

        if (!ClaudeTerminalUtil.isRecoverableClaudeItem(stack)) {
            sendFailure(player, "message.claudecode.terminal.invalid_item");
            return;
        }

        int level = ClaudeEnchantmentUtil.getAppliedClaudeLevel(stack);
        ClaudeTokensComponent component = ClaudeTokenManager.ensureState(stack, world.getTime());
        if (component == null) {
            sendFailure(player, "message.claudecode.terminal.invalid_item");
            return;
        }

        if (component.tokens() >= component.maxTokens()) {
            sendFailure(player, "message.claudecode.terminal.already_full");
            return;
        }

        int xpCost = ClaudeTerminalUtil.xpCostForLevel(level);
        if (!player.isCreative() && player.experienceLevel < xpCost) {
            ClaudeTerminalSounds.playFail(world, pos);
            player.sendMessage(Text.translatable("message.claudecode.terminal.not_enough_xp", xpCost)
                    .formatted(Formatting.RED), true);
            return;
        }

        if (!player.isCreative()) {
            player.addExperienceLevels(-xpCost);
        }

        recovering = true;
        recoveryStartedAt = world.getTime();
        recoveryDuration = ClaudeTerminalUtil.recoveryTicksForMissingTokens(level, component.tokens(), component.maxTokens());
        recoveryInitialTokens = component.tokens();
        recoveryTargetTokens = component.maxTokens();
        recoveryLevel = level;
        completionDisplayed = false;
        setActive(true);
        ClaudeTerminalSounds.playStart(world, pos);
        player.sendMessage(Text.translatable("message.claudecode.terminal.started", xpCost)
                .formatted(Formatting.GOLD), true);
        markDirtyAndSync();
    }

    public void clearCompletionDisplay() {
        if (completionDisplayed) {
            completionDisplayed = false;
            markDirtyAndSync();
        }
    }

    @Override
    public int size() {
        return 1;
    }

    @Override
    public boolean isEmpty() {
        return getStack(SLOT_ITEM).isEmpty();
    }

    @Override
    public ItemStack getStack(int slot) {
        return slot == SLOT_ITEM ? items.get(SLOT_ITEM) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeStack(int slot, int amount) {
        if (slot != SLOT_ITEM || recovering || amount <= 0) {
            return ItemStack.EMPTY;
        }

        ItemStack stack = items.get(SLOT_ITEM);
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }

        ItemStack result = stack.split(amount);
        if (stack.isEmpty()) {
            items.set(SLOT_ITEM, ItemStack.EMPTY);
        }
        clearRecoveryState();
        markDirtyAndSync();
        return result;
    }

    @Override
    public ItemStack removeStack(int slot) {
        if (slot != SLOT_ITEM || recovering) {
            return ItemStack.EMPTY;
        }

        ItemStack stack = items.get(SLOT_ITEM);
        items.set(SLOT_ITEM, ItemStack.EMPTY);
        clearRecoveryState();
        markDirtyAndSync();
        return stack;
    }

    @Override
    public void setStack(int slot, ItemStack stack) {
        if (slot != SLOT_ITEM || recovering) {
            return;
        }

        if (!stack.isEmpty() && !isValid(slot, stack)) {
            return;
        }

        items.set(SLOT_ITEM, stack);
        if (!stack.isEmpty() && stack.getCount() > getMaxCountPerStack()) {
            stack.setCount(getMaxCountPerStack());
        }
        clearRecoveryState();
        markDirtyAndSync();
    }

    @Override
    public int getMaxCountPerStack() {
        return 1;
    }

    @Override
    public void markDirty() {
        super.markDirty();
    }

    @Override
    public boolean canPlayerUse(PlayerEntity player) {
        return Inventory.canPlayerUse(this, player);
    }

    @Override
    public boolean isValid(int slot, ItemStack stack) {
        return slot == SLOT_ITEM
                && !recovering
                && getStack(SLOT_ITEM).isEmpty()
                && ClaudeTerminalUtil.isRecoverableClaudeItem(stack);
    }

    @Override
    public void clear() {
        if (recovering) {
            return;
        }
        items.set(SLOT_ITEM, ItemStack.EMPTY);
        clearRecoveryState();
        markDirtyAndSync();
    }

    @Override
    public Text getDisplayName() {
        return Text.translatable("block.claudecode.claude_terminal");
    }

    @Override
    @Nullable
    public ScreenHandler createMenu(int syncId, PlayerInventory playerInventory, PlayerEntity player) {
        completeIfReady();
        if (recovering) {
            setActive(true);
        }
        return new ClaudeTerminalScreenHandler(syncId, playerInventory, this, propertyDelegate);
    }

    @Override
    protected void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        super.writeNbt(nbt, registryLookup);
        ItemStack stack = items.get(SLOT_ITEM);
        if (!stack.isEmpty()) {
            nbt.put(ITEM_KEY, stack.encode(registryLookup));
        }
        nbt.putBoolean(RECOVERING_KEY, recovering);
        nbt.putLong(STARTED_AT_KEY, recoveryStartedAt);
        nbt.putInt(DURATION_KEY, recoveryDuration);
        nbt.putInt(INITIAL_TOKENS_KEY, recoveryInitialTokens);
        nbt.putInt(TARGET_TOKENS_KEY, recoveryTargetTokens);
        nbt.putInt(LEVEL_KEY, recoveryLevel);
        nbt.putBoolean(COMPLETE_KEY, completionDisplayed);
    }

    @Override
    protected void readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        super.readNbt(nbt, registryLookup);
        items.set(SLOT_ITEM, nbt.contains(ITEM_KEY, NbtElement.COMPOUND_TYPE)
                ? ItemStack.fromNbtOrEmpty(registryLookup, nbt.getCompound(ITEM_KEY))
                : ItemStack.EMPTY);
        recovering = nbt.getBoolean(RECOVERING_KEY);
        recoveryStartedAt = nbt.getLong(STARTED_AT_KEY);
        recoveryDuration = nbt.getInt(DURATION_KEY);
        recoveryInitialTokens = nbt.getInt(INITIAL_TOKENS_KEY);
        recoveryTargetTokens = nbt.getInt(TARGET_TOKENS_KEY);
        recoveryLevel = nbt.getInt(LEVEL_KEY);
        completionDisplayed = nbt.getBoolean(COMPLETE_KEY);
    }

    @Override
    public NbtCompound toInitialChunkDataNbt(RegistryWrapper.WrapperLookup registryLookup) {
        return createNbt(registryLookup);
    }

    @Override
    @Nullable
    public Packet<ClientPlayPacketListener> toUpdatePacket() {
        return BlockEntityUpdateS2CPacket.create(this);
    }

    private void tickServer(ServerWorld serverWorld, BlockState state) {
        age++;
        if (getStack(SLOT_ITEM).isEmpty() || recoveryDuration <= 0) {
            stopRecoveryWithoutRefill();
            return;
        }

        if (getElapsedTicks() >= recoveryDuration) {
            completeRecovery(serverWorld, state);
            return;
        }

        if (age % 5 == 0) {
            ClaudeTerminalParticles.spawnRecoveryParticles(serverWorld, pos);
        }
        if (age % 40 == 0) {
            ClaudeTerminalSounds.playHum(serverWorld, pos);
        }
    }

    private void completeRecovery(ServerWorld serverWorld, BlockState state) {
        ClaudeTokenManager.refill(getStack(SLOT_ITEM));
        recovering = false;
        recoveryStartedAt = -1L;
        recoveryDuration = 0;
        recoveryInitialTokens = 0;
        recoveryTargetTokens = 0;
        recoveryLevel = 0;
        completionDisplayed = true;
        setActive(false);
        grantRecoveryCompletion(serverWorld);
        ClaudeTerminalSounds.playComplete(serverWorld, pos);
        markDirtyAndSync();
    }

    private void stopRecoveryWithoutRefill() {
        recovering = false;
        setActive(false);
        clearRecoveryState();
        markDirtyAndSync();
    }

    private void clearRecoveryState() {
        recoveryStartedAt = -1L;
        recoveryDuration = 0;
        recoveryInitialTokens = 0;
        recoveryTargetTokens = 0;
        recoveryLevel = 0;
        completionDisplayed = false;
    }

    private void sendFailure(ServerPlayerEntity player, String key) {
        ClaudeTerminalSounds.playFail(world, pos);
        player.sendMessage(Text.translatable(key).formatted(Formatting.RED), true);
    }

    private int getDisplayedTokens() {
        ItemStack stack = getStack(SLOT_ITEM);
        if (stack.isEmpty()) {
            return 0;
        }
        if (recovering) {
            int missing = Math.max(0, recoveryTargetTokens - recoveryInitialTokens);
            return Math.min(recoveryTargetTokens, recoveryInitialTokens + (missing * getDisplayedProgressPermille()) / 1000);
        }
        ClaudeTokensComponent component = ClaudeTokenManager.getView(stack);
        return component == null ? 0 : component.tokens();
    }

    private int getDisplayedMaxTokens() {
        ItemStack stack = getStack(SLOT_ITEM);
        if (stack.isEmpty()) {
            return 0;
        }
        if (recovering) {
            return recoveryTargetTokens;
        }
        ClaudeTokensComponent component = ClaudeTokenManager.getView(stack);
        return component == null ? 0 : component.maxTokens();
    }

    private boolean isDisplayedRateLimited() {
        ItemStack stack = getStack(SLOT_ITEM);
        if (stack.isEmpty()) {
            return false;
        }
        if (recovering) {
            return recoveryInitialTokens <= 0;
        }
        ClaudeTokensComponent component = ClaudeTokenManager.getView(stack);
        return component != null && component.rateLimited();
    }

    private int getDisplayedProgressPermille() {
        if (recovering) {
            return ClaudeTerminalUtil.progressPermille(getElapsedTicks(), recoveryDuration);
        }
        int maxTokens = getDisplayedMaxTokens();
        return maxTokens <= 0 ? 0 : (getDisplayedTokens() * 1000) / maxTokens;
    }

    private int getDisplayedRemainingTicks() {
        if (recovering) {
            return Math.max(0, recoveryDuration - (int) getElapsedTicks());
        }

        ItemStack stack = getStack(SLOT_ITEM);
        if (stack.isEmpty()) {
            return 0;
        }
        ClaudeTokensComponent component = ClaudeTokenManager.getView(stack);
        int level = ClaudeEnchantmentUtil.getAppliedClaudeLevel(stack);
        return component == null ? 0 : ClaudeTerminalUtil.recoveryTicksForMissingTokens(level, component.tokens(), component.maxTokens());
    }

    private int getDisplayedXpCost() {
        int level = getDisplayedLevel();
        return ClaudeTerminalUtil.xpCostForLevel(level);
    }

    private int getDisplayedLevel() {
        if (recovering) {
            return recoveryLevel;
        }
        return ClaudeEnchantmentUtil.getAppliedClaudeLevel(getStack(SLOT_ITEM));
    }

    private long getElapsedTicks() {
        if (world == null || recoveryStartedAt < 0L) {
            return 0L;
        }
        return Math.max(0L, world.getTime() - recoveryStartedAt);
    }

    private void setActive(boolean active) {
        if (world == null || world.isClient) {
            return;
        }

        BlockState state = world.getBlockState(pos);
        if (state.getBlock() instanceof ClaudeTerminalBlock && state.get(ClaudeTerminalBlock.ACTIVE) != active) {
            world.setBlockState(pos, state.with(ClaudeTerminalBlock.ACTIVE, active), Block.NOTIFY_ALL);
        }
    }

    private void markDirtyAndSync() {
        markDirty();
        if (world != null && !world.isClient) {
            BlockState state = world.getBlockState(pos);
            world.updateListeners(pos, state, state, Block.NOTIFY_LISTENERS);
        }
    }

    private void grantRecoveryCompletion(ServerWorld serverWorld) {
        for (ServerPlayerEntity player : serverWorld.getPlayers()) {
            if (player.squaredDistanceTo(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) <= 64.0D) {
                ClaudeAdvancementTriggers.RECOVERY_COMPLETE.trigger(player);
            }
        }
    }
}
