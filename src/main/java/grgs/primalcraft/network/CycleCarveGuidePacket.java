package grgs.primalcraft.network;

import grgs.primalcraft.item.CarveGuide;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Client → server: set the carve-guide id on the held chisel (after sneak+scroll). */
public final class CycleCarveGuidePacket
{
    private final String guideId;

    public CycleCarveGuidePacket(String guideId)
    {
        this.guideId = guideId == null ? "" : guideId;
    }

    public static void encode(CycleCarveGuidePacket packet, FriendlyByteBuf buf)
    {
        buf.writeUtf(packet.guideId);
    }

    public static CycleCarveGuidePacket decode(FriendlyByteBuf buf)
    {
        return new CycleCarveGuidePacket(buf.readUtf());
    }

    public static void handle(CycleCarveGuidePacket packet, Supplier<NetworkEvent.Context> ctxSupplier)
    {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player == null)
            {
                return;
            }
            ItemStack stack = player.getMainHandItem();
            if (!CarveGuide.isChisel(stack))
            {
                return;
            }
            if (CarveGuide.find(packet.guideId).isEmpty())
            {
                return;
            }
            CarveGuide.setSelectedId(stack, packet.guideId);
            CarveGuide.find(packet.guideId).ifPresent(entry ->
                    player.displayClientMessage(
                            Component.translatable("message.primalcraft.carve_guide", entry.name()), true));
            player.inventoryMenu.broadcastChanges();
        });
        ctx.setPacketHandled(true);
    }
}
