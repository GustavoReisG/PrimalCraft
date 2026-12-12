package grgs.primalcraft.item;

import grgs.primalcraft.PrimalCraft;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Applies {@link ModEnchantments#SURGE}: cancel vanilla release and launch the player
 * (same motion as Riptide, no rain/water requirement).
 */
@Mod.EventBusSubscriber(modid = PrimalCraft.MODID)
public final class TridentSurgeEvents
{
    private TridentSurgeEvents()
    {
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onTridentRelease(LivingEntityUseItemEvent.Stop event)
    {
        ItemStack stack = event.getItem();
        if (!(stack.getItem() instanceof TridentItem))
        {
            return;
        }
        int surge = EnchantmentHelper.getItemEnchantmentLevel(ModEnchantments.SURGE.get(), stack);
        if (surge <= 0)
        {
            return;
        }
        LivingEntity living = event.getEntity();
        if (!(living instanceof Player player))
        {
            return;
        }

        // On ground: do not intercept — vanilla throw (Loyalty / Channeling apply normally).
        if (player.onGround())
        {
            return;
        }

        int usedTicks = stack.getUseDuration() - event.getDuration();
        if (usedTicks < 10)
        {
            event.setCanceled(true);
            return;
        }

        // Airborne: surge thrust instead of throwing.
        event.setCanceled(true);
        applySurge(player, stack, surge);
    }

    private static void applySurge(Player player, ItemStack stack, int level)
    {
        Level levelWorld = player.level();
        if (!levelWorld.isClientSide)
        {
            stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(player.getUsedItemHand()));
        }

        player.awardStat(Stats.ITEM_USED.get(stack.getItem()));

        float yRot = player.getYRot();
        float xRot = player.getXRot();
        float vx = -Mth.sin(yRot * ((float) Math.PI / 180F)) * Mth.cos(xRot * ((float) Math.PI / 180F));
        float vy = -Mth.sin(xRot * ((float) Math.PI / 180F));
        float vz = Mth.cos(yRot * ((float) Math.PI / 180F)) * Mth.cos(xRot * ((float) Math.PI / 180F));
        float len = Mth.sqrt(vx * vx + vy * vy + vz * vz);
        float speed = 3.0F * ((1.0F + (float) level) / 4.0F);
        vx *= speed / len;
        vy *= speed / len;
        vz *= speed / len;
        player.push(vx, vy, vz);
        player.startAutoSpinAttack(20);
        if (player.onGround())
        {
            player.move(MoverType.SELF, new Vec3(0.0D, 1.1999999F, 0.0D));
        }

        SoundEvent sound;
        if (level >= 3)
        {
            sound = SoundEvents.TRIDENT_RIPTIDE_3;
        }
        else if (level == 2)
        {
            sound = SoundEvents.TRIDENT_RIPTIDE_2;
        }
        else
        {
            sound = SoundEvents.TRIDENT_RIPTIDE_1;
        }
        levelWorld.playSound(null, player, sound, SoundSource.PLAYERS, 1.0F, 1.0F);
    }
}
