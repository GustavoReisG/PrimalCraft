package grgs.primalcraft.knapping;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.slf4j.Logger;

import java.util.Map;

/**
 * Loads {@code data/<namespace>/pixel_shapes/*.json}.
 * Expected: {@code flint_shard.json} with {@code pixels} A1..P16 → 0|1.
 */
public final class PixelShapeReloadListener extends SimpleJsonResourceReloadListener
{
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new Gson();
    public static final String FOLDER = "pixel_shapes";
    public static final String FLINT_SHARD = "flint_shard";

    public PixelShapeReloadListener()
    {
        super(GSON, FOLDER);
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager resourceManager,
                         ProfilerFiller profiler)
    {
        boolean found = false;
        for (Map.Entry<ResourceLocation, JsonElement> entry : files.entrySet())
        {
            if (!FLINT_SHARD.equals(entry.getKey().getPath()))
            {
                continue;
            }
            try
            {
                JsonObject root = entry.getValue().getAsJsonObject();
                if (!root.has("pixels"))
                {
                    LOGGER.warn("Pixel shape {} missing pixels", entry.getKey());
                    continue;
                }
                PixelGrid grid = PixelGrid.fromJsonPixels(root.getAsJsonObject("pixels"));
                FlintShardShapes.setDefault(grid);
                found = true;
                LOGGER.info("Loaded flint shard pixel shape from {}", entry.getKey());
            }
            catch (Exception e)
            {
                LOGGER.error("Failed to load pixel shape {}", entry.getKey(), e);
            }
        }
        if (!found)
        {
            LOGGER.warn("No pixel_shapes/flint_shard.json found; using built-in fallback");
        }
    }
}
