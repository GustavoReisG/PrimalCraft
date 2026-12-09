package grgs.primalcraft.item;

import grgs.primalcraft.PrimalCraft;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.ShieldBlockEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Custom raise times + integrity. Vanilla's 5-tick gate is overridden:
 * large waits {@link ShieldGuard#LARGE_RAISE_TICKS}, small blocks from
 * {@link ShieldGuard#SMALL_RAISE_TICKS} via {@link LivingHurtEvent}.
 */
@Mod.EventBusSubscriber(modid = PrimalCraft.MODID)
public final class ShieldGuardEvents
{
    private ShieldGuardEvents()
    {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onShieldBlock(ShieldBlockEvent event)
    {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide)
        {
            return;
        }
        ItemStack shield = entity.getUseItem();
        if (!ShieldGuard.isGuardedShield(shield))
        {
            return;
        }

        // Not raised yet (large needs 10 ticks; vanilla fires from 5).
        if (entity.getTicksUsingItem() < ShieldGuard.raiseTicks(shield))
        {
            event.setBlockedDamage(0.0f);
            return;
        }

        float damage = event.getBlockedDamage();
        if (damage <= 0.0f)
        {
            return;
        }

        event.setShieldTakesDamage(false);
        boolean broke = ShieldGuard.applyBlockedHit(shield, entity, damage, entity.level());
        if (broke)
        {
            lockShield(entity, shield);
        }
    }

    /**
     * Handles small-shield early blocks (2–4 ticks) and also large shields that
     * somehow skip ShieldBlockEvent. Primary path for the 0.1s raise.
     */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onCustomRaiseBlock(LivingHurtEvent event)
    {
        if (event.getEntity().level().isClientSide || event.isCanceled() || event.getAmount() <= 0.0f)
        {
            return;
        }
        if (!(event.getEntity() instanceof Player player))
        {
            return;
        }
        ItemStack shield = player.getUseItem();
        if (!ShieldGuard.isGuardedShield(shield))
        {
            return;
        }
        if (player.getCooldowns().isOnCooldown(shield.getItem()))
        {
            return;
        }

        int ticks = player.getTicksUsingItem();
        int need = ShieldGuard.raiseTicks(shield);
        if (ticks < need)
        {
            return;
        }
        // Small: cover the gap before vanilla's 5-tick block.
        // Large: only intervene before vanilla would (shouldn't reach here for 5–9 if setBlockedDamage works).
        if (ShieldGuard.isLarge(shield) && ticks >= 5)
        {
            return;
        }
        if (ShieldGuard.isSmall(shield) && ticks >= 5)
        {
            return; // ShieldBlockEvent owns it
        }

        DamageSource source = event.getSource();
        if (source.is(DamageTypeTags.BYPASSES_SHIELD) || !isFrontHit(player, source))
        {
            return;
        }

        float damage = event.getAmount();
        event.setAmount(0.0f);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 1.0f,
                0.9f + player.getRandom().nextFloat() * 0.2f);

        boolean broke = ShieldGuard.applyBlockedHit(shield, player, damage, player.level());
        if (broke)
        {
            lockShield(player, shield);
        }
    }

    private static boolean isFrontHit(LivingEntity entity, DamageSource source)
    {
        Vec3 from = source.getSourcePosition();
        if (from == null)
        {
            return source.getEntity() != null;
        }
        Vec3 view = entity.getViewVector(1.0f);
        Vec3 delta = from.vectorTo(entity.position()).normalize();
        delta = new Vec3(delta.x, 0.0D, delta.z);
        if (delta.lengthSqr() < 1.0E-6)
        {
            return true;
        }
        return delta.normalize().dot(view) < 0.0D;
    }

    private static void lockShield(LivingEntity entity, ItemStack shield)
    {
        if (entity instanceof Player player)
        {
            player.getCooldowns().addCooldown(shield.getItem(), ShieldGuard.LOCK_TICKS);
            player.stopUsingItem();
            player.level().broadcastEntityEvent(player, (byte) 30);
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.SHIELD_BREAK, SoundSource.PLAYERS, 1.0f, 0.8f);
        }
        else
        {
            entity.stopUsingItem();
            entity.level().broadcastEntityEvent(entity, (byte) 30);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event)
    {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide)
        {
            return;
        }
        Player player = event.player;
        tickShield(player, player.getMainHandItem());
        tickShield(player, player.getOffhandItem());
        for (int i = 0; i < player.getInventory().getContainerSize(); i++)
        {
            tickShield(player, player.getInventory().getItem(i));
        }
    }

    private static void tickShield(Player player, ItemStack stack)
    {
        if (ShieldGuard.isGuardedShield(stack))
        {
            ShieldGuard.ensureHp(stack, player);
            ShieldGuard.tickRegen(stack, player, player.level());
        }
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event)
    {
        ItemStack stack = event.getItemStack();
        if (!ShieldGuard.isGuardedShield(stack))
        {
            return;
        }
        LivingEntity holder = event.getEntity();
        float maxHealth = holder != null ? holder.getMaxHealth() : 20.0f;
        float fraction = ShieldGuard.healthFraction(stack, holder);
        float blocks = Math.max(1.0f, maxHealth * fraction);
        if (holder != null)
        {
            var attr = holder.getAttribute(ModAttributes.SHIELD_INTEGRITY.get());
            if (attr != null)
            {
                blocks += (float) attr.getValue();
            }
        }
        int pct = Math.round(fraction * 100.0f);
        event.getToolTip().add(Component.translatable(
                        "item.primalcraft.shield_guard.blocks", Math.round(blocks))
                .withStyle(ChatFormatting.BLUE));
        event.getToolTip().add(Component.translatable(
                        "item.primalcraft.shield_guard.player_life", pct)
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}
