package grgs.primalcraft.client;

import com.mojang.blaze3d.platform.NativeImage;
import grgs.primalcraft.PrimalCraft;
import grgs.primalcraft.knapping.PixelGrid;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.util.Optional;

/** Per-cell RGB from {@code textures/item/obsidian_shard.png}. */
public final class ObsidianPlateColors extends SimplePreparableReloadListener<ObsidianPlateColors.Prepared>
{
    private static final Logger LOGGER = LoggerFactory.getLogger(ObsidianPlateColors.class);
    private static final ResourceLocation TEX =
            new ResourceLocation(PrimalCraft.MODID, "textures/item/obsidian_shard.png");

    public static final int[] RED = new int[PixelGrid.COUNT];
    public static final int[] GREEN = new int[PixelGrid.COUNT];
    public static final int[] BLUE = new int[PixelGrid.COUNT];
    public static final boolean[] PRESENT = new boolean[PixelGrid.COUNT];

    static
    {
        for (int i = 0; i < PixelGrid.COUNT; i++)
        {
            RED[i] = 18;
            GREEN[i] = 10;
            BLUE[i] = 28;
            PRESENT[i] = true;
        }
    }

    private ObsidianPlateColors()
    {
    }

    public static ObsidianPlateColors listener()
    {
        return new ObsidianPlateColors();
    }

    public record Prepared(int[] r, int[] g, int[] b, boolean[] present)
    {
    }

    @Override
    protected Prepared prepare(ResourceManager resourceManager, ProfilerFiller profiler)
    {
        int[] r = new int[PixelGrid.COUNT];
        int[] g = new int[PixelGrid.COUNT];
        int[] b = new int[PixelGrid.COUNT];
        boolean[] present = new boolean[PixelGrid.COUNT];
        Optional<Resource> res = resourceManager.getResource(TEX);
        if (res.isEmpty())
        {
            LOGGER.warn("Missing {}", TEX);
            return new Prepared(r, g, b, present);
        }
        try (InputStream in = res.get().open(); NativeImage image = NativeImage.read(in))
        {
            int w = Math.min(16, image.getWidth());
            int h = Math.min(16, image.getHeight());
            for (int y = 0; y < h; y++)
            {
                for (int x = 0; x < w; x++)
                {
                    int idx = y * PixelGrid.SIZE + x;
                    int abgr = image.getPixelRGBA(x, y);
                    int a = (abgr >>> 24) & 0xFF;
                    if (a < 16)
                    {
                        continue;
                    }
                    present[idx] = true;
                    r[idx] = abgr & 0xFF;
                    g[idx] = (abgr >>> 8) & 0xFF;
                    b[idx] = (abgr >>> 16) & 0xFF;
                }
            }
        }
        catch (Exception e)
        {
            LOGGER.error("Failed to load {}", TEX, e);
        }
        return new Prepared(r, g, b, present);
    }

    @Override
    protected void apply(Prepared prepared, ResourceManager resourceManager, ProfilerFiller profiler)
    {
        System.arraycopy(prepared.r(), 0, RED, 0, PixelGrid.COUNT);
        System.arraycopy(prepared.g(), 0, GREEN, 0, PixelGrid.COUNT);
        System.arraycopy(prepared.b(), 0, BLUE, 0, PixelGrid.COUNT);
        System.arraycopy(prepared.present(), 0, PRESENT, 0, PixelGrid.COUNT);
    }
}
