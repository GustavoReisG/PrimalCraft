package grgs.primalcraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import grgs.primalcraft.PrimalCraft;
import grgs.primalcraft.block.FlintShardBlock;
import grgs.primalcraft.block.ImprovisedWorkStationBlock;
import grgs.primalcraft.block.WorkStationBlock;
import grgs.primalcraft.block.entity.FlintShardBlockEntity;
import grgs.primalcraft.block.entity.ImprovisedWorkStationBlockEntity;
import grgs.primalcraft.block.entity.WorkStationBlockEntity;
import grgs.primalcraft.knapping.FlintShardCubeUVs;
import grgs.primalcraft.knapping.KnappingMaterial;
import grgs.primalcraft.knapping.PixelGrid;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHighlightEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * Cubes use per-cell RGB from {@link FlintShardCubeUVs} (flint_plate.png 1:1)
 * times a white atlas sprite — no flint atlas bleed.
 * Down face at y=0, up face at y=1/16.
 * Outline uses the same world transform as rendering.
 */
public class FlintShardRenderer implements BlockEntityRenderer<FlintShardBlockEntity>
{
    /** White sprite so vertex RGB fully controls the color. */
    private static final Material WHITE = new Material(
            TextureAtlas.LOCATION_BLOCKS,
            new ResourceLocation("minecraft", "block/white_concrete"));

    private static final float HEIGHT = 1.0f / 16.0f;

    public FlintShardRenderer(BlockEntityRendererProvider.Context context)
    {
    }

    @Override
    public void render(FlintShardBlockEntity entity, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay)
    {
        BlockState state = entity.getBlockState();
        if (!(state.getBlock() instanceof FlintShardBlock))
        {
            return;
        }
        Direction facing = state.getValue(FlintShardBlock.FACING);
        renderPixels(entity.getPixels(), facing, 0.0f, poseStack, buffer, packedLight, packedOverlay);
    }

    /** Shared knapping slab draw (IWS uses yOffset = platform height). */
    public static void renderPixels(PixelGrid pixels, Direction facing, float yOffset,
                                    PoseStack poseStack, MultiBufferSource buffer,
                                    int packedLight, int packedOverlay)
    {
        renderPixels(pixels, facing, yOffset, poseStack, buffer, packedLight, packedOverlay,
                KnappingMaterial.FLINT);
    }

    public static void renderPixels(PixelGrid pixels, Direction facing, float yOffset,
                                    PoseStack poseStack, MultiBufferSource buffer,
                                    int packedLight, int packedOverlay, KnappingMaterial material)
    {
        TextureAtlasSprite sprite = WHITE.sprite();
        float u0 = sprite.getU0();
        float u1 = sprite.getU1();
        float v0 = sprite.getV0();
        float v1 = sprite.getV1();
        VertexConsumer consumer = WHITE.buffer(buffer, RenderType::entitySolid);
        boolean obsidian = material == KnappingMaterial.OBSIDIAN;

        poseStack.pushPose();
        Matrix4f pose = poseStack.last().pose();
        Matrix3f normal = poseStack.last().normal();

        for (int row = 0; row < PixelGrid.SIZE; row++)
        {
            for (int col = 0; col < PixelGrid.SIZE; col++)
            {
                if (!pixels.get(col, row))
                {
                    continue;
                }
                int idx = FlintShardCubeUVs.index(col, row);
                int r;
                int g;
                int b;
                if (obsidian)
                {
                    if (ObsidianPlateColors.PRESENT[idx])
                    {
                        r = ObsidianPlateColors.RED[idx];
                        g = ObsidianPlateColors.GREEN[idx];
                        b = ObsidianPlateColors.BLUE[idx];
                    }
                    else
                    {
                        r = 18;
                        g = 10;
                        b = 28;
                    }
                }
                else if (FlintShardCubeUVs.PRESENT[idx])
                {
                    r = FlintShardCubeUVs.RED[idx];
                    g = FlintShardCubeUVs.GREEN[idx];
                    b = FlintShardCubeUVs.BLUE[idx];
                }
                else
                {
                    r = 70;
                    g = 68;
                    b = 75;
                }
                boolean towardNorth = !pixels.get(col, row + 1);
                boolean towardSouth = !pixels.get(col, row - 1);
                boolean west = !pixels.get(col - 1, row);
                boolean east = !pixels.get(col + 1, row);
                renderCell(consumer, pose, normal, facing, col, row, yOffset, u0, v0, u1, v1, r, g, b,
                        towardNorth, towardSouth, west, east, packedLight, packedOverlay);
            }
        }

        poseStack.popPose();
    }

