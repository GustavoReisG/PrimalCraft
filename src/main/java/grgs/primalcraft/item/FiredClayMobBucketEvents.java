package grgs.primalcraft.item;

import grgs.primalcraft.PrimalCraft;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Map;
import java.util.function.Supplier;

/** Fired clay water bucket captures bucketable mobs (vanilla only accepts the iron water bucket). */
@Mod.EventBusSubscriber(modid = PrimalCraft.MODID)
public final class FiredClayMobBucketEvents
{
    private FiredClayMobBucketEvents()
    {
    }

    private static Map<EntityType<?>, Supplier<Item>> buckets()
    {
        return Map.of(
                EntityType.COD, ModItems.FIRED_CLAY_COD_BUCKET::get,
                EntityType.SALMON, ModItems.FIRED_CLAY_SALMON_BUCKET::get,
                EntityType.PUFFERFISH, ModItems.FIRED_CLAY_PUFFERFISH_BUCKET::get,
                EntityType.TROPICAL_FISH, ModItems.FIRED_CLAY_TROPICAL_FISH_BUCKET::get,
                EntityType.AXOLOTL, ModItems.FIRED_CLAY_AXOLOTL_BUCKET::get,
                EntityType.TADPOLE, ModItems.FIRED_CLAY_TADPOLE_BUCKET::get);
    }

    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event)
    {
        Player player = event.getEntity();
        ItemStack held = event.getItemStack();
        Entity target = event.getTarget();
        if (!held.is(ModItems.FIRED_CLAY_WATER_BUCKET.get())
                || !(target instanceof Bucketable bucketable)
                || !(target instanceof LivingEntity living)
                || !living.isAlive())
        {
            return;
        }
        Supplier<Item> bucketItem = buckets().get(target.getType());
        if (bucketItem == null)
        {
            return;
        }

        target.playSound(bucketable.getPickupSound(), 1.0f, 1.0f);
        ItemStack filled = new ItemStack(bucketItem.get());
        bucketable.saveToBucketTag(filled);
        ItemStack result = ItemUtils.createFilledResult(held, player, filled, false);
        player.setItemInHand(event.getHand(), result);

        if (!target.level().isClientSide)
        {
            if (player instanceof ServerPlayer serverPlayer)
            {
                CriteriaTriggers.FILLED_BUCKET.trigger(serverPlayer, filled);
            }
            target.discard();
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(target.level().isClientSide));
    }
}
