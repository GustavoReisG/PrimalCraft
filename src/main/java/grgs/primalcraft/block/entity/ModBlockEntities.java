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

    public static final RegistryObject<BlockEntityType<FlintShardBlockEntity>> FLINT_SHARD =
            BLOCK_ENTITIES.register("flint_shard",
                    () -> BlockEntityType.Builder.of(FlintShardBlockEntity::new, ModBlocks.FLINT_SHARD.get()).build(null));

    public static void register(IEventBus eventBus)
    {
        BLOCK_ENTITIES.register(eventBus);
    }

    private ModBlockEntities()
    {
    }
}
