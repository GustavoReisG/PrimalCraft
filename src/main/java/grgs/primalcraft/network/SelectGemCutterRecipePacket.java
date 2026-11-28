package grgs.primalcraft.network;

import grgs.primalcraft.block.entity.GemCutterBlockEntity;
import grgs.primalcraft.inventory.GemCutterMenu;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public final class SelectGemCutterRecipePacket
{
    private final int recipeIndex;

    public SelectGemCutterRecipePacket(int recipeIndex)
    {
        this.recipeIndex = recipeIndex;
    }

    public static void encode(SelectGemCutterRecipePacket packet, FriendlyByteBuf buf)
    {
        buf.writeVarInt(packet.recipeIndex);
    }

    public static SelectGemCutterRecipePacket decode(FriendlyByteBuf buf)
    {
        return new SelectGemCutterRecipePacket(buf.readVarInt());
    }

    public static void handle(SelectGemCutterRecipePacket packet, Supplier<NetworkEvent.Context> ctxSupplier)
    {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player == null || !(player.containerMenu instanceof GemCutterMenu menu))
            {
                return;
            }
            GemCutterBlockEntity cutter = menu.getCutter();
            if (cutter.stillValid(player))
            {
                cutter.setSelectedRecipe(packet.recipeIndex);
            }
        });
        ctx.setPacketHandled(true);
    }
}
