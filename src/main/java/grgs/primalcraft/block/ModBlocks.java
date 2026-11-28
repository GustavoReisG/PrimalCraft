package grgs.primalcraft.block;

import grgs.primalcraft.PrimalCraft;
import grgs.primalcraft.pottery.ClayJarSize;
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
    public static final RegistryObject<Block> PRIMAL_OVEN =
            BLOCKS.register("primal_oven", PrimalOvenBlock::new);
    public static final RegistryObject<Block> WORK_STATION =
            BLOCKS.register("work_station", WorkStationBlock::new);
    public static final RegistryObject<Block> SMELTER =
            BLOCKS.register("smelter", SmelterBlock::new);
    public static final RegistryObject<Block> GEM_CUTTER =
            BLOCKS.register("gem_cutter", GemCutterBlock::new);
    public static final RegistryObject<Block> IMPROVISED_POTTERS_BENCH =
            BLOCKS.register("improvised_potters_bench", ImprovisedPottersBenchBlock::new);
    public static final RegistryObject<Block> CLAY_BLOCK =
            BLOCKS.register("clay_block", ClayBlock::new);
    public static final RegistryObject<Block> FIRED_CLAY_LARGE_JAR =
            BLOCKS.register("fired_clay_large_jar",
                    () -> new FiredClayJarBlock(ClayJarShapes.LARGE_JAR, ClayJarSize.LARGE));
    public static final RegistryObject<Block> CLAY_LARGE_JAR =
            BLOCKS.register("clay_large_jar",
                    () -> new ClayJarBlock(ClayJarShapes.LARGE_JAR, FIRED_CLAY_LARGE_JAR));
    public static final RegistryObject<Block> FIRED_CLAY_MEDIUM_JAR =
            BLOCKS.register("fired_clay_medium_jar",
                    () -> new FiredClayJarBlock(ClayJarShapes.MEDIUM_JAR, ClayJarSize.MEDIUM));
    public static final RegistryObject<Block> CLAY_MEDIUM_JAR =
            BLOCKS.register("clay_medium_jar",
                    () -> new ClayJarBlock(ClayJarShapes.MEDIUM_JAR, FIRED_CLAY_MEDIUM_JAR));
    public static final RegistryObject<Block> FIRED_CLAY_SMALL_JAR =
            BLOCKS.register("fired_clay_small_jar",
                    () -> new FiredClayJarBlock(ClayJarShapes.SMALL_JAR, ClayJarSize.SMALL));
    public static final RegistryObject<Block> CLAY_SMALL_JAR =
            BLOCKS.register("clay_small_jar",
                    () -> new ClayJarBlock(ClayJarShapes.SMALL_JAR, FIRED_CLAY_SMALL_JAR));
    public static final RegistryObject<Block> FIRED_CLAY_TINY_JAR =
            BLOCKS.register("fired_clay_tiny_jar",
                    () -> new FiredClayJarBlock(ClayJarShapes.TINY_JAR, ClayJarSize.TINY));
    public static final RegistryObject<Block> CLAY_TINY_JAR =
            BLOCKS.register("clay_tiny_jar",
                    () -> new ClayJarBlock(ClayJarShapes.TINY_JAR, FIRED_CLAY_TINY_JAR));
    public static final RegistryObject<Block> CLAY_BUCKET =
            BLOCKS.register("clay_bucket", ClayBucketBlock::new);
    public static final RegistryObject<Block> FIRED_CLAY_BUCKET =
            BLOCKS.register("fired_clay_bucket", FiredClayBucketBlock::new);
    public static final RegistryObject<Block> CLAY_MOLD =
            BLOCKS.register("clay_mold", () -> new ClayMoldBlock(false));
    public static final RegistryObject<Block> FIRED_CLAY_MOLD =
            BLOCKS.register("fired_clay_mold", () -> new ClayMoldBlock(true));
    public static final RegistryObject<Block> FLINT = BLOCKS.register("flint", FlintBlock::new);
    public static final RegistryObject<Block> FLINT_PLATE = BLOCKS.register("flint_plate", FlintShardBlock::new);
    public static final RegistryObject<Block> STICK = BLOCKS.register("stick", StickBlock::new);

    public static void register(IEventBus eventBus)
    {
        BLOCKS.register(eventBus);
    }

    private ModBlocks()
    {
    }
}