    private static void renderCell(VertexConsumer consumer, Matrix4f pose, Matrix3f normal,
                                   Direction facing, int col, int row, float yOffset,
                                   float u0, float v0, float u1, float v1,
                                   int red, int green, int blue,
                                   boolean drawNorth, boolean drawSouth, boolean drawWest, boolean drawEast,
                                   int light, int overlay)
    {
        float[] w = FlintShardBlock.localCellToWorld(facing, col, row);
        float x0 = w[0];
        float x1 = w[1];
        float z0 = w[2];
        float z1 = w[3];
        float y0 = yOffset;
        float y1 = yOffset + HEIGHT;

        boolean wN;
        boolean wS;
        boolean wW;
        boolean wE;
        switch (facing)
        {
            case SOUTH ->
            {
                wN = drawSouth;
                wS = drawNorth;
                wW = drawEast;
                wE = drawWest;
            }
            case WEST ->
            {
                wN = drawEast;
                wS = drawWest;
                wW = drawNorth;
                wE = drawSouth;
            }
            case EAST ->
            {
                wN = drawWest;
                wS = drawEast;
                wW = drawSouth;
                wE = drawNorth;
            }
            default ->
            {
                wN = drawNorth;
                wS = drawSouth;
                wW = drawWest;
                wE = drawEast;
            }
        }

        // Face de baixo / cima na plataforma (yOffset).
        float yDown = y0;
        float yUp = y1;

        // UP (+Y): CCW vista de cima
        quad(consumer, pose, normal, x0, yUp, z0, x0, yUp, z1, x1, yUp, z1, x1, yUp, z0, u0, v0, u1, v1, red, green, blue, light, overlay, 0, 1, 0);
        // DOWN (-Y): CCW vista de baixo
        quad(consumer, pose, normal, x0, yDown, z0, x1, yDown, z0, x1, yDown, z1, x0, yDown, z1, u0, v0, u1, v1, red, green, blue, light, overlay, 0, -1, 0);
        if (wN)
        {
            quad(consumer, pose, normal, x1, yDown, z0, x0, yDown, z0, x0, yUp, z0, x1, yUp, z0, u0, v1, u1, v0, red, green, blue, light, overlay, 0, 0, -1);
        }
        if (wS)
        {
            quad(consumer, pose, normal, x0, yDown, z1, x1, yDown, z1, x1, yUp, z1, x0, yUp, z1, u0, v1, u1, v0, red, green, blue, light, overlay, 0, 0, 1);
        }
        if (wW)
        {
            quad(consumer, pose, normal, x0, yDown, z0, x0, yDown, z1, x0, yUp, z1, x0, yUp, z0, u0, v1, u1, v0, red, green, blue, light, overlay, -1, 0, 0);
        }
        if (wE)
        {
            quad(consumer, pose, normal, x1, yDown, z1, x1, yDown, z0, x1, yUp, z0, x1, yUp, z1, u0, v1, u1, v0, red, green, blue, light, overlay, 1, 0, 0);
        }
    }

    private static void quad(VertexConsumer consumer, Matrix4f pose, Matrix3f normal,
                             float x1, float y1, float z1,
                             float x2, float y2, float z2,
                             float x3, float y3, float z3,
                             float x4, float y4, float z4,
                             float u0, float v0, float u1, float v1,
                             int red, int green, int blue,
                             int light, int overlay,
                             float nx, float ny, float nz)
    {
        vertex(consumer, pose, normal, x1, y1, z1, u0, v0, red, green, blue, light, overlay, nx, ny, nz);
        vertex(consumer, pose, normal, x2, y2, z2, u1, v0, red, green, blue, light, overlay, nx, ny, nz);
        vertex(consumer, pose, normal, x3, y3, z3, u1, v1, red, green, blue, light, overlay, nx, ny, nz);
        vertex(consumer, pose, normal, x4, y4, z4, u0, v1, red, green, blue, light, overlay, nx, ny, nz);
    }

