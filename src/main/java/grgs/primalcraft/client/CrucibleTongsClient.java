package grgs.primalcraft.client;

import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;

/** Client hooks for crucible tongs (custom in-hand / GUI renderer). */
public final class CrucibleTongsClient
{
    private CrucibleTongsClient()
    {
    }

    public static void init(Consumer<IClientItemExtensions> consumer)
    {
        consumer.accept(new IClientItemExtensions()
        {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer()
            {
                return CrucibleTongsRenderer.getInstance();
            }
        });
    }
}
