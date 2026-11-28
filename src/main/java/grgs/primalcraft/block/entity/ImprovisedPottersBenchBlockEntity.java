package grgs.primalcraft.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Improvised Potter's Bench: stone pedestal that supports workable clay above. */
public class ImprovisedPottersBenchBlockEntity extends BlockEntity
{
    public ImprovisedPottersBenchBlockEntity(BlockPos pos, BlockState state)
    {
        super(ModBlockEntities.IMPROVISED_POTTERS_BENCH.get(), pos, state);
    }
}
