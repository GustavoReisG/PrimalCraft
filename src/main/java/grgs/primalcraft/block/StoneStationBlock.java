package grgs.primalcraft.block;

import grgs.primalcraft.block.entity.ImprovisedWorkStationBlockEntity;
import grgs.primalcraft.block.entity.StoneStationBlockEntity;
import grgs.primalcraft.item.ModItems;
import grgs.primalcraft.util.ToolTiers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Stone Pile: filled cell-by-cell with small stones (4×4×4 grid). Cells are solid.
 * Exact bottom layer only → converts to Improvised Work Station.
 */
public class StoneStationBlock extends Block implements EntityBlock
{
    public StoneStationBlock()
    {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .strength(0.2f)
                .sound(SoundType.STONE)
                .noOcclusion());
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        return new StoneStationBlockEntity(pos, state);
    }

    @Override
    public RenderShape getRenderShape(BlockState state)
    {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
    {
        if (level.getBlockEntity(pos) instanceof StoneStationBlockEntity station)
        {
            VoxelShape shape = station.shape();
            if (!shape.isEmpty())
            {
                return shape;
            }
        }
        return Shapes.block();
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
    {
        if (level.getBlockEntity(pos) instanceof StoneStationBlockEntity station)
        {
            return station.shape();
        }
        return Shapes.empty();
    }

    @Override
    public VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos)
    {
        return Shapes.empty();
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving)
    {
        if (!state.is(newState.getBlock()))
        {
            super.onRemove(state, level, pos, newState, isMoving);
        }
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder)
    {
        List<ItemStack> drops = new ArrayList<>();
        ItemStack tool = builder.getParameter(LootContextParams.TOOL);
        if (tool == null || !ToolTiers.isFlintOrBetterPickaxe(tool))
        {
            return drops;
        }
        BlockEntity be = builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (be instanceof StoneStationBlockEntity station)
        {
            int count = Long.bitCount(station.getCellsMask());
            if (count > 0)
            {
                drops.add(new ItemStack(ModItems.SMALL_STONE.get(), count));
            }
        }
        return drops;
    }

    /**
     * Which station cell to fill from a click on any face (works in all directions).
     */
    @Nullable
    public static Placement resolvePlacement(Level level, BlockPos clickedPos, Direction face, Vec3 hit)
    {
        BlockState clicked = level.getBlockState(clickedPos);

        // Empty IWS grows like a pile: next pebble stays in this block (→ Stone Pile),
        // so overlay/preview must not jump to the neighbor above.
        if (clicked.is(ModBlocks.IMPROVISED_WORK_STATION.get()))
        {
            if (level.getBlockEntity(clickedPos) instanceof ImprovisedWorkStationBlockEntity iws
                    && (iws.hasItem() || iws.hasKnapping()))
            {
                return null;
            }
            Vec3 nudged = hit.add(face.getStepX() * 0.001D, face.getStepY() * 0.001D, face.getStepZ() * 0.001D);
            BlockPos inside = BlockPos.containing(nudged.x, nudged.y, nudged.z);
            if (inside.equals(clickedPos))
            {
                int[] cell = hitToCell(clickedPos, nudged);
                // Bottom layer is already full.
                if (cell[1] == 0)
                {
                    return null;
                }
                return new Placement(clickedPos, cell[0], cell[1], cell[2]);
            }
            BlockPos neighbor = clickedPos.relative(face);
            if (!canOccupy(level, neighbor))
            {
                return null;
            }
            int[] cell = faceHitToCell(face, hit, clickedPos);
            return new Placement(neighbor, cell[0], cell[1], cell[2]);
        }

        if (clicked.is(ModBlocks.STONE_PILE.get()))
        {
            // Push past the face so W↔E, S↔N, U↔D all select the cell beyond the surface.
            Vec3 nudged = hit.add(face.getStepX() * 0.001D, face.getStepY() * 0.001D, face.getStepZ() * 0.001D);
            BlockPos inside = BlockPos.containing(nudged.x, nudged.y, nudged.z);
            if (inside.equals(clickedPos))
            {
                int[] cell = hitToCell(clickedPos, nudged);
                return new Placement(clickedPos, cell[0], cell[1], cell[2]);
            }
            BlockPos neighbor = clickedPos.relative(face);
            if (!canOccupy(level, neighbor))
            {
                return null;
            }
            int[] cell = faceHitToCell(face, hit, clickedPos);
            return new Placement(neighbor, cell[0], cell[1], cell[2]);
        }

        // Solid support: place in the adjacent cell.
        BlockPos placePos = clickedPos.relative(face);
        if (!canOccupy(level, placePos))
        {
            return null;
        }
        int[] cell = faceHitToCell(face, hit, clickedPos);
        return new Placement(placePos, cell[0], cell[1], cell[2]);
    }

    private static boolean canOccupy(Level level, BlockPos pos)
    {
        BlockState state = level.getBlockState(pos);
        return state.isAir() || state.is(ModBlocks.STONE_PILE.get()) || state.canBeReplaced();
    }

    public static int[] hitToCell(BlockPos pos, Vec3 location)
    {
        double lx = Mth.clamp(location.x - pos.getX(), 0.0D, 0.999999D);
        double ly = Mth.clamp(location.y - pos.getY(), 0.0D, 0.999999D);
        double lz = Mth.clamp(location.z - pos.getZ(), 0.0D, 0.999999D);
        return new int[]{
                StoneStationGrid.axisToCell(lx),
                StoneStationGrid.axisToCell(ly),
                StoneStationGrid.axisToCell(lz)
        };
    }

    /**
     * Cell on the station that will sit against {@code clickedFace} of the support block.
     */
    public static int[] faceHitToCell(Direction clickedFace, Vec3 location, BlockPos clickedPos)
    {
        double lx = Mth.clamp(location.x - clickedPos.getX(), 0.0D, 0.999999D);
        double ly = Mth.clamp(location.y - clickedPos.getY(), 0.0D, 0.999999D);
        double lz = Mth.clamp(location.z - clickedPos.getZ(), 0.0D, 0.999999D);

        return switch (clickedFace)
        {
            case UP -> new int[]{
                    StoneStationGrid.axisToCell(lx),
                    0,
                    StoneStationGrid.axisToCell(lz)
            };
            case DOWN -> new int[]{
                    StoneStationGrid.axisToCell(lx),
                    StoneStationGrid.SIZE - 1,
                    StoneStationGrid.axisToCell(lz)
            };
            case NORTH -> new int[]{
                    StoneStationGrid.axisToCell(lx),
                    StoneStationGrid.axisToCell(ly),
                    StoneStationGrid.SIZE - 1
            };
            case SOUTH -> new int[]{
                    StoneStationGrid.axisToCell(lx),
                    StoneStationGrid.axisToCell(ly),
                    0
            };
            case WEST -> new int[]{
                    StoneStationGrid.SIZE - 1,
                    StoneStationGrid.axisToCell(ly),
                    StoneStationGrid.axisToCell(lz)
            };
            case EAST -> new int[]{
                    0,
                    StoneStationGrid.axisToCell(ly),
                    StoneStationGrid.axisToCell(lz)
            };
        };
    }

    public record Placement(BlockPos pos, int cx, int cy, int cz)
    {
    }
}
