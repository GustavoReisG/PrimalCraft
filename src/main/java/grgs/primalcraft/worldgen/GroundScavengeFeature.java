package grgs.primalcraft.worldgen;

import grgs.primalcraft.block.FlintBlock;
import grgs.primalcraft.block.ModBlocks;
import grgs.primalcraft.block.StickBlock;
import grgs.primalcraft.block.SmallStoneBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.ArrayList;
import java.util.List;

/**
 * Places Small Stone / Flint / Stick on top of grass during worldgen.
 * Small Stone & Flint: 0.5% each. Stick: 0.5% if a log exists within radius 10 (all axes).
 * Small Stone / Flint / Stick facing: 25% each horizontal direction.
 */
public class GroundScavengeFeature extends Feature<NoneFeatureConfiguration>
{
    public static final float SPAWN_CHANCE = 0.005f;
    public static final int LOG_RADIUS = 10;

    private static final Direction[] HORIZONTAL = Direction.Plane.HORIZONTAL.stream().toArray(Direction[]::new);

    public GroundScavengeFeature()
    {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context)
    {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();

        int minX = origin.getX() & ~15;
        int minZ = origin.getZ() & ~15;
        boolean placedAny = false;

        BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();

        for (int dx = 0; dx < 16; dx++)
        {
            for (int dz = 0; dz < 16; dz++)
            {
                int x = minX + dx;
                int z = minZ + dz;
                int surfaceY = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);

                BlockPos placePos = findGrassSurface(level, mutable, x, surfaceY, z);
                if (placePos == null)
                {
                    continue;
                }
                mutable.set(placePos);

                List<Block> candidates = new ArrayList<>(3);
                if (random.nextFloat() < SPAWN_CHANCE)
                {
                    candidates.add(ModBlocks.SMALL_STONE.get());
                }
                if (random.nextFloat() < SPAWN_CHANCE)
                {
                    candidates.add(ModBlocks.FLINT.get());
                }
                if (random.nextFloat() < SPAWN_CHANCE && hasLogNearby(level, mutable, LOG_RADIUS))
                {
                    candidates.add(ModBlocks.STICK.get());
                }

                if (candidates.isEmpty())
                {
                    continue;
                }

                Block chosen = candidates.get(random.nextInt(candidates.size()));
                BlockState state = chosen.defaultBlockState();
                if (chosen instanceof FlintBlock)
                {
                    Direction facing = HORIZONTAL[random.nextInt(HORIZONTAL.length)];
                    state = state.setValue(FlintBlock.FACING, facing);
                }
                else if (chosen instanceof StickBlock)
                {
                    Direction facing = HORIZONTAL[random.nextInt(HORIZONTAL.length)];
                    state = state.setValue(StickBlock.FACING, facing);
                }
                else if (chosen instanceof SmallStoneBlock)
                {
                    Direction facing = HORIZONTAL[random.nextInt(HORIZONTAL.length)];
                    state = state.setValue(SmallStoneBlock.FACING, facing);
                }
                if (state.canSurvive(level, mutable))
                {
                    level.setBlock(mutable, state, Block.UPDATE_ALL);
                    placedAny = true;
                }
            }
        }

        return placedAny;
    }

    private static BlockPos findGrassSurface(WorldGenLevel level, BlockPos.MutableBlockPos mutable,
                                            int x, int surfaceY, int z)
    {
        for (int dy = 0; dy <= 2; dy++)
        {
            int y = surfaceY - dy;
            mutable.set(x, y, z);
            BlockState at = level.getBlockState(mutable);
            if (!(at.isAir() || at.canBeReplaced()))
            {
                continue;
            }
            if (level.getBlockState(mutable.below()).is(Blocks.GRASS_BLOCK))
            {
                return mutable.immutable();
            }
        }
        return null;
    }

    /**
     * Searches a sphere of {@code radius} in X/Y/Z (including upward) for any log.
     */
    static boolean hasLogNearby(WorldGenLevel level, BlockPos center, int radius)
    {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int radiusSq = radius * radius;

        for (int dy = -radius; dy <= radius; dy++)
        {
            for (int dx = -radius; dx <= radius; dx++)
            {
                for (int dz = -radius; dz <= radius; dz++)
                {
                    if (dx * dx + dy * dy + dz * dz > radiusSq)
                    {
                        continue;
                    }
                    cursor.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                    if (!level.isOutsideBuildHeight(cursor) && level.getBlockState(cursor).is(BlockTags.LOGS))
                    {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
