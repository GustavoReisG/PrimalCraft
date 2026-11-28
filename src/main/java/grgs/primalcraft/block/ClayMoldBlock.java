package grgs.primalcraft.block;

import grgs.primalcraft.block.entity.ClayMoldBlockEntity;
import grgs.primalcraft.block.entity.ModBlockEntities;
import grgs.primalcraft.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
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
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;

/** Raw or fired clay mold plate (16×16×1). Raw typed molds fire on a lit primal oven. */
public class ClayMoldBlock extends Block implements EntityBlock
{
    private final boolean fired;

    public ClayMoldBlock(boolean fired)
    {
        super(BlockBehaviour.Properties.of()
                .mapColor(fired ? MapColor.TERRACOTTA_WHITE : MapColor.CLAY)
                .strength(fired ? 1.0f : 0.3f)
                .sound(fired ? SoundType.STONE : SoundType.GRAVEL)
                .noOcclusion());
        this.fired = fired;
    }

    public boolean isFired()
    {
        return fired;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        return new ClayMoldBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type)
    {
        if (fired || level.isClientSide)
        {
            return null;
        }
        if (type != ModBlockEntities.CLAY_MOLD.get())
        {
            return null;
        }
        return (lvl, pos, st, be) -> ClayMoldBlockEntity.tick(lvl, pos, st, (ClayMoldBlockEntity) be);
    }

    @Override
    public RenderShape getRenderShape(BlockState state)
    {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
    {
        if (level.getBlockEntity(pos) instanceof ClayMoldBlockEntity mold)
        {
            VoxelShape shape = mold.shape();
            if (!shape.isEmpty())
            {
                return shape;
            }
        }
        return Block.box(0, 0, 0, 16, ClayMoldBlockEntity.HEIGHT_PX, 16);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
    {
        return getShape(state, level, pos, context);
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
        BlockState belowState = level.getBlockState(below);
        return belowState.is(ModBlocks.PRIMAL_OVEN.get())
                || belowState.isFaceSturdy(level, below, Direction.UP);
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
        if (level.getBlockEntity(pos) instanceof ClayMoldBlockEntity mold)
        {
            mold.loadFromItem(stack);
        }
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder)
    {
        BlockEntity be = builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (be instanceof ClayMoldBlockEntity mold)
        {
            ItemStack drop = mold.createDrop();
            if (!drop.isEmpty())
            {
                return List.of(drop);
            }
        }
        return Collections.emptyList();
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state)
    {
        if (level.getBlockEntity(pos) instanceof ClayMoldBlockEntity mold)
        {
            return mold.createDrop();
        }
        return fired
                ? new ItemStack(ModItems.FIRED_CLAY_MOLD.get())
                : new ItemStack(ModItems.CLAY_MOLD.get());
    }
}
