package com.github.dex.claudecode.sound;

import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class ClaudeTerminalSounds {
    private ClaudeTerminalSounds() {
    }

    public static void playStart(World world, BlockPos pos) {
        world.playSound(null, pos, SoundEvents.BLOCK_RESPAWN_ANCHOR_CHARGE, SoundCategory.BLOCKS, 0.75F, 1.35F);
    }

    public static void playHum(World world, BlockPos pos) {
        world.playSound(null, pos, SoundEvents.BLOCK_BEACON_AMBIENT, SoundCategory.BLOCKS, 0.18F, 1.6F);
    }

    public static void playComplete(World world, BlockPos pos) {
        world.playSound(null, pos, SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.BLOCKS, 0.9F, 1.2F);
    }

    public static void playFail(World world, BlockPos pos) {
        world.playSound(null, pos, SoundEvents.BLOCK_VAULT_INSERT_ITEM_FAIL, SoundCategory.BLOCKS, 0.55F, 1.0F);
    }
}
