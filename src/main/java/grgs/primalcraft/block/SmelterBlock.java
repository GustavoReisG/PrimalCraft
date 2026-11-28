package grgs.primalcraft.block;

import grgs.primalcraft.block.entity.SmelterBlockEntity;
import grgs.primalcraft.item.CrucibleTongsItem;
import grgs.primalcraft.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.network.NetworkHooks;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;

/**
 * Smelter multiblock, 3 wide, 2 deep and 2 tall. The placed block is the master
 * and renders the model; the other parts are invisible and hold the outer hitbox
 * so the sides cannot be walked or mined through.
 */
public class SmelterBlock extends HorizontalDirectionalBlock implements EntityBlock
{
    public static final IntegerProperty INDEX = IntegerProperty.create("index", 0, 11);
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    /** Placed block: local x 0, y 0, z 0. */
    public static final int MASTER_INDEX = 1;

    private static final int SIZE_X = 3;
    private static final int SIZE_Z = 2;
    private static final int SIZE_Y = 2;
    private static final int PART_COUNT = SIZE_X * SIZE_Z * SIZE_Y;

    /**
     * Every cube of the model, in pixels, facing north.
     * The hitbox is this contour, not a solid cell.
     */
    private static final double[][] MODEL_BOXES = {
            {-8, 16, 6, 8, 17, 14},
            {8, 16, 6, 24, 17, 14},
            {15, 14, 14, 16, 15, 30},
            {13, 14, 14, 14, 15, 30},
            {11, 14, 14, 12, 15, 30},
            {9, 14, 14, 10, 15, 30},
            {7, 14, 14, 8, 15, 30},
            {5, 14, 14, 6, 15, 30},
            {3, 14, 14, 4, 15, 30},
            {1, 14, 14, 2, 15, 30},
            {0, 7, 6, 1, 9, 14},
            {0, 9, 6, 2, 11, 14},
            {0, 11, 6, 3, 12, 14},
            {0, 12, 6, 4, 13, 14},
            {0, 13, 6, 6, 14, 14},
            {15, 7, 6, 16, 9, 14},
            {14, 9, 6, 16, 11, 14},
            {13, 11, 6, 16, 12, 14},
            {12, 12, 6, 16, 13, 14},
            {10, 13, 6, 16, 14, 14},
            {0, 0, 30, 16, 16, 32},
            {0, 16, 30, 16, 24, 32},
            {1, 24, 30, 15, 26, 32},
            {3, 26, 30, 13, 28, 32},
            {5, 28, 30, 11, 30, 32},
            {0, 30, 14, 16, 32, 30},
            {-8, 16, 14, 0, 24, 30},
            {0, 24, 14, 1, 26, 30},
            {-7, 24, 14, 0, 26, 30},
            {0, 26, 14, 3, 28, 30},
            {-5, 26, 14, 0, 28, 30},
            {0, 28, 14, 5, 30, 30},
            {-3, 28, 14, 0, 30, 30},
            {16, 16, 14, 24, 24, 30},
            {16, 24, 14, 23, 26, 30},
            {15, 24, 14, 16, 26, 30},
            {16, 26, 14, 21, 28, 30},
            {13, 26, 14, 16, 28, 30},
            {16, 28, 14, 19, 30, 30},
            {11, 28, 14, 16, 30, 30},
            {0, 0, 14, 16, 2, 30},
            {0, 0, 6, 16, 2, 14},
            {-8, 0, 14, 0, 16, 30},
            {16, 0, 14, 24, 16, 30},
            {0, 14, 6, 16, 16, 14},
            {16, 0, 6, 24, 16, 14},
            {-8, 0, 6, 0, 16, 14}
    };

    private static final VoxelShape SOLID_NORTH = buildSolidNorth();
    private static final VoxelShape SOLID_SOUTH = rotateShapeY(SOLID_NORTH, 180);
    private static final VoxelShape SOLID_WEST = rotateShapeY(SOLID_NORTH, 270);
    private static final VoxelShape SOLID_EAST = rotateShapeY(SOLID_NORTH, 90);
    private static final VoxelShape[] SHAPES_NORTH = buildPartShapes(SOLID_NORTH, Direction.NORTH);
    private static final VoxelShape[] SHAPES_SOUTH = buildPartShapes(SOLID_SOUTH, Direction.SOUTH);
    private static final VoxelShape[] SHAPES_WEST = buildPartShapes(SOLID_WEST, Direction.WEST);
    private static final VoxelShape[] SHAPES_EAST = buildPartShapes(SOLID_EAST, Direction.EAST);

    private static boolean clearingStructure;

