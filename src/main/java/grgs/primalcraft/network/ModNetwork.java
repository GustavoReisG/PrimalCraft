package grgs.primalcraft.network;

import grgs.primalcraft.PrimalCraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

public final class ModNetwork
{
    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(PrimalCraft.MODID, "main"),
            () -> PROTOCOL,
            PROTOCOL::equals,
            PROTOCOL::equals);

    private static int nextId = 0;

    private ModNetwork()
    {
    }

    public static void register()
    {
        CHANNEL.registerMessage(nextId++, CycleCarveGuidePacket.class,
                CycleCarveGuidePacket::encode,
                CycleCarveGuidePacket::decode,
                CycleCarveGuidePacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(nextId++, SelectGemCutterRecipePacket.class,
                SelectGemCutterRecipePacket::encode,
                SelectGemCutterRecipePacket::decode,
                SelectGemCutterRecipePacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }
}
