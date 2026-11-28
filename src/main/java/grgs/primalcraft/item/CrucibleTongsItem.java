package grgs.primalcraft.item;

import grgs.primalcraft.block.ClayJarBlock;
import grgs.primalcraft.block.FiredClayJarBlock;
import grgs.primalcraft.block.ModBlocks;
import grgs.primalcraft.block.entity.FiredClayJarBlockEntity;
import grgs.primalcraft.pottery.ClayJarSize;
import grgs.primalcraft.pottery.JarMetal;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

/** Crucible tongs — pick up, carry, and place clay / fired clay jars. */
public class CrucibleTongsItem extends Item
{
    public static final String TAG_HELD_JAR = "HeldJar";

    private final ClayJarSize maxJarSize;

    public CrucibleTongsItem(ClayJarSize maxJarSize, Properties properties)
    {
        super(properties);
        this.maxJarSize = maxJarSize;
    }

    public ClayJarSize maxJarSize()
    {
        return maxJarSize;
    }

    /** Wooden tongs stop at small jars; iron tongs take every size. */
    public static boolean canCarry(ItemStack tongs, ItemStack jar)
    {
        if (!(tongs.getItem() instanceof CrucibleTongsItem item))
        {
            return false;
        }
        ClayJarSize size = jarSize(jar);
        return size != null && size.oreSlots() <= item.maxJarSize.oreSlots();
    }

    @Nullable
    public static ClayJarSize jarSize(ItemStack jar)
    {
        if (!(jar.getItem() instanceof BlockItem blockItem))
        {
            return null;
        }
        if (blockItem.getBlock() instanceof FiredClayJarBlock fired)
        {
            return fired.getJarSize();
        }
        if (blockItem.getBlock() instanceof ClayJarBlock clay
                && clay.getFiredBlock() instanceof FiredClayJarBlock fired)
        {
            return fired.getJarSize();
        }
        return null;
    }

    public static boolean isTongs(ItemStack stack)
    {
        return !stack.isEmpty() && stack.getItem() instanceof CrucibleTongsItem;
    }

    public static boolean hasHeldJar(ItemStack tongs)
    {
        return !getHeldJar(tongs).isEmpty();
    }

    public static ItemStack getHeldJar(ItemStack tongs)
    {
        if (!isTongs(tongs) || !tongs.hasTag())
        {
            return ItemStack.EMPTY;
        }
        CompoundTag tag = tongs.getTag();
        if (tag == null || !tag.contains(TAG_HELD_JAR, Tag.TAG_COMPOUND))
        {
            return ItemStack.EMPTY;
        }
        return ItemStack.of(tag.getCompound(TAG_HELD_JAR));
    }

    public static void setHeldJar(ItemStack tongs, ItemStack jar)
    {
        if (!isTongs(tongs))
        {
            return;
        }
        if (jar.isEmpty())
        {
            clearHeldJar(tongs);
            return;
        }
        ItemStack stored = jar.copy();
        stored.setCount(1);
        tongs.getOrCreateTag().put(TAG_HELD_JAR, stored.save(new CompoundTag()));
    }

    public static void clearHeldJar(ItemStack tongs)
    {
        CompoundTag tag = tongs.getTag();
        if (tag == null)
        {
            return;
        }
        tag.remove(TAG_HELD_JAR);
        if (tag.isEmpty())
        {
            tongs.setTag(null);
        }
    }

    /**
     * Moves one jar from {@code jarSource} onto empty tongs.
     * Mutates both stacks on client and server for prediction.
     */
    public static boolean tryAttach(Player player, ItemStack tongs, ItemStack jarSource)
    {
        if (!isTongs(tongs) || hasHeldJar(tongs) || !ClayJarItem.isJarItem(jarSource) || !canCarry(tongs, jarSource))
        {
            return false;
        }
        ItemStack one = jarSource.copy();
        one.setCount(1);
        setHeldJar(tongs, one);
        if (!player.getAbilities().instabuild)
        {
            jarSource.shrink(1);
        }
        if (!player.level().isClientSide)
        {
            player.level().playSound(null, player.blockPosition(), SoundEvents.ITEM_FRAME_ADD_ITEM,
                    SoundSource.PLAYERS, 0.6f, 1.1f);
        }
        return true;
    }

