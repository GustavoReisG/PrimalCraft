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

/**
 * Places Small Stone / Flint / Stick on valid ground during worldgen.
 * Walks down from the surface heightmap so forest canopy does not hide grass/dirt.
 */
public class GroundScavengeFeature extends Feature<NoneFeatureConfiguration>
{
    public static final float STONE_CHANCE = 0.012f;
    public static final float FLINT_CHANCE = 0.008f;
    public static final float STICK_CHANCE = 0.005f;
    public static final int LOG_RADIUS = 10;
    private static final int SEARCH_DEPTH = 24;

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

                BlockPos placePos = findGroundSurface(level, mutable, x, surfaceY, z);
                if (placePos == null)
                {
                    continue;
                }
                mutable.set(placePos);

                Block chosen = pickBlock(random, level, mutable);
                if (chosen == null)
                {
                    continue;
                }

                BlockState state = chosen.defaultBlockState();
                Direction facing = HORIZONTAL[random.nextInt(HORIZONTAL.length)];
                if (chosen instanceof FlintBlock)
                {
                    state = state.setValue(FlintBlock.FACING, facing);
                }
                else if (chosen instanceof StickBlock)
                {
                    state = state.setValue(StickBlock.FACING, facing);
                }
                else if (chosen instanceof SmallStoneBlock)
                {
                    state = state.setValue(SmallStoneBlock.FACING, facing);
                }
                if (state.canSurvive(level, mutable))
                {
                    level.setBlock(mutable, state, Block.UPDATE_CLIENTS);
                    placedAny = true;
                }
            }
        }

        return placedAny;
    }

    private static Block pickBlock(RandomSource random, WorldGenLevel level, BlockPos pos)
    {
        if (random.nextFloat() < STONE_CHANCE)
        {
            return ModBlocks.SMALL_STONE.get();
        }
        if (random.nextFloat() < FLINT_CHANCE)
        {
            return ModBlocks.FLINT.get();
        }
        if (random.nextFloat() < STICK_CHANCE && hasLogNearby(level, pos, LOG_RADIUS))
        {
            return ModBlocks.STICK.get();
        }
        return null;
    }

    private static BlockPos findGroundSurface(WorldGenLevel level, BlockPos.MutableBlockPos mutable,
                                              int x, int surfaceY, int z)
    {
        int minY = Math.max(level.getMinBuildHeight() + 1, surfaceY - SEARCH_DEPTH);
        for (int y = surfaceY; y >= minY; y--)
        {
            mutable.set(x, y, z);
            BlockState at = level.getBlockState(mutable);
            if (!(at.isAir() || at.canBeReplaced()))
            {
                continue;
            }
            BlockState below = level.getBlockState(mutable.below());
            if (isSpawnGround(below)
                    && Block.isFaceFull(below.getCollisionShape(level, mutable.below()), Direction.UP))
            {
                return mutable.immutable();
            }
        }
        return null;
    }

    private static boolean isSpawnGround(BlockState state)
    {
        return state.is(Blocks.GRASS_BLOCK)
                || state.is(BlockTags.DIRT)
                || state.is(BlockTags.SAND)
                || state.is(Blocks.GRAVEL)
                || state.is(Blocks.STONE)
                || state.is(Blocks.ANDESITE)
                || state.is(Blocks.GRANITE)
                || state.is(Blocks.DIORITE)
                || state.is(Blocks.MOSS_BLOCK);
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
