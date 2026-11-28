package grgs.primalcraft.item;

import grgs.primalcraft.block.ModBlocks;
import grgs.primalcraft.block.ImprovisedPottersBenchBlock;
import grgs.primalcraft.block.PrimalOvenBlock;
import grgs.primalcraft.block.StoneStationBlock;
import grgs.primalcraft.block.StoneStationGrid;
import grgs.primalcraft.block.entity.ImprovisedWorkStationBlockEntity;
import grgs.primalcraft.block.entity.StoneStationBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Sneak: place ground {@code small_stone} 3D block.
 * Stand: fill a Stone Pile cell; exact bottom layer becomes Improvised Work Station;
 * oven / Improvised Potter's Bench patterns convert accordingly.
 */
public class SmallStoneItem extends BlockItem
{
    public SmallStoneItem(Block block, Properties properties)
    {
        super(block, properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context)
    {
        Player player = context.getPlayer();
        if (player != null && player.isShiftKeyDown())
        {
            return super.useOn(context);
        }
        return fillPile(context);
    }

    private InteractionResult fillPile(UseOnContext context)
    {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        BlockPos clickedPos = context.getClickedPos();
        BlockState clicked = level.getBlockState(clickedPos);
        Direction face = context.getClickedFace();
        Vec3 hit = context.getClickLocation();

        // Empty IWS + small stone → demote to Stone Pile and fill the resolved cell.
        if (clicked.is(ModBlocks.IMPROVISED_WORK_STATION.get())
                && level.getBlockEntity(clickedPos) instanceof ImprovisedWorkStationBlockEntity iws
                && !iws.hasItem()
                && !iws.hasKnapping())
        {
            StoneStationBlock.Placement placement = StoneStationBlock.resolvePlacement(
                    level, clickedPos, face, hit);
            if (placement == null)
            {
                return InteractionResult.FAIL;
            }

            if (!level.isClientSide)
            {
                BlockPos placePos = placement.pos();
                int cx = placement.cx();
                int cy = placement.cy();
                int cz = placement.cz();

                // Always demote the clicked IWS first (bottom layer intact).
                level.setBlock(clickedPos, ModBlocks.STONE_PILE.get().defaultBlockState(), 3);
                if (level.getBlockEntity(clickedPos) instanceof StoneStationBlockEntity origin)
                {
                    origin.setCellsMask(StoneStationGrid.BOTTOM_LAYER_MASK);
                }

                if (!placePos.equals(clickedPos))
                {
                    BlockState replace = level.getBlockState(placePos);
                    if (!replace.is(ModBlocks.STONE_PILE.get()))
                    {
                        level.setBlock(placePos, ModBlocks.STONE_PILE.get().defaultBlockState(), 3);
                    }
                }

                if (!(level.getBlockEntity(placePos) instanceof StoneStationBlockEntity pile)
                        || !pile.fill(cx, cy, cz))
                {
                    return InteractionResult.FAIL;
                }

                if (player != null && !player.getAbilities().instabuild)
                {
                    context.getItemInHand().shrink(1);
                }
                level.playSound(null, placePos, SoundEvents.STONE_PLACE, SoundSource.BLOCKS, 0.7f, 1.2f);
                tryConvertToWorkStation(level, clickedPos);
                tryConvertToWorkStation(level, placePos);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        StoneStationBlock.Placement placement = StoneStationBlock.resolvePlacement(
                level, clickedPos, face, hit);
        if (placement == null)
        {
            return InteractionResult.FAIL;
        }

        BlockPos placePos = placement.pos();
        int cx = placement.cx();
        int cy = placement.cy();
        int cz = placement.cz();

        if (level.getBlockEntity(placePos) instanceof StoneStationBlockEntity existing
                && existing.isFilled(cx, cy, cz))
        {
            return InteractionResult.FAIL;
        }

        if (!level.isClientSide)
        {
            BlockState replace = level.getBlockState(placePos);
            if (!replace.is(ModBlocks.STONE_PILE.get()))
            {
                level.setBlock(placePos, ModBlocks.STONE_PILE.get().defaultBlockState(), 3);
            }
            if (!(level.getBlockEntity(placePos) instanceof StoneStationBlockEntity station))
            {
                return InteractionResult.FAIL;
            }
            if (!station.fill(cx, cy, cz))
            {
                return InteractionResult.FAIL;
            }
            level.blockUpdated(placePos, ModBlocks.STONE_PILE.get());
            if (player != null && !player.getAbilities().instabuild)
            {
                context.getItemInHand().shrink(1);
            }
            level.playSound(null, placePos, SoundEvents.STONE_PLACE, SoundSource.BLOCKS, 0.7f, 1.2f);
            tryConvertToWorkStation(level, placePos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static void tryConvertToWorkStation(Level level, BlockPos pos)
    {
        if (!(level.getBlockEntity(pos) instanceof StoneStationBlockEntity pile))
        {
            return;
        }
        long mask = pile.getCellsMask();
        if (StoneStationGrid.isBottomLayerOnly(mask))
        {
            level.setBlock(pos, ModBlocks.IMPROVISED_WORK_STATION.get().defaultBlockState(), 3);
            level.playSound(null, pos, SoundEvents.STONE_PLACE, SoundSource.BLOCKS, 0.5f, 0.8f);
            return;
        }
        var ovenFacing = StoneStationGrid.matchOvenFacing(mask);
        if (ovenFacing.isPresent())
        {
            level.setBlock(pos, ModBlocks.PRIMAL_OVEN.get().defaultBlockState()
                    .setValue(PrimalOvenBlock.FACING, ovenFacing.get()), 3);
            level.playSound(null, pos, SoundEvents.STONE_PLACE, SoundSource.BLOCKS, 0.6f, 0.7f);
            return;
        }
        StoneStationGrid.matchPottersBenchFacing(mask).ifPresent(facing ->
        {
            level.setBlock(pos, ModBlocks.IMPROVISED_POTTERS_BENCH.get().defaultBlockState()
                    .setValue(ImprovisedPottersBenchBlock.FACING, facing), 3);
            level.playSound(null, pos, SoundEvents.STONE_PLACE, SoundSource.BLOCKS, 0.6f, 0.75f);
        });
    }
}
