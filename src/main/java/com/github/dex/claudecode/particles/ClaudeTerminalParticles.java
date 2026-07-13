package com.github.dex.claudecode.particles;

import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;

public final class ClaudeTerminalParticles {
    private ClaudeTerminalParticles() {
    }

    public static void spawnRecoveryParticles(ServerWorld world, BlockPos pos) {
        Random random = world.getRandom();
        double centerX = pos.getX() + 0.5D;
        double centerY = pos.getY() + 0.85D;
        double centerZ = pos.getZ() + 0.5D;

        world.spawnParticles(ParticleTypes.FLAME,
                centerX + (random.nextDouble() - 0.5D) * 0.45D,
                centerY + random.nextDouble() * 0.35D,
                centerZ + (random.nextDouble() - 0.5D) * 0.45D,
                2,
                0.10D,
                0.06D,
                0.10D,
                0.01D);
        world.spawnParticles(ParticleTypes.END_ROD,
                centerX,
                centerY + 0.15D,
                centerZ,
                1,
                0.25D,
                0.08D,
                0.25D,
                0.004D);
    }
}