    public static boolean tryAttachFromOtherHand(Player player, InteractionHand jarHand)
    {
        ItemStack jar = player.getItemInHand(jarHand);
        InteractionHand other = jarHand == InteractionHand.MAIN_HAND
                ? InteractionHand.OFF_HAND
                : InteractionHand.MAIN_HAND;
        return tryAttach(player, player.getItemInHand(other), jar);
    }

    @Override
    public InteractionResult useOn(UseOnContext context)
    {
        ItemStack tongs = context.getItemInHand();
        ItemStack jar = getHeldJar(tongs);
        if (jar.isEmpty() || !(jar.getItem() instanceof BlockItem blockItem))
        {
            return InteractionResult.PASS;
        }
        BlockState clicked = context.getLevel().getBlockState(context.getClickedPos());
        if (clicked.is(ModBlocks.IMPROVISED_WORK_STATION.get())
                || clicked.is(ModBlocks.WORK_STATION.get())
                || clicked.is(ModBlocks.SMELTER.get()))
        {
            return InteractionResult.PASS;
        }

        UseOnContext placeContext = new UseOnContext(
                context.getLevel(),
                context.getPlayer(),
                context.getHand(),
                jar,
                new BlockHitResult(context.getClickLocation(), context.getClickedFace(),
                        context.getClickedPos(), context.isInside()));
        InteractionResult result = blockItem instanceof ClayJarItem clayJar
                ? clayJar.placeFromTongs(placeContext)
                : blockItem.place(new BlockPlaceContext(placeContext));
        Player player = context.getPlayer();
        if (result.consumesAction() && (player == null || !player.getAbilities().instabuild))
        {
            clearHeldJar(tongs);
        }
        return result;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand)
    {
        ItemStack tongs = player.getItemInHand(hand);
        if (hasHeldJar(tongs))
        {
            return InteractionResultHolder.pass(tongs);
        }
        InteractionHand other = hand == InteractionHand.MAIN_HAND
                ? InteractionHand.OFF_HAND
                : InteractionHand.MAIN_HAND;
        if (tryAttach(player, tongs, player.getItemInHand(other)))
        {
            return InteractionResultHolder.sidedSuccess(tongs, level.isClientSide);
        }
        return InteractionResultHolder.pass(tongs);
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack tongs, Slot slot, ClickAction action, Player player)
    {
        if (action != ClickAction.SECONDARY)
        {
            return false;
        }
        ItemStack inSlot = slot.getItem();
        if (!hasHeldJar(tongs) && tryAttach(player, tongs, inSlot))
        {
            slot.setChanged();
            return true;
        }
        if (hasHeldJar(tongs) && inSlot.isEmpty())
        {
            slot.set(getHeldJar(tongs));
            clearHeldJar(tongs);
            return true;
        }
        return false;
    }

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack tongs, ItemStack incoming, Slot slot,
                                            ClickAction action, Player player, SlotAccess access)
    {
        if (action != ClickAction.SECONDARY)
        {
            return false;
        }
        if (!hasHeldJar(tongs) && tryAttach(player, tongs, incoming))
        {
            return true;
        }
        if (hasHeldJar(tongs) && incoming.isEmpty())
        {
            access.set(getHeldJar(tongs));
            clearHeldJar(tongs);
            return true;
        }
        return false;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag)
    {
        ItemStack jar = getHeldJar(stack);
        if (jar.isEmpty())
        {
            return;
        }
        tooltip.add(Component.translatable("item.primalcraft.crucible_tongs.holding", jar.getHoverName())
                .withStyle(ChatFormatting.GRAY));
        CompoundTag be = BlockItem.getBlockEntityData(jar);
        if (be == null)
        {
            return;
        }
        JarMetal.byId(be.getString(FiredClayJarBlockEntity.TAG_METAL)).ifPresent(metal -> {
            int ore = Math.max(0, be.getInt(FiredClayJarBlockEntity.TAG_ORE_MB));
            int molten = Math.max(0, be.getInt(FiredClayJarBlockEntity.TAG_MOLTEN_MB));
            tooltip.add(Component.translatable("item.primalcraft.crucible_tongs.contents",
                            new ItemStack(metal.rawItem()).getHoverName(), ore, molten)
                    .withStyle(ChatFormatting.GOLD));
        });
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged)
    {
        return slotChanged || oldStack.getItem() != newStack.getItem();
    }

    @Override
    public void initializeClient(Consumer<net.minecraftforge.client.extensions.common.IClientItemExtensions> consumer)
    {
        grgs.primalcraft.client.CrucibleTongsClient.init(consumer);
    }
}
