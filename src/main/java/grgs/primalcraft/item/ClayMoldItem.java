package grgs.primalcraft.item;

import grgs.primalcraft.block.ImprovisedWorkStationBlock;
import grgs.primalcraft.block.ModBlocks;
import grgs.primalcraft.block.entity.ImprovisedWorkStationBlockEntity;
import grgs.primalcraft.knapping.PixelGrid;
import grgs.primalcraft.pottery.ClayMoldType;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Blank or typed clay mold. Shape comes from the registered {@link ClayMoldType}, not item NBT.
 * Prefer placing onto an empty IWS; typed molds can also place as blocks.
 */
public class ClayMoldItem extends BlockItem
{
    /** World/BE save key only — never written to item stacks. */
    public static final String TAG_MOLD_TYPE = "MoldType";

    @Nullable
    private final ClayMoldType moldType;
    private final boolean fired;

    public ClayMoldItem(Block block, @Nullable ClayMoldType type, boolean fired, Properties properties)
    {
        super(block, properties);
        this.moldType = type;
        this.fired = fired;
    }

    @Nullable
    public ClayMoldType getMoldType()
    {
        return moldType;
    }

    public boolean isFired()
    {
        return fired;
    }

    public boolean isBlank()
    {
        return moldType == null && !fired;
    }

    /** Plate pixels for this registered item (full or cavities from type pattern). */
    public PixelGrid platePixels()
    {
        return ClayMoldType.platePixels(moldType);
    }

    /** Prefer item lang keys over the shared BlockItem block name. */
    @Override
    public String getDescriptionId()
    {
        return getOrCreateDescriptionId();
    }

    @Override
    public InteractionResult useOn(UseOnContext context)
    {
        Level level = context.getLevel();
        var clicked = context.getClickedPos();
        BlockState state = level.getBlockState(clicked);

        boolean onStation = state.is(ModBlocks.IMPROVISED_WORK_STATION.get())
                || state.is(ModBlocks.WORK_STATION.get());
        if (onStation
                && level.getBlockEntity(clicked) instanceof ImprovisedWorkStationBlockEntity iws
                && !iws.hasItem()
                && !iws.hasKnapping()
                && !iws.hasMold())
        {
            Player player = context.getPlayer();
            if (!level.isClientSide)
            {
                Direction facing = player != null
                        ? player.getDirection().getOpposite()
                        : Direction.NORTH;
                if (state.hasProperty(ImprovisedWorkStationBlock.FACING))
                {
                    level.setBlock(clicked, state.setValue(ImprovisedWorkStationBlock.FACING, facing), 3);
                }
                if (level.getBlockEntity(clicked) instanceof ImprovisedWorkStationBlockEntity fresh)
                {
                    fresh.startMold(moldType, fired);
                }
                if (player != null && !player.getAbilities().instabuild)
                {
                    context.getItemInHand().shrink(1);
                }
                level.playSound(null, clicked, SoundEvents.GRAVEL_PLACE, SoundSource.BLOCKS, 0.7f, 1.1f);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (isBlank())
        {
            return InteractionResult.FAIL;
        }
        return super.useOn(context);
    }
}
