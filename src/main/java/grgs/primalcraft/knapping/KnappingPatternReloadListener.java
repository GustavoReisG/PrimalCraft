package grgs.primalcraft.knapping;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Loads {@code data/<namespace>/knapping_patterns/*.png}.
 * White (luma ≥ 128) → solid 1, black → empty 0. Runtime form is {@link PixelGrid} / NBT.
 * <p>
 * File stem → result item in the same namespace
 * ({@code flint_pickaxe_head.png} → {@code primalcraft:flint_pickaxe_head}).
 * {@code flint_plate.png} is also the pristine starting shape on the IWS.
 */
public final class KnappingPatternReloadListener extends SimplePreparableReloadListener<List<KnappingPatternReloadListener.Prepared>>
{
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final String FOLDER = "knapping_patterns";
    public static final String FLINT_PLATE = "flint_plate";

    public record Prepared(String id, ResourceLocation itemId, PixelGrid grid)
    {
    }

    @Override
    protected List<Prepared> prepare(ResourceManager resourceManager, ProfilerFiller profiler)
    {
        List<Prepared> out = new ArrayList<>();
        Map<ResourceLocation, Resource> resources = resourceManager.listResources(FOLDER,
                loc -> loc.getPath().endsWith(".png"));
        for (Map.Entry<ResourceLocation, Resource> entry : resources.entrySet())
        {
            ResourceLocation fileId = entry.getKey();
            String path = fileId.getPath();
            String fileName = path.substring(path.lastIndexOf('/') + 1);
            if (!fileName.endsWith(".png"))
            {
                continue;
            }
            String stem = fileName.substring(0, fileName.length() - 4);
            ResourceLocation itemId = new ResourceLocation(fileId.getNamespace(), stem);
            try (InputStream in = entry.getValue().open(); NativeImage image = NativeImage.read(in))
            {
                out.add(new Prepared(stem, itemId, PixelGrid.fromMaskImage(image)));
            }
            catch (Exception e)
            {
                LOGGER.error("Failed to read knapping pattern {}", fileId, e);
            }
        }
        return out;
    }

    @Override
    protected void apply(List<Prepared> prepared, ResourceManager resourceManager, ProfilerFiller profiler)
    {
        KnappingPatterns.clear();
        PixelGrid plateShape = null;
        int loaded = 0;
        for (Prepared p : prepared)
        {
            if (FLINT_PLATE.equals(p.id()))
            {
                plateShape = p.grid();
            }
            Item item = ForgeRegistries.ITEMS.getValue(p.itemId());
            if (item == null)
            {
                // Mold cavity masks (e.g. flint_hammer_head) — grid only, not a knapping craft.
                KnappingPatterns.register(p.id(), p.grid(), ItemStack.EMPTY);
                LOGGER.info("Knapping pattern {} loaded as mold-only (no result item)", p.id());
                loaded++;
                continue;
            }
            KnappingPatterns.register(p.id(), p.grid(), new ItemStack(item));
            loaded++;
        }
        if (plateShape != null)
        {
            FlintShardShapes.setDefault(plateShape);
            LOGGER.info("Flint plate starting shape loaded from knapping_patterns/flint_plate.png");
        }
        else
        {
            LOGGER.warn("No knapping_patterns/flint_plate.png; using full-plate fallback for starting shape");
        }
        LOGGER.info("Loaded {} knapping pattern(s) from PNG masks", loaded);
    }
}