    private static void vertex(VertexConsumer consumer, Matrix4f pose, Matrix3f normal,
                               float x, float y, float z, float u, float v,
                               int red, int green, int blue,
                               int light, int overlay, float nx, float ny, float nz)
    {
        consumer.vertex(pose, x, y, z)
                .color(red, green, blue, 255)
                .uv(u, v)
                .overlayCoords(overlay)
                .uv2(light)
                .normal(normal, nx, ny, nz)
                .endVertex();
    }

    @Mod.EventBusSubscriber(modid = PrimalCraft.MODID, value = Dist.CLIENT)
    public static final class ForgeBus
    {
        @SubscribeEvent(priority = EventPriority.HIGHEST)
        public static void onHighlight(RenderHighlightEvent.Block event)
        {
            BlockHitResult hit = event.getTarget();
            BlockPos pos = hit.getBlockPos();
            Level level = event.getCamera().getEntity().level();
            BlockState state = level.getBlockState(pos);

            Direction facing;
            int[] pixel;
            VoxelShape shape;

            if (state.getBlock() instanceof FlintShardBlock)
            {
                if (!(level.getBlockEntity(pos) instanceof FlintShardBlockEntity shard))
                {
                    return;
                }
                facing = state.getValue(FlintShardBlock.FACING);
                pixel = FlintShardBlock.hitToPixel(facing, hit.getLocation(), pos, shard);
                if (pixel == null || !shard.hasPixel(pixel[0], pixel[1]))
                {
                    event.setCanceled(true);
                    return;
                }
                shape = FlintShardBlock.singlePixelShape(pixel[0], pixel[1], facing, 0.0D);
            }
            else if (state.getBlock() instanceof ImprovisedWorkStationBlock
                    && level.getBlockEntity(pos) instanceof ImprovisedWorkStationBlockEntity iws
                    && iws.hasKnapping())
            {
                facing = state.getValue(ImprovisedWorkStationBlock.FACING);
                pixel = FlintShardBlock.hitToPixel(facing, hit.getLocation(), pos, iws::hasKnappingPixel);
                if (pixel == null || !iws.hasKnappingPixel(pixel[0], pixel[1]))
                {
                    return;
                }
                event.setCanceled(true);
                shape = FlintShardBlock.singlePixelShape(pixel[0], pixel[1], facing,
                        ImprovisedWorkStationBlock.PLATFORM_HEIGHT);
            }
            else if (state.getBlock() instanceof WorkStationBlock
                    && level.getBlockEntity(pos) instanceof WorkStationBlockEntity ws
                    && ws.hasKnapping())
            {
                facing = state.getValue(WorkStationBlock.FACING);
                pixel = FlintShardBlock.hitToPixel(facing, hit.getLocation(), pos, ws::hasKnappingPixel);
                if (pixel == null || !ws.hasKnappingPixel(pixel[0], pixel[1]))
                {
                    return;
                }
                event.setCanceled(true);
                shape = FlintShardBlock.singlePixelShape(pixel[0], pixel[1], facing,
                        WorkStationBlock.SURFACE_HEIGHT);
            }
            else
            {
                return;
            }

            event.setCanceled(true);
            Vec3 cam = event.getCamera().getPosition();
            PoseStack pose = event.getPoseStack();
            VertexConsumer lines = event.getMultiBufferSource().getBuffer(RenderType.lines());
            PoseStack.Pose matrix = pose.last();
            double ox = pos.getX() - cam.x;
            double oy = pos.getY() - cam.y;
            double oz = pos.getZ() - cam.z;
            shape.forAllEdges((x0, y0, z0, x1, y1, z1) ->
            {
                float dx = (float) (x1 - x0);
                float dy = (float) (y1 - y0);
                float dz = (float) (z1 - z0);
                float len = Mth.sqrt(dx * dx + dy * dy + dz * dz);
                if (len < 1.0e-6f)
                {
                    return;
                }
                dx /= len;
                dy /= len;
                dz /= len;
                lines.vertex(matrix.pose(), (float) (x0 + ox), (float) (y0 + oy), (float) (z0 + oz))
                        .color(0f, 0f, 0f, 0.4f)
                        .normal(matrix.normal(), dx, dy, dz)
                        .endVertex();
                lines.vertex(matrix.pose(), (float) (x1 + ox), (float) (y1 + oy), (float) (z1 + oz))
                        .color(0f, 0f, 0f, 0.4f)
                        .normal(matrix.normal(), dx, dy, dz)
                        .endVertex();
            });
        }
    }
}
