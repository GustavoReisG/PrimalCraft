package grgs.primalcraft.item;

import grgs.primalcraft.block.ImprovisedWorkStationBlock;
import grgs.primalcraft.block.ModBlocks;
import grgs.primalcraft.block.entity.ImprovisedWorkStationBlockEntity;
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
import net.minecraft.world.level.block.state.BlockState;

/**
 * Places a knappable flint shard onto an empty Improvised Work Station only.
 * Pixel grid NBT is stored on the IWS (same format as the old flint_shard block entity).
 */
public class FlintShardItem extends BlockItem
{
    public FlintShardItem(Properties properties)
    {
        super(ModBlocks.FLINT_SHARD.get(), properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context)
    {
        Level level = context.getLevel();
        BlockPos clicked = context.getClickedPos();
        BlockState state = level.getBlockState(clicked);
        if (!state.is(ModBlocks.IMPROVISED_WORK_STATION.get()))
        {
            return InteractionResult.FAIL;
        }
        if (!(level.getBlockEntity(clicked) instanceof ImprovisedWorkStationBlockEntity iws))
        {
            return InteractionResult.FAIL;
        }
        if (iws.hasItem() || iws.hasKnapping())
        {
            return InteractionResult.FAIL;
        }

        Player player = context.getPlayer();
        if (!level.isClientSide)
        {
            Direction facing = player != null
                    ? player.getDirection().getOpposite()
                    : Direction.NORTH;
            level.setBlock(clicked, state.setValue(ImprovisedWorkStationBlock.FACING, facing), 3);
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
