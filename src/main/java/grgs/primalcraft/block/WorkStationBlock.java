package grgs.primalcraft.block;

import grgs.primalcraft.block.entity.ModBlockEntities;
import grgs.primalcraft.block.entity.WorkStationBlockEntity;
import grgs.primalcraft.item.CarveGuide;
import grgs.primalcraft.item.ClayMoldItem;
import grgs.primalcraft.item.CrucibleTongsItem;
import grgs.primalcraft.item.HammerItem;
import grgs.primalcraft.item.ModItems;
import grgs.primalcraft.item.WorkStationBlockItem;
import grgs.primalcraft.knapping.KnappingMaterial;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Full work table: tool assembly (hammer), flint/obsidian knapping, clay molds, log legs.
 * Clay block for jars places on top (block above) when this is the support.
 */
public class WorkStationBlock extends HorizontalDirectionalBlock implements EntityBlock
{
    /** Top face of the smooth-stone slab (knapping / items sit here). */
    public static final float SURFACE_HEIGHT = 1.0f;

    private static final VoxelShape TOP = Block.box(0.0, 12.0, 0.0, 16.0, 16.0, 16.0);
    private static final VoxelShape LEG_NW = Block.box(2.0, 0.0, 2.0, 5.0, 12.0, 5.0);
    private static final VoxelShape LEG_NE = Block.box(11.0, 0.0, 2.0, 14.0, 12.0, 5.0);
    private static final VoxelShape LEG_SW = Block.box(2.0, 0.0, 11.0, 5.0, 12.0, 14.0);
    private static final VoxelShape LEG_SE = Block.box(11.0, 0.0, 11.0, 14.0, 12.0, 14.0);
    private static final VoxelShape BRACE = Shapes.or(
            Block.box(5.0, 3.0, 2.0, 11.0, 6.0, 5.0),
            Block.box(5.0, 3.0, 11.0, 11.0, 6.0, 14.0),
            Block.box(2.0, 3.0, 5.0, 5.0, 6.0, 11.0),
            Block.box(11.0, 3.0, 5.0, 14.0, 6.0, 11.0));
    private static final VoxelShape SHAPE = Shapes.or(TOP, LEG_NW, LEG_NE, LEG_SW, LEG_SE, BRACE);

