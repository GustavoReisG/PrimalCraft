package grgs.primalcraft.knapping;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

import java.util.Map;

/**
 * Loads {@code data/<namespace>/knapping_patterns/*.json}.
 * Each file: {@code result} item id + {@code pixels} map of A1..P16 → 0|1.
 */
public final class KnappingPatternReloadListener extends SimpleJsonResourceReloadListener
{
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new Gson();
    public static final String FOLDER = "knapping_patterns";

    public KnappingPatternReloadListener()
    {
        super(GSON, FOLDER);
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager resourceManager,
                         ProfilerFiller profiler)
    {
        KnappingPatterns.clear();
        int loaded = 0;
        for (Map.Entry<ResourceLocation, JsonElement> entry : files.entrySet())
        {
            ResourceLocation id = entry.getKey();
            try
            {
                JsonObject root = entry.getValue().getAsJsonObject();
                if (!root.has("result") || !root.has("pixels"))
                {
                    LOGGER.warn("Knapping pattern {} missing result/pixels", id);
                    continue;
                }
                ResourceLocation itemId = new ResourceLocation(root.get("result").getAsString());
                Item item = ForgeRegistries.ITEMS.getValue(itemId);
                if (item == null)
                {
                    LOGGER.warn("Knapping pattern {} unknown result {}", id, itemId);
                    continue;
                }
                PixelGrid grid = PixelGrid.fromJsonPixels(root.getAsJsonObject("pixels"));
                KnappingPatterns.register(id.getPath(), grid, new ItemStack(item));
                loaded++;
            }
            catch (Exception e)
            {
                LOGGER.error("Failed to load knapping pattern {}", id, e);
            }
        }
        LOGGER.info("Loaded {} knapping pattern(s)", loaded);
    }
}
