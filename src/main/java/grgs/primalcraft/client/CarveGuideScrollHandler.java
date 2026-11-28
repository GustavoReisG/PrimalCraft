package grgs.primalcraft.client;

import grgs.primalcraft.PrimalCraft;
import grgs.primalcraft.block.ClayBlock;
import grgs.primalcraft.block.FlintShardBlock;
import grgs.primalcraft.block.ImprovisedWorkStationBlock;
import grgs.primalcraft.block.ModBlocks;
import grgs.primalcraft.block.entity.ImprovisedWorkStationBlockEntity;
import grgs.primalcraft.item.CarveGuide;
import grgs.primalcraft.network.CycleCarveGuidePacket;
import grgs.primalcraft.network.ModNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jetbrains.annotations.Nullable;

@Mod.EventBusSubscriber(modid = PrimalCraft.MODID, value = Dist.CLIENT)
public final class CarveGuideScrollHandler
{
    private CarveGuideScrollHandler()
    {
    }

    @SubscribeEvent
    public static void onMouseScroll(InputEvent.MouseScrollingEvent event)
    {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        Level level = mc.level;
        if (player == null || level == null || mc.screen != null || !player.isShiftKeyDown())
        {
            return;
        }
        ItemStack held = player.getMainHandItem();
        if (!CarveGuide.isChisel(held))
        {
            return;
        }
        CarveGuide.Kind kind = lookKind(level, mc.hitResult);
        if (kind == null)
        {
            return;
        }
        int delta = event.getScrollDelta() > 0 ? -1 : 1;
        CarveGuide.cycle(held, kind, delta).ifPresent(entry -> {
            player.displayClientMessage(
                    Component.translatable("message.primalcraft.carve_guide", entry.name()), true);
            ModNetwork.CHANNEL.sendToServer(new CycleCarveGuidePacket(entry.id()));
        });
        event.setCanceled(true);
    }

    @Nullable
    public static CarveGuide.Kind lookKind(Level level, HitResult hit)
    {
        if (!(hit instanceof BlockHitResult blockHit) || blockHit.getType() != HitResult.Type.BLOCK)
        {
            return null;
        }
        BlockPos pos = blockHit.getBlockPos();
        BlockState state = level.getBlockState(pos);
        if (state.is(ModBlocks.CLAY_BLOCK.get()) && ClayBlock.isOnPottersBench(level, pos))
        {
            return CarveGuide.Kind.CLAY;
        }
        if (state.getBlock() instanceof FlintShardBlock)
        {
            return CarveGuide.Kind.FLINT;
        }
        if (state.getBlock() instanceof ImprovisedWorkStationBlock
                && level.getBlockEntity(pos) instanceof ImprovisedWorkStationBlockEntity iws
                && iws.hasKnapping())
        {
            return CarveGuide.Kind.FLINT;
        }
        if (state.getBlock() instanceof grgs.primalcraft.block.WorkStationBlock
                && level.getBlockEntity(pos) instanceof ImprovisedWorkStationBlockEntity ws
                && ws.hasKnapping())
        {
            return CarveGuide.Kind.FLINT;
        }
        return null;
    }
}
