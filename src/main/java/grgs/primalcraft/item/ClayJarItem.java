package grgs.primalcraft.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Clay / fired jar item. Survival placement is only through {@link CrucibleTongsItem}.
 */
public class ClayJarItem extends BlockItem
{
    public ClayJarItem(Block block, Properties properties)
    {
        super(block, properties);
    }

    public static boolean isJarItem(ItemStack stack)
    {
        return !stack.isEmpty() && stack.getItem() instanceof ClayJarItem;
    }

    /** Used by tongs so survival placement does not go through {@link #useOn}. */
    public InteractionResult placeFromTongs(UseOnContext context)
    {
        return place(new BlockPlaceContext(context));
    }

    @Override
    public InteractionResult useOn(UseOnContext context)
    {
        Player player = context.getPlayer();
        if (player != null && CrucibleTongsItem.tryAttachFromOtherHand(player, context.getHand()))
        {
            return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
        }
        if (player != null && player.getAbilities().instabuild)
        {
            return super.useOn(context);
        }
        return InteractionResult.FAIL;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand)
    {
        if (CrucibleTongsItem.tryAttachFromOtherHand(player, hand))
        {
            return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
        }
        return InteractionResultHolder.fail(player.getItemInHand(hand));
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag)
    {
        tooltip.add(Component.translatable("item.primalcraft.clay_jar.requires_tongs"));
    }
}
