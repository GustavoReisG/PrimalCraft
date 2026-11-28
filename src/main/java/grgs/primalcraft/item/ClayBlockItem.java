package grgs.primalcraft.item;

import grgs.primalcraft.block.ModBlocks;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;

/** Places {@link grgs.primalcraft.block.ClayBlock} anywhere with a sturdy support. */
public class ClayBlockItem extends BlockItem
{
    public ClayBlockItem(Properties properties)
    {
        super(ModBlocks.CLAY_BLOCK.get(), properties);
    }

    @Override
    protected boolean canPlace(BlockPlaceContext context, BlockState state)
    {
        return super.canPlace(context, state);
    }
}
