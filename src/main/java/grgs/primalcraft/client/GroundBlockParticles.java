package grgs.primalcraft.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.client.extensions.common.IClientBlockExtensions;

/**
 * Spawns a small, fixed number of break particles for detailed ground scavenge blocks
 * instead of vanilla's per-VoxelShape-box loop (which spawns thousands of particles).
 */
public final class GroundBlockParticles
{
    private static final int PARTICLE_COUNT = 6;

    public static final IClientBlockExtensions EXTENSIONS = new IClientBlockExtensions()
    {
        @Override
        public boolean addDestroyEffects(BlockState state, Level level, BlockPos pos, ParticleEngine manager)
        {
            if (!(level instanceof ClientLevel clientLevel))
            {
                return true;
            }
            AABB bounds = state.getShape(level, pos).bounds();
            RandomSource random = level.getRandom();
            double minX = pos.getX() + bounds.minX;
            double minY = pos.getY() + bounds.minY;
            double minZ = pos.getZ() + bounds.minZ;
            double sizeX = bounds.maxX - bounds.minX;
            double sizeY = Math.max(0.0625D, bounds.maxY - bounds.minY);
            double sizeZ = bounds.maxZ - bounds.minZ;

            for (int i = 0; i < PARTICLE_COUNT; i++)
            {
                double x = minX + random.nextDouble() * sizeX;
                double y = minY + random.nextDouble() * sizeY;
                double z = minZ + random.nextDouble() * sizeZ;
                double xd = (random.nextDouble() - 0.5D) * 0.15D;
                double yd = random.nextDouble() * 0.15D;
                double zd = (random.nextDouble() - 0.5D) * 0.15D;
                manager.add(new TerrainParticle(clientLevel, x, y, z, xd, yd, zd, state, pos));
            }
            return true;
        }
    };

    private GroundBlockParticles()
    {
    }
}
