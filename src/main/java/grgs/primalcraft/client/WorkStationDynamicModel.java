package grgs.primalcraft.client;

import grgs.primalcraft.block.WorkStationLogs;
import grgs.primalcraft.block.WorkStationModelData;
import grgs.primalcraft.item.WorkStationBlockItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.client.model.data.ModelData;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Remaps oak_log / oak_log_top quads on the template model to any log's side/top sprites.
 */
public class WorkStationDynamicModel implements BakedModel
{
    private static final ResourceLocation OAK_SIDE_ID = new ResourceLocation("minecraft", "block/oak_log");
    private static final ResourceLocation OAK_TOP_ID = new ResourceLocation("minecraft", "block/oak_log_top");

    private final BakedModel template;
    private final Map<ResourceLocation, BakedModel> cache = new ConcurrentHashMap<>();
    private final ItemOverrides overrides;

    public WorkStationDynamicModel(BakedModel template)
    {
        this.template = template;
        this.overrides = new ItemOverrides()
        {
            @Override
            public BakedModel resolve(BakedModel original, ItemStack stack,
                                      net.minecraft.client.multiplayer.ClientLevel level,
                                      net.minecraft.world.entity.LivingEntity entity, int seed)
            {
                return WorkStationDynamicModel.this.forLog(WorkStationBlockItem.getLogId(stack));
            }
        };
    }

    public BakedModel forLog(ResourceLocation logId)
    {
        ResourceLocation key = logId != null ? logId : WorkStationLogs.DEFAULT_LOG_ID;
        return cache.computeIfAbsent(key, this::bake);
    }

    private BakedModel bake(ResourceLocation logId)
    {
        TextureAtlasSprite[] sprites = spritesFor(WorkStationLogs.fromId(logId));
        return new Remapped(template, sprites[0], sprites[1]);
    }

    private static TextureAtlasSprite[] spritesFor(Block log)
    {
        BlockState state = log.defaultBlockState();
        if (state.hasProperty(BlockStateProperties.AXIS))
        {
            state = state.setValue(BlockStateProperties.AXIS, Direction.Axis.Y);
        }
        else if (log instanceof RotatedPillarBlock && state.hasProperty(RotatedPillarBlock.AXIS))
        {
            state = state.setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        }
        BakedModel model = Minecraft.getInstance().getBlockRenderer().getBlockModel(state);
        RandomSource rand = RandomSource.create(0L);
        TextureAtlasSprite side = firstSprite(model, state, Direction.NORTH, rand);
        if (side == null)
        {
            side = model.getParticleIcon(ModelData.EMPTY);
        }
        TextureAtlasSprite top = firstSprite(model, state, Direction.UP, rand);
        if (top == null)
        {
            top = side;
        }
        return new TextureAtlasSprite[]{side, top};
    }

    @Nullable
    private static TextureAtlasSprite firstSprite(BakedModel model, BlockState state,
                                                  Direction face, RandomSource rand)
    {
        List<BakedQuad> quads = model.getQuads(state, face, rand, ModelData.EMPTY, null);
        return quads.isEmpty() ? null : quads.get(0).getSprite();
    }

    private static boolean isOakSide(TextureAtlasSprite sprite)
    {
        return sprite != null && OAK_SIDE_ID.equals(sprite.contents().name());
    }

    private static boolean isOakTop(TextureAtlasSprite sprite)
    {
        return sprite != null && OAK_TOP_ID.equals(sprite.contents().name());
    }

