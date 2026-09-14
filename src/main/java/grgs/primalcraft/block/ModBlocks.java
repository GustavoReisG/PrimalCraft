package grgs.primalcraft.block;

import grgs.primalcraft.PrimalCraft;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks
{
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, PrimalCraft.MODID);

    public static final RegistryObject<Block> SMALL_STONE = BLOCKS.register("small_stone", SmallStoneBlock::new);
    public static final RegistryObject<Block> STONE_PILE = BLOCKS.register("stone_pile", StoneStationBlock::new);
    public static final RegistryObject<Block> IMPROVISED_WORK_STATION =
            BLOCKS.register("improvised_work_station", ImprovisedWorkStationBlock::new);
    public static final RegistryObject<Block> FLINT = BLOCKS.register("flint", FlintBlock::new);
    public static final RegistryObject<Block> FLINT_SHARD = BLOCKS.register("flint_shard", FlintShardBlock::new);
    public static final RegistryObject<Block> STICK = BLOCKS.register("stick", StickBlock::new);

    public static void register(IEventBus eventBus)
    {
        BLOCKS.register(eventBus);
    }

    private ModBlocks()
    {
    }
}
