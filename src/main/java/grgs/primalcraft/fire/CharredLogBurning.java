package grgs.primalcraft.fire;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * Lets logs burn beside fire (including side faces / lateral spread), then removes them
 * and drops charcoal. Vanilla log destruction is disabled via zero encouragement;
 * flammability stays on so fire can still climb the wood.
 */
public final class CharredLogBurning
{
    private static final Logger LOGGER = LogManager.getLogger();

    /** Time a log must stay next to fire before burning away (~10 s). */
    public static final int CHAR_DELAY_TICKS = 10 * 20;

    private static final Map<Long, Long> BURN_START = new HashMap<>();
    private static Method setFlammable;
    private static boolean setFlammableResolved;

    private CharredLogBurning()
    {
    }

    /**
     * Resolve FireBlock.setFlammable(Block, int, int) by signature.
     * Name-based ObfuscationReflectionHelper fails under SRG runtime naming.
     */
    private static Method resolveSetFlammable()
    {
        for (Method method : FireBlock.class.getDeclaredMethods())
        {
            if (method.getReturnType() != void.class)
            {
                continue;
            }
            Class<?>[] params = method.getParameterTypes();
            if (params.length == 3
                    && params[0] == Block.class
                    && params[1] == int.class
                    && params[2] == int.class)
            {
                method.setAccessible(true);
                return method;
            }
        }
        return null;
    }

    /**
     * Keep logs flammable so side fire faces and lateral spread work, but zero
     * encouragement so FireBlock never replaces / deletes the log itself.
     * Our tick burns logs after {@link #CHAR_DELAY_TICKS} instead.
     */
    public static void disableVanillaLogBurnout()
    {
        if (!(Blocks.FIRE instanceof FireBlock fire))
        {
            return;
        }
        if (!setFlammableResolved)
        {
            setFlammable = resolveSetFlammable();
            setFlammableResolved = true;
            if (setFlammable == null)
            {
                LOGGER.error("Could not find FireBlock.setFlammable(Block, int, int); vanilla log burnout stays enabled.");
                return;
            }
        }
        if (setFlammable == null)
        {
            return;
        }
        for (Block block : ForgeRegistries.BLOCKS)
        {
            BlockState state = block.defaultBlockState();
            if (!state.is(BlockTags.LOGS_THAT_BURN))
            {
                continue;
            }
            try
            {
                // setFlammable(block, encouragement, flammability)
                // encouragement=0 → tryCatchFire never destroys the log
                // flammability=5 → isFlammable, side faces, and spread to nearby air
                setFlammable.invoke(fire, block, 0, 5);
            }
            catch (ReflectiveOperationException e)
            {
                LOGGER.warn("Failed to adjust flammability for {}", ForgeRegistries.BLOCKS.getKey(block), e);
            }
        }
    }

    public static boolean isLog(BlockState state)
    {
        return state.is(BlockTags.LOGS_THAT_BURN);
    }

    public static boolean isFire(BlockState state)
    {
        return state.getBlock() instanceof BaseFireBlock;
    }

    public static boolean isNearFire(Level level, BlockPos pos)
    {
        for (Direction dir : Direction.values())
        {
            if (isFire(level.getBlockState(pos.relative(dir))))
            {
                return true;
            }
        }
        return false;
    }

    /** Removes the log, drops charcoal, and clears adjacent fire. */
    public static void tryBurnLog(Level level, BlockPos pos)
    {
        if (level.isClientSide)
        {
            return;
        }
        BlockState state = level.getBlockState(pos);
        if (!isLog(state))
        {
            return;
        }
        level.removeBlock(pos, false);
        Block.popResource(level, pos, new ItemStack(Items.CHARCOAL));
        BURN_START.remove(pos.asLong());
        for (Direction dir : Direction.values())
        {
            BlockPos firePos = pos.relative(dir);
            if (isFire(level.getBlockState(firePos)))
            {
                level.removeBlock(firePos, false);
            }
        }
    }

    /** Mark adjacent logs as burning (used when fire is placed). */
    public static void noteFireAt(Level level, BlockPos firePos)
    {
        if (level.isClientSide || !isFire(level.getBlockState(firePos)))
        {
            return;
        }
        long now = level.getGameTime();
        for (Direction dir : Direction.values())
        {
            BlockPos logPos = firePos.relative(dir);
            if (isLog(level.getBlockState(logPos)))
            {
                BURN_START.putIfAbsent(logPos.asLong(), now);
            }
        }
    }

    /**
     * Advances burn timers near {@code origin}. Logs next to fire long enough burn away
     * and drop charcoal.
     */
    public static void tickArea(ServerLevel level, BlockPos origin, int range)
    {
        long now = level.getGameTime();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        for (int dy = -range; dy <= range; dy++)
        {
            for (int dz = -range; dz <= range; dz++)
            {
                for (int dx = -range; dx <= range; dx++)
                {
                    cursor.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                    BlockState state = level.getBlockState(cursor);
                    if (isFire(state))
                    {
                        noteFireAt(level, cursor.immutable());
                    }
                    else if (isLog(state) && isNearFire(level, cursor))
                    {
                        BURN_START.putIfAbsent(cursor.asLong(), now);
                    }
                }
            }
        }

        List<BlockPos> ready = new ArrayList<>();
        Iterator<Map.Entry<Long, Long>> it = BURN_START.entrySet().iterator();
        while (it.hasNext())
        {
            Map.Entry<Long, Long> entry = it.next();
            BlockPos pos = BlockPos.of(entry.getKey());
            if (!level.isLoaded(pos))
            {
                continue;
            }
            BlockState state = level.getBlockState(pos);
            if (!isLog(state) || !isNearFire(level, pos))
            {
                it.remove();
                continue;
            }
            if (now - entry.getValue() >= CHAR_DELAY_TICKS)
            {
                ready.add(pos);
                it.remove();
            }
        }
        for (BlockPos pos : ready)
        {
            tryBurnLog(level, pos);
        }
    }
}
