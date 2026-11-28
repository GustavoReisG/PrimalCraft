package grgs.primalcraft.block.entity;

import grgs.primalcraft.PrimalCraft;
import grgs.primalcraft.block.ModBlocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlockEntities
{
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, PrimalCraft.MODID);

    public static final RegistryObject<BlockEntityType<FlintShardBlockEntity>> FLINT_PLATE =
            BLOCK_ENTITIES.register("flint_plate",
                    () -> BlockEntityType.Builder.of(FlintShardBlockEntity::new, ModBlocks.FLINT_PLATE.get()).build(null));

    public static final RegistryObject<BlockEntityType<StoneStationBlockEntity>> STONE_PILE =
            BLOCK_ENTITIES.register("stone_pile",
                    () -> BlockEntityType.Builder.of(StoneStationBlockEntity::new, ModBlocks.STONE_PILE.get()).build(null));

    public static final RegistryObject<BlockEntityType<ImprovisedWorkStationBlockEntity>> IMPROVISED_WORK_STATION =
            BLOCK_ENTITIES.register("improvised_work_station",
                    () -> BlockEntityType.Builder.of(ImprovisedWorkStationBlockEntity::new,
                            ModBlocks.IMPROVISED_WORK_STATION.get()).build(null));

    public static final RegistryObject<BlockEntityType<WorkStationBlockEntity>> WORK_STATION =
            BLOCK_ENTITIES.register("work_station",
                    () -> BlockEntityType.Builder.of(WorkStationBlockEntity::new,
                            ModBlocks.WORK_STATION.get()).build(null));

    public static final RegistryObject<BlockEntityType<PrimalOvenBlockEntity>> PRIMAL_OVEN =
            BLOCK_ENTITIES.register("primal_oven",
                    () -> BlockEntityType.Builder.of(PrimalOvenBlockEntity::new,
                            ModBlocks.PRIMAL_OVEN.get()).build(null));

    public static final RegistryObject<BlockEntityType<ImprovisedPottersBenchBlockEntity>> IMPROVISED_POTTERS_BENCH =
            BLOCK_ENTITIES.register("improvised_potters_bench",
                    () -> BlockEntityType.Builder.of(ImprovisedPottersBenchBlockEntity::new,
                            ModBlocks.IMPROVISED_POTTERS_BENCH.get()).build(null));

    public static final RegistryObject<BlockEntityType<ClayBlockEntity>> CLAY_BLOCK =
            BLOCK_ENTITIES.register("clay_block",
                    () -> BlockEntityType.Builder.of(ClayBlockEntity::new,
                            ModBlocks.CLAY_BLOCK.get()).build(null));

    public static final RegistryObject<BlockEntityType<ClayJarBlockEntity>> CLAY_JAR =
            BLOCK_ENTITIES.register("clay_jar",
                    () -> BlockEntityType.Builder.of(ClayJarBlockEntity::new,
                            ModBlocks.CLAY_LARGE_JAR.get(),
                            ModBlocks.CLAY_MEDIUM_JAR.get(),
                            ModBlocks.CLAY_SMALL_JAR.get(),
                            ModBlocks.CLAY_TINY_JAR.get()).build(null));

    public static final RegistryObject<BlockEntityType<FiredClayJarBlockEntity>> FIRED_CLAY_JAR =
            BLOCK_ENTITIES.register("fired_clay_jar",
                    () -> BlockEntityType.Builder.of(FiredClayJarBlockEntity::new,
                            ModBlocks.FIRED_CLAY_LARGE_JAR.get(),
                            ModBlocks.FIRED_CLAY_MEDIUM_JAR.get(),
                            ModBlocks.FIRED_CLAY_SMALL_JAR.get(),
                            ModBlocks.FIRED_CLAY_TINY_JAR.get()).build(null));

    public static final RegistryObject<BlockEntityType<ClayBucketBlockEntity>> CLAY_BUCKET =
            BLOCK_ENTITIES.register("clay_bucket",
                    () -> BlockEntityType.Builder.of(ClayBucketBlockEntity::new,
                            ModBlocks.CLAY_BUCKET.get()).build(null));

    public static final RegistryObject<BlockEntityType<ClayMoldBlockEntity>> CLAY_MOLD =
            BLOCK_ENTITIES.register("clay_mold",
                    () -> BlockEntityType.Builder.of(ClayMoldBlockEntity::new,
                            ModBlocks.CLAY_MOLD.get()).build(null));

    public static final RegistryObject<BlockEntityType<SmelterBlockEntity>> SMELTER =
            BLOCK_ENTITIES.register("smelter",
                    () -> BlockEntityType.Builder.of(SmelterBlockEntity::new, ModBlocks.SMELTER.get()).build(null));

    public static final RegistryObject<BlockEntityType<GemCutterBlockEntity>> GEM_CUTTER =
            BLOCK_ENTITIES.register("gem_cutter",
                    () -> BlockEntityType.Builder.of(GemCutterBlockEntity::new, ModBlocks.GEM_CUTTER.get()).build(null));

    public static final RegistryObject<BlockEntityType<ClayMoldBlockEntity>> FIRED_CLAY_MOLD =
            BLOCK_ENTITIES.register("fired_clay_mold",
                    () -> BlockEntityType.Builder.of(ClayMoldBlockEntity::new,
                            ModBlocks.FIRED_CLAY_MOLD.get()).build(null));

    public static void register(IEventBus eventBus)
    {
        BLOCK_ENTITIES.register(eventBus);
    }

    private ModBlockEntities()
    {
    }
}
