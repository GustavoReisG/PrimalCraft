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

/**
 * Per-cell RGB from {@code textures/item/clay_mold.png} and {@code fired_clay_mold.png}
 * (A1 = texture 0,0 = top-left), matching {@link grgs.primalcraft.knapping.FlintShardCubeUVs}.
 */
public final class ClayMoldColors extends SimplePreparableReloadListener<ClayMoldColors.Prepared>
{
    private static final Logger LOGGER = LoggerFactory.getLogger(ClayMoldColors.class);

    private static final ResourceLocation CLAY_TEX =
            new ResourceLocation(PrimalCraft.MODID, "textures/item/clay_mold.png");
    private static final ResourceLocation FIRED_TEX =
            new ResourceLocation(PrimalCraft.MODID, "textures/item/fired_clay_mold.png");

    private static final int[] CLAY_R = new int[PixelGrid.COUNT];
    private static final int[] CLAY_G = new int[PixelGrid.COUNT];
    private static final int[] CLAY_B = new int[PixelGrid.COUNT];
    private static final int[] FIRED_R = new int[PixelGrid.COUNT];
    private static final int[] FIRED_G = new int[PixelGrid.COUNT];
    private static final int[] FIRED_B = new int[PixelGrid.COUNT];

    static
    {
        fillFallback(CLAY_R, CLAY_G, CLAY_B, 158, 164, 176);
        fillFallback(FIRED_R, FIRED_G, FIRED_B, 152, 94, 67);
    }

    private ClayMoldColors()
    {
    }

    public static ClayMoldColors listener()
    {
        return new ClayMoldColors();
    }

    public static int red(boolean fired, int col, int row)
    {
        return (fired ? FIRED_R : CLAY_R)[index(col, row)];
    }

    public static int green(boolean fired, int col, int row)
    {
        return (fired ? FIRED_G : CLAY_G)[index(col, row)];
    }

    public static int blue(boolean fired, int col, int row)
    {
        return (fired ? FIRED_B : CLAY_B)[index(col, row)];
    }

    private static int index(int col, int row)
    {
        return row * PixelGrid.SIZE + col;
    }

    private static void fillFallback(int[] r, int[] g, int[] b, int rv, int gv, int bv)
    {
        for (int i = 0; i < PixelGrid.COUNT; i++)
        {
            r[i] = rv;
            g[i] = gv;
            b[i] = bv;
        }
    }

    @Override
    protected Prepared prepare(ResourceManager resourceManager, ProfilerFiller profiler)
    {
        return new Prepared(
                readRgb(resourceManager, CLAY_TEX),
                readRgb(resourceManager, FIRED_TEX));
    }

    @Override
    protected void apply(Prepared prepared, ResourceManager resourceManager, ProfilerFiller profiler)
    {
        copy(prepared.clay(), CLAY_R, CLAY_G, CLAY_B);
        copy(prepared.fired(), FIRED_R, FIRED_G, FIRED_B);
        LOGGER.info("Clay mold per-pixel colors loaded (clay + fired)");
    }

    private static void copy(int[][] src, int[] r, int[] g, int[] b)
    {
        if (src == null)
        {
            return;
        }
        System.arraycopy(src[0], 0, r, 0, PixelGrid.COUNT);
        System.arraycopy(src[1], 0, g, 0, PixelGrid.COUNT);
        System.arraycopy(src[2], 0, b, 0, PixelGrid.COUNT);
    }

    /** @return {R[], G[], B[]} or null if missing */
    private static int[][] readRgb(ResourceManager resourceManager, ResourceLocation id)
    {
        Optional<Resource> opt = resourceManager.getResource(id);
        if (opt.isEmpty())
        {
            LOGGER.warn("Missing mold texture {}", id);
            return null;
        }
        try (InputStream in = opt.get().open(); NativeImage image = NativeImage.read(in))
        {
            int[] r = new int[PixelGrid.COUNT];
            int[] g = new int[PixelGrid.COUNT];
            int[] b = new int[PixelGrid.COUNT];
            int w = Math.max(1, image.getWidth());
            int h = Math.max(1, image.getHeight());
            for (int row = 0; row < PixelGrid.SIZE; row++)
            {
                for (int col = 0; col < PixelGrid.SIZE; col++)
                {
                    int sx = Math.min(w - 1, (col * w) / PixelGrid.SIZE);
                    int sy = Math.min(h - 1, (row * h) / PixelGrid.SIZE);
                    int abgr = image.getPixelRGBA(sx, sy);
                    int i = index(col, row);
                    r[i] = abgr & 0xFF;
                    g[i] = (abgr >> 8) & 0xFF;
                    b[i] = (abgr >> 16) & 0xFF;
                }
            }
            return new int[][]{r, g, b};
        }
        catch (Exception e)
        {
            LOGGER.warn("Failed to read mold texture {}", id, e);
            return null;
        }
    }

    public record Prepared(int[][] clay, int[][] fired)
    {
    }
}
