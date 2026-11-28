package grgs.primalcraft.item;

import grgs.primalcraft.block.ImprovisedWorkStationBlock;
import grgs.primalcraft.block.ModBlocks;
import grgs.primalcraft.block.WorkStationBlock;
import grgs.primalcraft.block.entity.ImprovisedWorkStationBlockEntity;
import grgs.primalcraft.block.entity.WorkStationBlockEntity;
import grgs.primalcraft.knapping.PixelGrid;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Places a knappable flint plate onto an empty IWS or Work Station.
 */
public class FlintShardItem extends BlockItem
{
    public FlintShardItem(Properties properties)
    {
        super(ModBlocks.FLINT_PLATE.get(), properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context)
    {
        Level level = context.getLevel();
        BlockPos clicked = context.getClickedPos();
        BlockState state = level.getBlockState(clicked);
        boolean iws = state.is(ModBlocks.IMPROVISED_WORK_STATION.get());
        boolean ws = state.is(ModBlocks.WORK_STATION.get());
        if (!iws && !ws)
        {
            return InteractionResult.FAIL;
        }
        if (!(level.getBlockEntity(clicked) instanceof ImprovisedWorkStationBlockEntity station))
        {
            return InteractionResult.FAIL;
        }
        if (station.hasItem() || station.hasKnapping() || station.hasMold())
        {
            return InteractionResult.FAIL;
        }

        Player player = context.getPlayer();
        if (!level.isClientSide)
        {
            Direction facing = player != null
                    ? player.getDirection().getOpposite()
                    : Direction.NORTH;
            if (state.hasProperty(HorizontalDirectionalBlock.FACING))
            {
                level.setBlock(clicked, state.setValue(HorizontalDirectionalBlock.FACING, facing), 3);
            }
            if (level.getBlockEntity(clicked) instanceof ImprovisedWorkStationBlockEntity fresh)
            {
                CompoundTag beTag = getBlockEntityData(context.getItemInHand());
                CompoundTag pixels = null;
                if (beTag != null && beTag.contains(PixelGrid.TAG_PIXELS))
                {
                    pixels = beTag.getCompound(PixelGrid.TAG_PIXELS);
                }
                fresh.startKnapping(pixels);
            }
            if (player != null && !player.getAbilities().instabuild)
            {
                context.getItemInHand().shrink(1);
            }
            level.playSound(null, clicked, SoundEvents.STONE_PLACE, SoundSource.BLOCKS, 0.7f, 1.1f);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
