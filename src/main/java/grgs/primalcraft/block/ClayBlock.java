package grgs.primalcraft.block;

import grgs.primalcraft.block.entity.ClayBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;

/**
 * PrimalCraft clay: 16 stacked disks. Placeable anywhere; shapable atop an
 * {@link ImprovisedPottersBenchBlock} or {@link WorkStationBlock}.
 */
public class ClayBlock extends Block implements EntityBlock
{
    public ClayBlock()
    {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.CLAY)
                .strength(0.4f)
                .sound(SoundType.GRAVEL)
                .noOcclusion());
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        return new ClayBlockEntity(pos, state);
    }

    @Override
    public RenderShape getRenderShape(BlockState state)
    {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
    {
        if (level.getBlockEntity(pos) instanceof ClayBlockEntity clay)
        {
            VoxelShape shape = clay.shape();
            if (!shape.isEmpty())
            {
                return shape;
            }
        }
        return Shapes.block();
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
    {
        if (level.getBlockEntity(pos) instanceof ClayBlockEntity clay)
        {
            return clay.shape();
        }
        return Shapes.empty();
    }

    @Override
    public VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos)
    {
        return Shapes.empty();
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos)
    {
        BlockPos below = pos.below();
        return level.getBlockState(below).isFaceSturdy(level, below, Direction.UP);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                  LevelAccessor level, BlockPos pos, BlockPos neighborPos)
    {
        if (direction == Direction.DOWN && !state.canSurvive(level, pos))
        {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context)
    {
        BlockState state = defaultBlockState();
        return state.canSurvive(context.getLevel(), context.getClickedPos()) ? state : null;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer,
                            ItemStack stack)
    {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.getBlockEntity(pos) instanceof ClayBlockEntity clay)
        {
            clay.loadFromItem(BlockItem.getBlockEntityData(stack));
        }
    }

    public static boolean isOnPottersBench(LevelReader level, BlockPos pos)
    {
        BlockState below = level.getBlockState(pos.below());
        return below.is(ModBlocks.IMPROVISED_POTTERS_BENCH.get())
                || below.is(ModBlocks.WORK_STATION.get());
    }

    /**
     * Layer index 0..15 from a hit, preferring a non-empty disk under the cursor.
     */
    @Nullable
    public static Integer hitToLayer(BlockPos pos, Vec3 location, ClayBlockEntity clay)
    {
        double ly = Mth.clamp(location.y - pos.getY(), 0.0D, 0.999999D);
        int layer = Mth.clamp((int) Math.floor(ly * ClayBlockEntity.LAYERS), 0, ClayBlockEntity.LAYERS - 1);
        if (clay.getSize(layer) > 0 && clay.hasClay(layer))
        {
            return layer;
        }
        // Snap to nearest non-empty layer (prefer below, then above).
        for (int d = 1; d < ClayBlockEntity.LAYERS; d++)
        {
            int below = layer - d;
            if (below >= 0 && clay.hasClay(below))
            {
                return below;
            }
            int above = layer + d;
            if (above < ClayBlockEntity.LAYERS && clay.hasClay(above))
            {
                return above;
            }
        }
        return null;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit)
    {
        // Stick carving is handled in ModEvents.onCarveClayWithStick so sneak+item still works.
        return InteractionResult.PASS;
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder)
    {
        BlockEntity be = builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (be instanceof ClayBlockEntity clay)
        {
            ItemStack drop = clay.createDrop();
            if (!drop.isEmpty())
            {
                return List.of(drop);
            }
        }
        return Collections.emptyList();
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving)
    {
        if (!state.is(newState.getBlock()))
        {
            super.onRemove(state, level, pos, newState, isMoving);
        }
    }
}
