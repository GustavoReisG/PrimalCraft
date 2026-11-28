package grgs.primalcraft.block;

import grgs.primalcraft.block.entity.GemCutterBlockEntity;
import grgs.primalcraft.block.entity.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.Nullable;

/**
 * Lapidary table: put a gem in the GUI, pick a part — cutting runs automatically.
 */
public class GemCutterBlock extends HorizontalDirectionalBlock implements EntityBlock
{
    public static final float TABLE_HEIGHT = 9.0f / 16.0f;

    /**
     * North-facing collision matching {@code gem_cutter.json} + spin disc bounds.
     * Built from the Blockbench groups (feet, legs, body, table, disc frame, cut base,
     * protection shell, and the spinning disc/axle).
     */
    private static final VoxelShape SHAPE_NORTH = buildShape(
            // PES
            Block.box(0, 0, 0, 6, 1, 6),
            Block.box(10, 0, 0, 16, 1, 6),
            Block.box(0, 0, 10, 6, 1, 16),
            Block.box(10, 0, 10, 16, 1, 16),
            // PERNAS
            Block.box(1, 1, 1, 5, 7, 5),
            Block.box(11, 1, 1, 15, 7, 5),
            Block.box(1, 1, 11, 5, 7, 15),
            Block.box(11, 1, 11, 15, 7, 15),
            // BASE INFERIOR / SUPERIOR
            Block.box(2, 1, 2, 14, 7, 14),
            Block.box(0, 7, 0, 16, 9, 16),
            // BASE DO DISCO
            Block.box(1, 9, 7, 3, 11, 14),
            Block.box(3, 9, 7, 13, 11, 8),
            Block.box(3, 9, 11, 13, 11, 14),
            Block.box(13, 9, 7, 15, 11, 14),
            // BASE DE CORTE
            Block.box(4, 9, 2, 12, 11, 7),
            // PROTECAO
            Block.box(2, 19, 12, 14, 20, 13),
            Block.box(1, 11, 12, 15, 19, 13),
            Block.box(3, 20, 12, 13, 21, 13),
            Block.box(5, 21, 12, 11, 22, 13),
            Block.box(5, 21, 7, 11, 22, 12),
            Block.box(11, 20, 7, 13, 21, 12),
            Block.box(2, 19, 7, 3, 20, 12),
            Block.box(13, 19, 7, 14, 20, 12),
            Block.box(14, 11, 7, 15, 19, 12),
            Block.box(1, 11, 7, 2, 19, 12),
            Block.box(3, 20, 7, 5, 21, 12)
            // Disco/eixo: sem hitbox (só visuais no BER)
    );

    private static final VoxelShape SHAPE_EAST = rotateShapeY(SHAPE_NORTH, 1);
    private static final VoxelShape SHAPE_SOUTH = rotateShapeY(SHAPE_NORTH, 2);
    private static final VoxelShape SHAPE_WEST = rotateShapeY(SHAPE_NORTH, 3);

    /**
     * Disc hub Z (local north-facing model).
     * Blade at z 9–10; axle is exactly 6/16 (z 8→14): 1/16 past the disc north face,
     * through the rear guard (z 12–13), and 1/16 past it — leaving 2/16 between disc and guard.
     * Blockstate + BER Y rotation keep this local layout for every facing.
     */
    public static final float DISC_HUB_Z = 9.5f / 16.0f;
    /** Gem rests on the cut base (north of the disc) and is pressed south into the blade. */
    public static final float GEM_REST_Z = 3.5f / 16.0f;
    /** Z where the gem meets the disc's north face while cutting. */
    public static final float GEM_CUT_Z = 8.5f / 16.0f;

    public GemCutterBlock()
    {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .strength(3.5f)
                .sound(SoundType.STONE)
                .noOcclusion());
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    private static VoxelShape buildShape(VoxelShape... parts)
    {
        VoxelShape shape = Shapes.empty();
        for (VoxelShape part : parts)
        {
            shape = Shapes.joinUnoptimized(shape, part, BooleanOp.OR);
        }
        return shape.optimize();
    }

    /** Rotate {@code times} × 90° clockwise around Y to match blockstate model {@code y} rotation. */
    private static VoxelShape rotateShapeY(VoxelShape shape, int times)
    {
        VoxelShape result = shape;
        for (int i = 0; i < times; i++)
        {
            VoxelShape[] next = {Shapes.empty()};
            result.forAllBoxes((minX, minY, minZ, maxX, maxY, maxZ) ->
                    next[0] = Shapes.or(next[0],
                            Shapes.box(1.0 - maxZ, minY, minX, 1.0 - minZ, maxY, maxX)));
            result = next[0];
        }
        return result.optimize();
    }

    private static VoxelShape shapeFor(Direction facing)
    {
        return switch (facing)
        {
            case EAST -> SHAPE_EAST;
            case SOUTH -> SHAPE_SOUTH;
            case WEST -> SHAPE_WEST;
            default -> SHAPE_NORTH;
        };
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(FACING);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context)
    {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public RenderShape getRenderShape(BlockState state)
    {
        return RenderShape.MODEL;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
    {
        return shapeFor(state.getValue(FACING));
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        return new GemCutterBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type)
    {
        if (level.isClientSide || type != ModBlockEntities.GEM_CUTTER.get())
        {
            return null;
        }
        return (lvl, pos, st, be) -> GemCutterBlockEntity.serverTick(lvl, pos, st, (GemCutterBlockEntity) be);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit)
    {
        if (!(level.getBlockEntity(pos) instanceof GemCutterBlockEntity cutter))
        {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer)
        {
            NetworkHooks.openScreen(serverPlayer, cutter, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving)
    {
        if (!state.is(newState.getBlock())
                && level.getBlockEntity(pos) instanceof GemCutterBlockEntity cutter)
        {
            Containers.dropContents(level, pos, cutter);
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }
}
