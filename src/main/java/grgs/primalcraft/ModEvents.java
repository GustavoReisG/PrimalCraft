package grgs.primalcraft;

import grgs.primalcraft.block.FlintBlock;
import grgs.primalcraft.block.ModBlocks;
import grgs.primalcraft.block.StickBlock;
import grgs.primalcraft.item.KnifeItem;
import grgs.primalcraft.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = PrimalCraft.MODID)
public final class ModEvents
{
    private ModEvents()
    {
    }

    /**
     * Breaking grass with any knife drops natural fiber.
     */
    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event)
    {
        Player player = event.getPlayer();
        if (player == null || player.isCreative())
        {
            return;
        }
        BlockState state = event.getState();
        if (!isHarvestableGrass(state))
        {
            return;
        }
        ItemStack tool = player.getMainHandItem();
        if (!(tool.getItem() instanceof KnifeItem))
        {
            return;
        }
        Level level = player.level();
        if (level.isClientSide)
        {
            return;
        }
        BlockPos pos = event.getPos();
        ItemStack fiber = new ItemStack(ModItems.NATURAL_FIBER.get());
        ItemEntity drop = new ItemEntity(level,
                pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, fiber);
        drop.setDefaultPickUpDelay();
        level.addFreshEntity(drop);
        tool.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(player.getUsedItemHand()));
    }

    private static boolean isHarvestableGrass(BlockState state)
    {
        return state.is(Blocks.GRASS) || state.is(Blocks.TALL_GRASS)
                || state.is(Blocks.FERN) || state.is(Blocks.LARGE_FERN);
    }

    /**
     * Vanilla flint / stick place PrimalCraft ground blocks.
     */
    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event)
    {
        ItemStack stack = event.getItemStack();
        if (!stack.is(Items.FLINT) && !stack.is(Items.STICK))
        {
            return;
        }

        Player player = event.getEntity();
        Level level = event.getLevel();
        BlockHitResult hit = event.getHitVec();
        BlockPlaceContext context = new BlockPlaceContext(player, event.getHand(), stack, hit);
        BlockPos placePos = context.getClickedPos();

        BlockState toPlace;
        SoundType soundType;
        if (stack.is(Items.FLINT))
        {
            toPlace = ModBlocks.FLINT.get().getStateForPlacement(context);
            if (toPlace == null)
            {
                toPlace = ModBlocks.FLINT.get().defaultBlockState()
                        .setValue(FlintBlock.FACING, context.getHorizontalDirection().getOpposite());
            }
            soundType = SoundType.STONE;
        }
        else
        {
            toPlace = ModBlocks.STICK.get().getStateForPlacement(context);
            if (toPlace == null)
            {
                toPlace = ModBlocks.STICK.get().defaultBlockState()
                        .setValue(StickBlock.FACING, context.getHorizontalDirection().getOpposite());
            }
            soundType = SoundType.WOOD;
        }

        if (!context.canPlace() || !toPlace.canSurvive(level, placePos))
        {
            return;
        }

        if (!level.isClientSide)
        {
            level.setBlock(placePos, toPlace, 3);
            level.playSound(null, placePos, soundType.getPlaceSound(), SoundSource.BLOCKS,
                    (soundType.getVolume() + 1.0F) / 2.0F, soundType.getPitch() * 0.8F);
            if (!player.getAbilities().instabuild)
            {
                stack.shrink(1);
            }
        }

        player.swing(event.getHand(), true);
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
        event.setResult(Event.Result.ALLOW);
    }
}