    @Override
    public @NotNull List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side,
                                             @NotNull RandomSource rand, @NotNull ModelData data,
                                             @Nullable RenderType renderType)
    {
        ResourceLocation logId = data.get(WorkStationModelData.LOG);
        if (logId == null)
        {
            logId = WorkStationLogs.DEFAULT_LOG_ID;
        }
        return forLog(logId).getQuads(state, side, rand, data, renderType);
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand)
    {
        return getQuads(state, side, rand, ModelData.EMPTY, null);
    }

    @Override
    public boolean useAmbientOcclusion()
    {
        return template.useAmbientOcclusion();
    }

    @Override
    public boolean isGui3d()
    {
        return true;
    }

    @Override
    public boolean usesBlockLight()
    {
        return template.usesBlockLight();
    }

    @Override
    public boolean isCustomRenderer()
    {
        return false;
    }

    @Override
    public TextureAtlasSprite getParticleIcon()
    {
        return template.getParticleIcon();
    }

    @Override
    public TextureAtlasSprite getParticleIcon(ModelData data)
    {
        ResourceLocation logId = data.get(WorkStationModelData.LOG);
        Block log = WorkStationLogs.fromId(logId != null ? logId : WorkStationLogs.DEFAULT_LOG_ID);
        return spritesFor(log)[0];
    }

    @Override
    public ItemOverrides getOverrides()
    {
        return overrides;
    }

    @Override
    public ItemTransforms getTransforms()
    {
        return template.getTransforms();
    }

    private final class Remapped implements BakedModel
    {
        private final List<BakedQuad> general;
        private final Map<Direction, List<BakedQuad>> faces = new ConcurrentHashMap<>();

        Remapped(BakedModel template, TextureAtlasSprite neoSide, TextureAtlasSprite neoTop)
        {
            this.general = remapList(template.getQuads(null, null, RandomSource.create(0L), ModelData.EMPTY, null),
                    neoSide, neoTop);
            for (Direction dir : Direction.values())
            {
                faces.put(dir, remapList(
                        template.getQuads(null, dir, RandomSource.create(0L), ModelData.EMPTY, null),
                        neoSide, neoTop));
            }
        }

        private static List<BakedQuad> remapList(List<BakedQuad> src,
                                                 TextureAtlasSprite neoSide, TextureAtlasSprite neoTop)
        {
            if (src.isEmpty())
            {
                return src;
            }
            List<BakedQuad> out = new ArrayList<>(src.size());
            for (BakedQuad quad : src)
            {
                TextureAtlasSprite sprite = quad.getSprite();
                if (isOakSide(sprite))
                {
                    out.add(retexture(quad, neoSide));
                }
                else if (isOakTop(sprite))
                {
                    out.add(retexture(quad, neoTop));
                }
                else
                {
                    out.add(quad);
                }
            }
            return Collections.unmodifiableList(out);
        }

        private static BakedQuad retexture(BakedQuad quad, TextureAtlasSprite neo)
        {
            TextureAtlasSprite old = quad.getSprite();
            int[] verts = quad.getVertices().clone();
            float oldU0 = old.getU0();
            float oldU1 = old.getU1();
            float oldV0 = old.getV0();
            float oldV1 = old.getV1();
            float uSpan = oldU1 - oldU0;
            float vSpan = oldV1 - oldV0;
            for (int i = 0; i < 4; i++)
            {
                int o = i * 8;
                float u = Float.intBitsToFloat(verts[o + 4]);
                float v = Float.intBitsToFloat(verts[o + 5]);
                float u16 = uSpan == 0 ? 0 : (u - oldU0) / uSpan * 16.0f;
                float v16 = vSpan == 0 ? 0 : (v - oldV0) / vSpan * 16.0f;
                verts[o + 4] = Float.floatToRawIntBits(neo.getU(u16));
                verts[o + 5] = Float.floatToRawIntBits(neo.getV(v16));
            }
            return new BakedQuad(verts, quad.getTintIndex(), quad.getDirection(), neo, quad.isShade());
        }

        @Override
        public @NotNull List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side,
                                                 @NotNull RandomSource rand, @NotNull ModelData data,
                                                 @Nullable RenderType renderType)
        {
            return side == null ? general : faces.getOrDefault(side, List.of());
        }

        @Override
        public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand)
        {
            return getQuads(state, side, rand, ModelData.EMPTY, null);
        }

        @Override
        public boolean useAmbientOcclusion()
        {
            return template.useAmbientOcclusion();
        }

        @Override
        public boolean isGui3d()
        {
            return true;
        }

        @Override
        public boolean usesBlockLight()
        {
            return template.usesBlockLight();
        }

        @Override
        public boolean isCustomRenderer()
        {
            return false;
        }

        @Override
        public TextureAtlasSprite getParticleIcon()
        {
            return general.isEmpty() ? template.getParticleIcon() : general.get(0).getSprite();
        }

        @Override
        public ItemOverrides getOverrides()
        {
            return ItemOverrides.EMPTY;
        }

        @Override
        public ItemTransforms getTransforms()
        {
            return template.getTransforms();
        }
    }
}
