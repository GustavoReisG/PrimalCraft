package grgs.primalcraft.client;

import grgs.primalcraft.PrimalCraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;

/** Client entry; BER + highlight live in {@link FlintShardRenderer}. */
@Mod.EventBusSubscriber(modid = PrimalCraft.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientModEvents
{
    private ClientModEvents()
    {
    }
}
