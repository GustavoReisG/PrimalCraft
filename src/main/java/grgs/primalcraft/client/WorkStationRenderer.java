package grgs.primalcraft.client;

import com.mojang.blaze3d.vertex.PoseStack;
import grgs.primalcraft.block.WorkStationBlock;
import grgs.primalcraft.block.entity.WorkStationBlockEntity;
import grgs.primalcraft.item.CarveGuide;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Surface: knapping / mold / full-size flat item stacks. */
public class WorkStationRenderer implements BlockEntityRenderer<WorkStationBlockEntity>
{
    private final ItemRenderer itemRenderer;

    public WorkStationRenderer(BlockEntityRendererProvider.Context context)
    {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(WorkStationBlockEntity entity, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay)
    {
        BlockState state = entity.getBlockState();
        Direction facing = state.hasProperty(WorkStationBlock.FACING)
                ? state.getValue(WorkStationBlock.FACING)
                : Direction.NORTH;
        int itemLight = surfaceLight(entity.getLevel(), entity.getBlockPos(), packedLight);
        float y = WorkStationBlock.SURFACE_HEIGHT;

        if (entity.hasKnapping() && entity.getKnappingPixels() != null)
        {
            FlintShardRenderer.renderPixels(entity.getKnappingPixels(), facing, y,
                    poseStack, buffer, itemLight, packedOverlay, entity.getKnappingMaterial());
            if (CarveGuideRenderer.holdingChisel())
            {
                CarveGuide.getSelected(CarveGuideRenderer.heldChisel(), CarveGuide.Kind.FLINT).ifPresent(guide ->
                {
                    if (guide.flintPixels() != null)
                    {
                        CarveGuideRenderer.renderFlintGuide(guide.flintPixels(), facing, y,
                                poseStack, buffer, itemLight);
                    }
                });
            }
            return;
        }

        if (entity.hasMold() && entity.getMoldPixels() != null)
        {
            ClayMoldRenderer.renderPixels(entity.getMoldPixels(), facing, y, entity.isMoldFired(),
                    poseStack, buffer, itemLight, packedOverlay);
            ImprovisedWorkStationRenderer.renderMoldExtras(entity, facing, y, poseStack, buffer,
                    itemLight, packedOverlay);
            return;
        }

        ImprovisedWorkStationRenderer.renderFlatStacks(this.itemRenderer, entity.getItems(), facing, y,
                poseStack, buffer, itemLight, packedOverlay);
    }

    private static int surfaceLight(Level level, net.minecraft.core.BlockPos pos, int packedLight)
    {
        if (level == null)
        {
            return packedLight;
        }
        int above = LevelRenderer.getLightColor(level, pos.above());
        int block = Math.max(LightTexture.block(packedLight), LightTexture.block(above));
        int sky = Math.max(LightTexture.sky(packedLight), LightTexture.sky(above));
        block = Math.min(15, block + 3);
        sky = Math.min(15, Math.max(sky, 10));
        return LightTexture.pack(block, sky);
    }
}