    public SmelterBlock()
    {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.COLOR_ORANGE)
                .strength(3.5f)
                .sound(SoundType.STONE)
                .noOcclusion()
                .lightLevel(state -> state.getValue(INDEX) == MASTER_INDEX
                        ? (state.getValue(LIT) ? 15 : 8)
                        : 0));
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(INDEX, MASTER_INDEX)
                .setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        builder.add(FACING, INDEX, LIT);
    }

    public static boolean isMaster(BlockState state)
    {
        return state.getValue(INDEX) == MASTER_INDEX;
    }

    public static BlockPos getMasterPos(BlockPos pos, BlockState state)
    {
        if (isMaster(state))
        {
            return pos;
        }
        return pos.subtract(indexToOffset(state.getValue(INDEX), state.getValue(FACING)));
    }

    /** Offset from the master to this part, rotated with the facing. */
    public static BlockPos indexToOffset(int index, Direction facing)
    {
        int localX = index % SIZE_X;
        int localZ = (index / SIZE_X) % SIZE_Z;
        int localY = index / (SIZE_X * SIZE_Z);
        return rotateOffset(localX - 1, localY, localZ, facing);
    }

    private static BlockPos rotateOffset(int dx, int dy, int dz, Direction facing)
    {
        return switch (facing)
        {
            case SOUTH -> new BlockPos(-dx, dy, -dz);
            case WEST -> new BlockPos(dz, dy, -dx);
            case EAST -> new BlockPos(-dz, dy, dx);
            default -> new BlockPos(dx, dy, dz);
        };
    }

    private static boolean canPlaceStructure(Level level, BlockPos masterPos, Direction facing, @Nullable Player player)
    {
        for (int index = 0; index < PART_COUNT; index++)
        {
            BlockPos partPos = masterPos.offset(indexToOffset(index, facing));
            if (!level.getBlockState(partPos).canBeReplaced())
            {
                return false;
            }
            if (player != null && !level.mayInteract(player, partPos))
            {
                return false;
            }
        }
        return true;
    }

    private void placeOtherParts(Level level, BlockPos masterPos, Direction facing)
    {
        for (int index = 0; index < PART_COUNT; index++)
        {
            if (index == MASTER_INDEX)
            {
                continue;
            }
            BlockPos partPos = masterPos.offset(indexToOffset(index, facing));
            level.setBlock(partPos, this.defaultBlockState()
                    .setValue(FACING, facing)
                    .setValue(INDEX, index), Block.UPDATE_ALL);
        }
    }

    private void clearOtherParts(Level level, BlockPos masterPos, Direction facing, @Nullable BlockPos keepPos)
    {
        if (clearingStructure)
        {
            return;
        }
        clearingStructure = true;
        try
        {
            for (int index = 0; index < PART_COUNT; index++)
            {
                BlockPos partPos = masterPos.offset(indexToOffset(index, facing));
                if (keepPos != null && keepPos.equals(partPos))
                {
                    continue;
                }
                BlockState partState = level.getBlockState(partPos);
                if (partState.is(this))
                {
                    level.setBlock(partPos, Blocks.AIR.defaultBlockState(), 35);
                }
            }
        }
        finally
        {
            clearingStructure = false;
        }
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context)
    {
        Direction facing = context.getHorizontalDirection().getOpposite();
        if (!canPlaceStructure(context.getLevel(), context.getClickedPos(), facing, context.getPlayer()))
        {
            return null;
        }
        return this.defaultBlockState()
                .setValue(FACING, facing)
                .setValue(INDEX, MASTER_INDEX);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack)
    {
        if (!level.isClientSide() && isMaster(state))
        {
            this.placeOtherParts(level, pos, state.getValue(FACING));
        }
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit)
    {
        BlockPos masterPos = getMasterPos(pos, state);
        BlockState master = level.getBlockState(masterPos);
        if (!master.is(this))
        {
            return InteractionResult.PASS;
        }
        BlockEntity blockEntity = level.getBlockEntity(masterPos);
        if (!(blockEntity instanceof SmelterBlockEntity smelter))
        {
            return InteractionResult.PASS;
        }
        ItemStack held = player.getItemInHand(hand);
        InteractionHand jarHand = handHoldingJar(player);
        if (jarHand != null)
        {
            return this.useTongs(level, masterPos, player, jarHand, player.getItemInHand(jarHand), smelter);
        }
        if (player.isShiftKeyDown() && master.getValue(LIT))
        {
            if (!level.isClientSide())
            {
                smelter.extinguish();
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        if (CrucibleTongsItem.isTongs(held))
        {
            return this.useTongs(level, masterPos, player, hand, held, smelter);
        }
        if (!master.getValue(LIT) && isIgniter(player, held) && smelter.hasBurnableFuel())
        {
            if (!level.isClientSide())
            {
                level.setBlock(masterPos, master.setValue(LIT, true), Block.UPDATE_ALL);
                level.playSound(null, masterPos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0F,
                        level.getRandom().nextFloat() * 0.4F + 0.8F);
                consumeIgniter(level, player, hand, held);
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        if (player.isShiftKeyDown())
        {
            return InteractionResult.PASS;
        }
        return this.openMenu(level, masterPos, player);
    }

    /** Tongs in either hand that are already gripping a jar. Main hand wins if both do. */
    @Nullable
    private static InteractionHand handHoldingJar(Player player)
    {
        if (CrucibleTongsItem.hasHeldJar(player.getMainHandItem()))
        {
            return InteractionHand.MAIN_HAND;
        }
        if (CrucibleTongsItem.hasHeldJar(player.getOffhandItem()))
        {
            return InteractionHand.OFF_HAND;
        }
        return null;
    }

    private InteractionResult useTongs(Level level, BlockPos masterPos, Player player, InteractionHand hand,
                                       ItemStack tongs, SmelterBlockEntity smelter)
    {
        if (CrucibleTongsItem.hasHeldJar(tongs))
        {
            ItemStack jar = CrucibleTongsItem.getHeldJar(tongs);
            if (!CrucibleTongsItem.canCarry(tongs, jar) || smelter.hasJar())
            {
                return InteractionResult.FAIL;
            }
            if (!level.isClientSide())
            {
                smelter.tryInsertJar(tongs);
                player.setItemInHand(hand, tongs);
                level.playSound(null, masterPos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.7F, 0.9F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        if (!smelter.hasJar())
        {
            return InteractionResult.PASS;
        }
        if (!CrucibleTongsItem.canCarry(tongs, smelter.getJar()))
        {
            return InteractionResult.FAIL;
        }
        if (!level.isClientSide())
        {
            smelter.tryTakeJar(tongs);
            player.setItemInHand(hand, tongs);
            level.playSound(null, masterPos, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 0.8F, 1.0F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    private static boolean isIgniter(Player player, ItemStack held)
    {
        return held.is(Items.FLINT_AND_STEEL)
                || held.is(Items.FIRE_CHARGE)
                || (held.is(Items.FLINT) && player.getOffhandItem().is(ModItems.SMALL_STONE.get()));
    }

    private static void consumeIgniter(Level level, Player player, InteractionHand hand, ItemStack held)
    {
        if (player.getAbilities().instabuild)
        {
            return;
        }
        if (held.is(Items.FLINT_AND_STEEL))
        {
            held.hurtAndBreak(1, player, breaker -> breaker.broadcastBreakEvent(hand));
            return;
        }
        if (held.is(Items.FIRE_CHARGE))
        {
            held.shrink(1);
            return;
        }
        if (level.getRandom().nextFloat() < 0.25F)
        {
            held.shrink(1);
        }
        ItemStack off = player.getOffhandItem();
        if (off.is(ModItems.SMALL_STONE.get()) && level.getRandom().nextFloat() < 0.25F)
        {
            off.shrink(1);
        }
    }

    private InteractionResult openMenu(Level level, BlockPos masterPos, Player player)
    {
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer)
        {
            BlockEntity blockEntity = level.getBlockEntity(masterPos);
            if (blockEntity instanceof SmelterBlockEntity smelter)
            {
                NetworkHooks.openScreen(serverPlayer, smelter, masterPos);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    /**
     * Lit master plays a campfire crackle and lets cosy smoke rise from the top center of the coal pile.
     * The pile is authored around z=20 and then nudged 1 px north, so its center sits 11 px south of the block center.
     */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random)
    {
        if (!isMaster(state) || !state.getValue(LIT))
        {
            return;
        }
        double[] at = smokeOrigin(pos, state.getValue(FACING));
        if (random.nextInt(10) == 0)
        {
            level.playLocalSound(at[0], at[1], at[2], SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS,
                    0.5F + random.nextFloat(), random.nextFloat() * 0.7F + 0.6F, false);
        }
        if (random.nextFloat() < 0.45F)
        {
            double jitterX = (random.nextDouble() - 0.5D) * 0.12D;
            double jitterZ = (random.nextDouble() - 0.5D) * 0.12D;
            level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, at[0] + jitterX, at[1], at[2] + jitterZ,
                    0.0D, 0.07D, 0.0D);
        }
    }

    /** Top center of the coal pile, in world space, matching {@link grgs.primalcraft.client.SmelterRenderer}. */
    private static double[] smokeOrigin(BlockPos pos, Direction facing)
    {
        double forward = 11.0D / 16.0D;
        double y = 6.0D / 16.0D;
        double x = 0.5D;
        double z = 0.5D;
        switch (facing)
        {
            case SOUTH -> z -= forward;
            case EAST -> x += forward;
            case WEST -> x -= forward;
            default -> z += forward;
        }
        return new double[] {pos.getX() + x, pos.getY() + y, pos.getZ() + z};
    }

    @Override
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player)
    {
        if (!level.isClientSide() && !clearingStructure)
        {
            this.clearOtherParts(level, getMasterPos(pos, state), state.getValue(FACING), pos);
        }
        super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving)
    {
        if (!state.is(newState.getBlock()))
        {
            if (!level.isClientSide() && isMaster(state))
            {
                BlockEntity blockEntity = level.getBlockEntity(pos);
                if (blockEntity instanceof SmelterBlockEntity smelter)
                {
                    if (smelter.hasJar())
                    {
                        Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), smelter.getJar().copy());
                    }
                    Containers.dropContents(level, pos, smelter);
                    smelter.clearContent();
                }
            }
            if (!clearingStructure && !level.isClientSide())
            {
                this.clearOtherParts(level, getMasterPos(pos, state), state.getValue(FACING), pos);
            }
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        return isMaster(state) ? new SmelterBlockEntity(pos, state) : null;
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type)
    {
        if (level.isClientSide() || !isMaster(state))
        {
            return null;
        }
        return (lvl, pos, blockState, blockEntity) -> {
            if (blockEntity instanceof SmelterBlockEntity smelter)
            {
                SmelterBlockEntity.tick(lvl, pos, blockState, smelter);
            }
        };
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder params)
    {
        if (clearingStructure)
        {
            return Collections.emptyList();
        }
        return super.getDrops(state, params);
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state)
    {
        return new ItemStack(this);
    }

    @Override
    public RenderShape getRenderShape(BlockState state)
    {
        return isMaster(state) ? RenderShape.MODEL : RenderShape.INVISIBLE;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
    {
        return shapeFor(state);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context)
    {
        return shapeFor(state);
    }

    @Override
    public VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos)
    {
        return Shapes.empty();
    }

    @Override
    public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos)
    {
        return true;
    }

    /** Full model contour for the selection line, not the slice of one cell. */
    public static VoxelShape outlineShape(Direction facing)
    {
        return switch (facing)
        {
            case SOUTH -> SOLID_SOUTH;
            case WEST -> SOLID_WEST;
            case EAST -> SOLID_EAST;
            default -> SOLID_NORTH;
        };
    }

    private static VoxelShape buildSolidNorth()
    {
        VoxelShape shape = Shapes.empty();
        for (double[] box : MODEL_BOXES)
        {
            shape = Shapes.or(shape, Block.box(box[0], box[1], box[2], box[3], box[4], box[5]));
        }
        return shape;
    }

    private static VoxelShape shapeFor(BlockState state)
    {
        int index = state.getValue(INDEX);
        return switch (state.getValue(FACING))
        {
            case SOUTH -> SHAPES_SOUTH[index];
            case WEST -> SHAPES_WEST[index];
            case EAST -> SHAPES_EAST[index];
            default -> SHAPES_NORTH[index];
        };
    }

    private static VoxelShape[] buildPartShapes(VoxelShape solid, Direction facing)
    {
        VoxelShape[] shapes = new VoxelShape[PART_COUNT];
        for (int index = 0; index < PART_COUNT; index++)
        {
            BlockPos offset = indexToOffset(index, facing);
            VoxelShape moved = solid.move(-offset.getX(), -offset.getY(), -offset.getZ());
            shapes[index] = Shapes.join(moved, Shapes.block(), BooleanOp.AND).optimize();
        }
        return shapes;
    }

    /** Clockwise around the block center, matching blockstate {@code y} rotation. */
    private static VoxelShape rotateShapeY(VoxelShape shape, int degrees)
    {
        VoxelShape[] buffer = {Shapes.empty()};
        shape.forAllBoxes((minX, minY, minZ, maxX, maxY, maxZ) -> {
            double x1 = minX;
            double z1 = minZ;
            double x2 = maxX;
            double z2 = maxZ;
            for (int i = 0; i < degrees / 90; i++)
            {
                double nx1 = 1.0 - z2;
                double nz1 = x1;
                double nx2 = 1.0 - z1;
                double nz2 = x2;
                x1 = nx1;
                z1 = nz1;
                x2 = nx2;
                z2 = nz2;
            }
            buffer[0] = Shapes.or(buffer[0], Shapes.box(
                    Math.min(x1, x2), minY, Math.min(z1, z2),
                    Math.max(x1, x2), maxY, Math.max(z1, z2)));
        });
        return buffer[0];
    }
}