    public WorkStationBlock()
    {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD)
                .strength(2.5f)
                .sound(SoundType.WOOD)
                .noOcclusion());
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(FACING);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context)
    {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public RenderShape getRenderShape(BlockState state)
    {
        return RenderShape.MODEL;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
    {
        return SHAPE;
    }

    @Override
    public VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos)
    {
        return SHAPE;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        return new WorkStationBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type)
    {
        if (level.isClientSide || type != ModBlockEntities.WORK_STATION.get())
        {
            return null;
        }
        return (lvl, pos, st, be) ->
        {
            if (be instanceof WorkStationBlockEntity station)
            {
                WorkStationBlockEntity.tick(lvl, pos, st, station);
            }
        };
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state)
    {
        if (level.getBlockEntity(pos) instanceof WorkStationBlockEntity station)
        {
            return WorkStationBlockItem.create(station.getLogId());
        }
        return WorkStationBlockItem.create(WorkStationLogs.DEFAULT_LOG_ID);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer,
                            ItemStack stack)
    {
        if (level.getBlockEntity(pos) instanceof WorkStationBlockEntity station)
        {
            station.setLogId(WorkStationBlockItem.getLogId(stack));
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
        if (!(level.getBlockEntity(pos) instanceof WorkStationBlockEntity station))
        {
            return InteractionResult.PASS;
        }

        ItemStack held = player.getItemInHand(hand);

        if (held.getItem() instanceof ClayMoldItem mold
                && !station.hasItem()
                && !station.hasKnapping()
                && !station.hasMold())
        {
            if (!level.isClientSide)
            {
                faceTowardPlayer(level, pos, state, player);
                if (level.getBlockEntity(pos) instanceof WorkStationBlockEntity fresh)
                {
                    fresh.startMold(mold.getMoldType(), mold.isFired());
                }
                if (!player.getAbilities().instabuild)
                {
                    held.shrink(1);
                }
                level.playSound(null, pos, SoundEvents.GRAVEL_PLACE, SoundSource.BLOCKS, 0.7f, 1.1f);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (station.hasMold())
        {
            return handleMold(level, pos, state, player, hand, station, held);
        }

        if (station.hasKnapping())
        {
            return handleKnapping(level, pos, state, player, hand, hit, station, held);
        }

        if (held.isEmpty())
        {
            if (!station.hasItem())
            {
                return InteractionResult.PASS;
            }
            if (!level.isClientSide)
            {
                for (ItemStack taken : station.takeAll())
                {
                    if (!player.addItem(taken))
                    {
                        popResource(level, pos.above(), taken);
                    }
                }
                level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 0.8f, 1.0f);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        // Small stone: flint→plate / stick→small stick / finish knives & chisels (same as IWS).
        if (held.is(ModItems.SMALL_STONE.get()))
        {
            if (!station.hasItem())
            {
                return InteractionResult.PASS;
            }
            if (station.getItems().size() == 1
                    && (station.getItem().is(Items.FLINT) || station.getItem().is(Items.STICK)))
            {
                if (!level.isClientSide && station.tryWorkSurfaceWithStone())
                {
                    level.playSound(null, pos, SoundEvents.STONE_HIT, SoundSource.BLOCKS, 0.8f, 1.1f);
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
            if (!WorkStationCrafting.canFinishWithStone(station.getItems(), held))
            {
                return InteractionResult.FAIL;
            }
            if (!level.isClientSide)
            {
                if (station.tryCompleteCraft())
                {
                    if (!player.getAbilities().instabuild)
                    {
                        held.shrink(1);
                    }
                    level.playSound(null, pos, SoundEvents.STONE_HIT, SoundSource.BLOCKS, 0.8f, 1.05f);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        // Fiber / string finishes the same early tools as on the IWS.
        if (IwsCrafting.isCordBinder(held))
        {
            if (!WorkStationCrafting.canFinishWithCord(station.getItems(), held))
            {
                return InteractionResult.FAIL;
            }
            if (!level.isClientSide)
            {
                if (station.tryCompleteCraft())
                {
                    if (!player.getAbilities().instabuild)
                    {
                        held.shrink(1);
                    }
                    level.playSound(null, pos, SoundEvents.ITEM_BREAK, SoundSource.BLOCKS, 1.0f, 0.9f);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (held.getItem() instanceof HammerItem)
        {
            if (!station.hasItem())
            {
                return InteractionResult.FAIL;
            }
            // Same surface work as small stone: flint→plate, stick→small stick.
            if (station.getItems().size() == 1
                    && (station.getItem().is(Items.FLINT) || station.getItem().is(Items.STICK)))
            {
                if (!level.isClientSide && station.tryWorkSurface())
                {
                    held.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
                    level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.45f, 1.4f);
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
            if (!WorkStationCrafting.canFinishWithHammer(station.getItems(), held))
            {
                return InteractionResult.FAIL;
            }
            if (!level.isClientSide)
            {
                if (station.tryCompleteCraft())
                {
                    held.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
                    level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.55f, 1.35f);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (!WorkStationCrafting.isPlaceable(held))
        {
            return InteractionResult.PASS;
        }
        if (!WorkStationCrafting.canAdd(station.getItems(), held))
        {
            return InteractionResult.FAIL;
        }
        if (!level.isClientSide)
        {
            if (!station.hasItem())
            {
                faceTowardPlayer(level, pos, state, player);
            }
            if (level.getBlockEntity(pos) instanceof WorkStationBlockEntity fresh
                    && fresh.tryPlace(held))
            {
                if (!player.getAbilities().instabuild)
                {
                    held.shrink(1);
                }
                level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.8f, 1.1f);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static void faceTowardPlayer(Level level, BlockPos pos, BlockState state, Player player)
    {
        Direction facing = player.getDirection().getOpposite();
        level.setBlock(pos, state.setValue(FACING, facing), 3);
    }

    private static InteractionResult handleMold(Level level, BlockPos pos, BlockState state, Player player,
                                                InteractionHand hand, WorkStationBlockEntity station,
                                                ItemStack held)
    {
        if (CrucibleTongsItem.isTongs(held) && CrucibleTongsItem.hasHeldJar(held))
        {
            return ImprovisedWorkStationBlock.tryPourFromTongs(level, pos, player, hand, station);
        }
        if (held.isEmpty())
        {
            if (station.isCasting())
            {
                return InteractionResult.FAIL;
            }
            if (!level.isClientSide)
            {
                if (station.hasItem())
                {
                    for (ItemStack taken : station.takeAll())
                    {
                        if (!player.addItem(taken))
                        {
                            popResource(level, pos.above(), taken);
                        }
                    }
                }
                else
                {
                    ItemStack taken = station.takeMoldAsItem();
                    if (!taken.isEmpty() && !player.addItem(taken))
                    {
                        popResource(level, pos.above(), taken);
                    }
                }
                level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 0.8f, 1.0f);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        var moldType = grgs.primalcraft.pottery.ClayMoldType.fromToolPart(held);
        if (moldType.isPresent() && !station.isMoldFired())
        {
            if (station.hasItem() || station.isCasting())
            {
                return InteractionResult.FAIL;
            }
            if (!level.isClientSide && station.tryInsertToolPart(held))
            {
                if (!player.getAbilities().instabuild)
                {
                    held.shrink(1);
                }
                level.playSound(null, pos, SoundEvents.GRAVEL_HIT, SoundSource.BLOCKS, 0.7f, 0.9f);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }

    private static InteractionResult handleKnapping(Level level, BlockPos pos, BlockState state, Player player,
                                                    InteractionHand hand, BlockHitResult hit,
                                                    WorkStationBlockEntity station, ItemStack held)
    {
        if (held.isEmpty())
        {
            if (!level.isClientSide)
            {
                ItemStack taken = station.takeKnappingAsItem();
                if (!taken.isEmpty())
                {
                    if (!player.addItem(taken))
                    {
                        popResource(level, pos.above(), taken);
                    }
                    level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 0.8f, 1.0f);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        // Knapping requires a chisel (obsidian: amethyst+ tier).
        boolean obsidianPlate = station.getKnappingMaterial() == KnappingMaterial.OBSIDIAN;
        if (!CarveGuide.isChisel(held))
        {
            return InteractionResult.PASS;
        }
        if (obsidianPlate && !CarveGuide.canCarveObsidian(held))
        {
            return InteractionResult.FAIL;
        }
        var guide = CarveGuide.getSelected(held, CarveGuide.Kind.FLINT);
        if (guide.isEmpty())
        {
            return InteractionResult.FAIL;
        }

        Direction facing = state.getValue(FACING);
        int[] pixel = FlintShardBlock.hitToPixel(facing, hit.getLocation(), pos, station::hasKnappingPixel);
        if (pixel == null || !station.hasKnappingPixel(pixel[0], pixel[1]))
        {
            return InteractionResult.PASS;
        }
        if (CarveGuide.isFlintPixelProtected(held, pixel[0], pixel[1]))
        {
            return InteractionResult.FAIL;
        }

        if (!level.isClientSide && station.fractureKnappingPixel(pixel[0], pixel[1]))
        {
            level.playSound(null, pos, SoundEvents.STONE_HIT, SoundSource.BLOCKS, 0.7f, 1.25f);
            if (!player.getAbilities().instabuild)
            {
                held.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
            }
            station.matchKnappingResult().ifPresent(result ->
            {
                station.clearKnapping();
                popResource(level, pos.above(), result);
                level.playSound(null, pos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 0.9f, 1.0f);
            });
        }
        player.swing(hand, true);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder params)
    {
        List<ItemStack> drops = new ArrayList<>();
        BlockEntity be = params.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (be instanceof WorkStationBlockEntity station)
        {
            drops.add(WorkStationBlockItem.create(station.getLogId()));
            if (station.hasKnapping())
            {
                ItemStack plate = station.createKnappingItem();
                if (!plate.isEmpty())
                {
                    drops.add(plate);
                }
            }
            else if (station.hasMold())
            {
                ItemStack mold = station.createMoldItem();
                if (!mold.isEmpty())
                {
                    drops.add(mold);
                }
            }
            for (ItemStack stack : station.getItems())
            {
                if (!stack.isEmpty())
                {
                    drops.add(stack.copy());
                }
            }
        }
        else
        {
            drops.add(WorkStationBlockItem.create(WorkStationLogs.DEFAULT_LOG_ID));
        }
        return drops;
    }
}
