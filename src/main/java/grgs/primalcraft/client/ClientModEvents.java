package grgs.primalcraft.client;

import grgs.primalcraft.PrimalCraft;
import grgs.primalcraft.block.entity.ModBlockEntities;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Ensures client BER classes are loaded and registered. */
@Mod.EventBusSubscriber(modid = PrimalCraft.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientModEvents
{
    private ClientModEvents()
    {
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event)
    {
        event.registerBlockEntityRenderer(ModBlockEntities.FLINT_SHARD.get(), FlintShardRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.STONE_PILE.get(), StoneStationRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.IMPROVISED_WORK_STATION.get(),
                ImprovisedWorkStationRenderer::new);
    }
}
