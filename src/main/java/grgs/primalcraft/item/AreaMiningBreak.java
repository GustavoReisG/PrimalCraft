package grgs.primalcraft.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Face-aligned 3×3 AOE, plus whole-tree felling for upgraded axes. */
public final class AreaMiningBreak
{
    private static final int MAX_TREE_LOGS = 256;
    private static final Map<UUID, Direction> LAST_FACE = new ConcurrentHashMap<>();
    private static final ThreadLocal<Boolean> BREAKING = ThreadLocal.withInitial(() -> false);

    private AreaMiningBreak()
    {
    }

    public static void rememberFace(Player player, Direction face)
    {
        if (player != null && face != null)
        {
            LAST_FACE.put(player.getUUID(), face);
        }
    }

    public static boolean isBreakingAoe()
    {
        return Boolean.TRUE.equals(BREAKING.get());
    }

    public static void tryBreakArea(Player player, Level level, BlockPos origin, BlockState originState)
    {
        if (isBreakingAoe() || level.isClientSide || !(player instanceof ServerPlayer serverPlayer))
        {
            return;
        }
        if (player.isShiftKeyDown())
        {
            return;
        }
        ItemStack tool = player.getMainHandItem();
        if (!AreaMining.hasUpgrade(tool))
        {
            return;
        }

        List<BlockPos> extras;
        if (tool.getItem() instanceof AxeItem && originState.is(BlockTags.LOGS))
        {
            extras = connectedTreeLogs(level, origin);
            // Not a tree (no nearby leaves) → normal 3×3 instead of felling a cabin.
            if (extras.isEmpty())
            {
                Direction face = LAST_FACE.getOrDefault(player.getUUID(), player.getDirection());
                extras = neighbors(origin, face);
            }
        }
        else
        {
            Direction face = LAST_FACE.getOrDefault(player.getUUID(), player.getDirection());
            extras = neighbors(origin, face);
        }

        BREAKING.set(true);
        try
        {
            for (BlockPos pos : extras)
            {
                if (!level.isLoaded(pos))
                {
                    continue;
                }
                BlockState state = level.getBlockState(pos);
                if (state.isAir() || state.getDestroySpeed(level, pos) < 0)
                {
                    continue;
                }
                if (!canHarvest(tool, state))
                {
                    continue;
                }
                if (!serverPlayer.gameMode.destroyBlock(pos))
                {
                    continue;
                }
                if (tool.isEmpty())
                {
                    break;
                }
            }
        }
        finally
        {
            BREAKING.set(false);
        }
    }

    /**
     * Flood-fill all logs connected in a 3×3×3 neighborhood (orthogonal + diagonal).
     * Vanilla trees often place branch logs diagonally; 6-dir misses those.
     * Only returns them if the log network touches leaves (treat as a tree).
     * Origin itself is excluded (already broken).
     */
    static List<BlockPos> connectedTreeLogs(Level level, BlockPos origin)
    {
        Set<BlockPos> logs = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        queue.add(origin);
        logs.add(origin);
        boolean touchesLeaves = hasNearbyLeaves(level, origin);

        while (!queue.isEmpty() && logs.size() < MAX_TREE_LOGS)
        {
            BlockPos current = queue.removeFirst();
            for (int dy = -1; dy <= 1; dy++)
            {
                for (int dx = -1; dx <= 1; dx++)
                {
                    for (int dz = -1; dz <= 1; dz++)
                    {
                        if (dx == 0 && dy == 0 && dz == 0)
                        {
                            continue;
                        }
                        BlockPos next = current.offset(dx, dy, dz);
                        if (!level.isLoaded(next) || logs.contains(next))
                        {
                            continue;
                        }
                        BlockState state = level.getBlockState(next);
                        if (state.is(BlockTags.LEAVES))
                        {
                            touchesLeaves = true;
                            continue;
                        }
                        if (!isTreeLog(state))
                        {
                            continue;
                        }
                        logs.add(next);
                        queue.add(next);
                        if (!touchesLeaves && hasNearbyLeaves(level, next))
                        {
                            touchesLeaves = true;
                        }
                    }
                }
            }
        }

        if (!touchesLeaves)
        {
            return List.of();
        }

        List<BlockPos> extras = new ArrayList<>(logs.size());
        for (BlockPos pos : logs)
        {
            if (!pos.equals(origin))
            {
                extras.add(pos);
            }
        }
        return extras;
    }

    /** Logs, wood, stems, hyphae — anything tree-felling should chase. */
    private static boolean isTreeLog(BlockState state)
    {
        return state.is(BlockTags.LOGS);
    }

    /** Leaves in the 3×3×3 around {@code pos} (diagonal canopy contact counts). */
    private static boolean hasNearbyLeaves(Level level, BlockPos pos)
    {
        for (int dy = -1; dy <= 1; dy++)
        {
            for (int dx = -1; dx <= 1; dx++)
            {
                for (int dz = -1; dz <= 1; dz++)
                {
                    if (dx == 0 && dy == 0 && dz == 0)
                    {
                        continue;
                    }
                    BlockPos n = pos.offset(dx, dy, dz);
                    if (level.isLoaded(n) && level.getBlockState(n).is(BlockTags.LEAVES))
                    {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static boolean canHarvest(ItemStack tool, BlockState state)
    {
        if (tool.isEmpty())
        {
            return false;
        }
        if (tool.getItem() instanceof net.minecraft.world.item.ShearsItem)
        {
            return AreaMiningEffects.isShearsAreaBlock(state);
        }
        if (tool.getItem() instanceof net.minecraft.world.item.SwordItem
                || tool.getItem() instanceof KnifeItem
                || tool.getItem() instanceof net.minecraft.world.item.HoeItem)
        {
            return false;
        }
        // Tree felling: allow any log the axe can break.
        if (tool.getItem() instanceof AxeItem && isTreeLog(state))
        {
            return tool.isCorrectToolForDrops(state) || !state.requiresCorrectToolForDrops();
        }
        return tool.isCorrectToolForDrops(state);
    }

    /** 8 neighbors in the plane perpendicular to {@code face}. */
    static List<BlockPos> neighbors(BlockPos origin, Direction face)
    {
        List<BlockPos> list = new ArrayList<>(8);
        Direction.Axis axis = face.getAxis();
        for (int a = -1; a <= 1; a++)
        {
            for (int b = -1; b <= 1; b++)
            {
                if (a == 0 && b == 0)
                {
                    continue;
                }
                BlockPos pos = switch (axis)
                {
                    case Y -> origin.offset(a, 0, b);
                    case Z -> origin.offset(a, b, 0);
                    case X -> origin.offset(0, b, a);
                };
                list.add(pos);
            }
        }
        return list;
    }
}
