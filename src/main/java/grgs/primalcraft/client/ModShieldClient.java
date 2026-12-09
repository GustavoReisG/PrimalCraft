package grgs.primalcraft.client;

import grgs.primalcraft.item.ModShieldItem;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;

/** Shields use Blockbench JSON item models (no BEWLR). */
public final class ModShieldClient
{
    private ModShieldClient()
    {
    }

    @SuppressWarnings("unused")
    public static void init(Consumer<IClientItemExtensions> consumer, ModShieldItem item)
    {
        // Large + small: JSON models + textures.
    }
}
