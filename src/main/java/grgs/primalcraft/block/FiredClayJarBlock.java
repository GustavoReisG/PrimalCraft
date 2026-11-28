package grgs.primalcraft.block;

import grgs.primalcraft.block.entity.FiredClayJarBlockEntity;
import grgs.primalcraft.block.entity.ModBlockEntities;
import grgs.primalcraft.pottery.ClayJarSize;
import grgs.primalcraft.pottery.JarMetal;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Fired clay jar — holds raw ore fluid that melts on a lit primal oven. */
public class FiredClayJarBlock extends Block implements EntityBlock
{
    private final VoxelShape shape;
    private final ClayJarSize jarSize;

    public FiredClayJarBlock(VoxelShape shape, ClayJarSize jarSize)
    {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.TERRACOTTA_WHITE)
                .strength(1.2f)
                .sound(SoundType.STONE)
                .noOcclusion());
        this.shape = shape;
        this.jarSize = jarSize;
    }

    public ClayJarSize getJarSize()
    {
        return jarSize;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        return new FiredClayJarBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type)
    {
        if (type != ModBlockEntities.FIRED_CLAY_JAR.get())
        {
            return null;
        }
        return (lvl, pos, st, be) -> FiredClayJarBlockEntity.tick(lvl, pos, st, (FiredClayJarBlockEntity) be);
    }

    @Override
    public RenderShape getRenderShape(BlockState state)
    {
        return RenderShape.MODEL;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
    {
        return shape;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
    {
        return shape;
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
        if (level.getBlockEntity(pos) instanceof FiredClayJarBlockEntity jar)
        {
            jar.loadFromItem(stack);
        }
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit)
    {
        if (hand != InteractionHand.MAIN_HAND)
        {
            return InteractionResult.PASS;
        }
        if (!(level.getBlockEntity(pos) instanceof FiredClayJarBlockEntity jar))
        {
            return InteractionResult.PASS;
        }

        ItemStack held = player.getItemInHand(hand);
        InteractionResult tongs = JarPickup.tryPickup(level, pos, state, player, hand);
        if (tongs.consumesAction())
        {
            return tongs;
        }
        if (held.isEmpty())
        {
            if (!level.isClientSide)
            {
                ItemStack extracted = jar.tryExtractRaw();
                if (extracted.isEmpty())
                {
                    return InteractionResult.FAIL;
                }
                if (!player.addItem(extracted))
                {
                    popResource(level, pos.above(), extracted);
                }
                level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 0.6f, 1.1f);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        var metalOpt = JarMetal.fromRaw(held.getItem());
        if (metalOpt.isEmpty())
        {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide)
        {
            if (!jar.tryInsertRaw(metalOpt.get()))
            {
                return InteractionResult.FAIL;
            }
            if (!player.getAbilities().instabuild)
            {
                held.shrink(1);
            }
            level.playSound(null, pos, SoundEvents.DEEPSLATE_PLACE, SoundSource.BLOCKS, 0.5f, 1.2f);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder)
    {
        BlockEntity be = builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        ItemStack blank = new ItemStack(asItem());
        if (be instanceof FiredClayJarBlockEntity jar)
        {
            return List.of(jar.createDrop(blank));
        }
        return List.of(blank);
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state)
    {
        ItemStack blank = new ItemStack(asItem());
        if (level.getBlockEntity(pos) instanceof FiredClayJarBlockEntity jar)
        {
            return jar.createDrop(blank);
        }
        return blank;
    }
}
