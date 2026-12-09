package grgs.primalcraft.item;

import grgs.primalcraft.PrimalCraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.level.Level;

/**
 * Shield integrity = fraction of holder {@link LivingEntity#getMaxHealth()}.
 * Large raise 0.5s (10t), small raise 0.1s (2t). Full block; emptying hit locks like an axe.
 */
public final class ShieldGuard
{
    public static final String TAG_ROOT = PrimalCraft.MODID + ":ShieldGuard";
    public static final String TAG_HP = "Hp";
    public static final String TAG_LAST_HIT = "LastHit";

    public static final int LARGE_RAISE_TICKS = 10;
    public static final int SMALL_RAISE_TICKS = 2;
    public static final int LOCK_TICKS = 100;
    public static final int REGEN_DELAY_TICKS = 100;
    public static final int REGEN_DURATION_TICKS = 100;
    public static final int HUD_COLOR = 0x3B8CFF;

    private ShieldGuard()
    {
    }

    public static boolean isGuardedShield(ItemStack stack)
    {
        return !stack.isEmpty() && stack.getItem() instanceof ShieldItem;
    }

    public static boolean isSmall(ItemStack stack)
    {
        if (stack.getItem() instanceof ModShieldItem mod)
        {
            return mod.isSmall();
        }
        return false;
    }

    public static boolean isLarge(ItemStack stack)
    {
        return isGuardedShield(stack) && !isSmall(stack);
    }

    public static boolean isWoodenBase(ItemStack stack)
    {
        if (stack.is(Items.SHIELD))
        {
            return true;
        }
        return stack.getItem() instanceof ModShieldItem mod && mod.tier() == ShieldTier.WOOD;
    }

    public static ShieldTier tierOf(ItemStack stack)
    {
        if (stack.getItem() instanceof ModShieldItem mod)
        {
            return mod.tier();
        }
        if (stack.is(Items.SHIELD))
        {
            return ShieldTier.WOOD;
        }
        return ShieldTier.WOOD;
    }

    public static int raiseTicks(ItemStack stack)
    {
        return isSmall(stack) ? SMALL_RAISE_TICKS : LARGE_RAISE_TICKS;
    }

    public static boolean isRaisedEnough(LivingEntity entity, ItemStack shield)
    {
        return entity.isUsingItem()
                && ItemStack.isSameItemSameTags(entity.getUseItem(), shield)
                && entity.getTicksUsingItem() >= raiseTicks(shield);
    }

    /** Loose match when use-item is the same item instance path. */
    public static boolean isRaisedEnough(LivingEntity entity)
    {
        ItemStack shield = entity.getUseItem();
        return isGuardedShield(shield) && entity.getTicksUsingItem() >= raiseTicks(shield);
    }

    public static float healthFraction(ItemStack stack, LivingEntity holder)
    {
        float fraction = tierOf(stack).fraction(isSmall(stack));
        if (holder != null)
        {
            AttributeInstance attr = holder.getAttribute(ModAttributes.SHIELD_ABSORB.get());
            if (attr != null)
            {
                fraction += (float) attr.getValue();
            }
        }
        return Mth.clamp(fraction, 0.01f, 2.0f);
    }

    public static float maxHp(ItemStack stack, LivingEntity holder)
    {
        float maxHealth = holder != null ? holder.getMaxHealth() : 20.0f;
        float max = maxHealth * healthFraction(stack, holder);
        if (holder != null)
        {
            AttributeInstance attr = holder.getAttribute(ModAttributes.SHIELD_INTEGRITY.get());
            if (attr != null)
            {
                max += (float) attr.getValue();
            }
        }
        return Math.max(1.0f, max);
    }

    public static float getHp(ItemStack stack)
    {
        CompoundTag tag = stack.getTagElement(TAG_ROOT);
        if (tag == null || !tag.contains(TAG_HP))
        {
            return -1.0f;
        }
        return Math.max(0.0f, tag.getFloat(TAG_HP));
    }

    public static void setHp(ItemStack stack, float hp, LivingEntity holder)
    {
        float max = maxHp(stack, holder);
        CompoundTag tag = stack.getOrCreateTagElement(TAG_ROOT);
        tag.putFloat(TAG_HP, Mth.clamp(hp, 0.0f, max));
    }

    public static float ensureHp(ItemStack stack, LivingEntity holder)
    {
        float hp = getHp(stack);
        float max = maxHp(stack, holder);
        if (hp < 0.0f)
        {
            setHp(stack, max, holder);
            return max;
        }
        if (hp > max)
        {
            setHp(stack, max, holder);
            return max;
        }
        return hp;
    }

    public static long getLastHitTime(ItemStack stack)
    {
        CompoundTag tag = stack.getTagElement(TAG_ROOT);
        return tag == null || !tag.contains(TAG_LAST_HIT) ? -1L : tag.getLong(TAG_LAST_HIT);
    }

    public static void markHit(ItemStack stack, long gameTime)
    {
        stack.getOrCreateTagElement(TAG_ROOT).putLong(TAG_LAST_HIT, gameTime);
    }

    public static boolean applyBlockedHit(ItemStack stack, LivingEntity holder, float damage, Level level)
    {
        float hp = ensureHp(stack, holder);
        if (hp <= 0.0f || damage <= 0.0f)
        {
            return hp <= 0.0f;
        }
        markHit(stack, level.getGameTime());
        if (damage >= hp)
        {
            setHp(stack, 0.0f, holder);
            return true;
        }
        setHp(stack, hp - damage, holder);
        return false;
    }

    public static void tickRegen(ItemStack stack, LivingEntity holder, Level level)
    {
        if (!isGuardedShield(stack) || holder == null)
        {
            return;
        }
        float max = maxHp(stack, holder);
        float hp = ensureHp(stack, holder);
        if (hp >= max)
        {
            return;
        }
        long lastHit = getLastHitTime(stack);
        if (lastHit < 0L)
        {
            return;
        }
        long since = level.getGameTime() - lastHit;
        if (since < REGEN_DELAY_TICKS)
        {
            return;
        }
        setHp(stack, hp + max / (float) REGEN_DURATION_TICKS, holder);
    }

    public static ItemStack findDisplayShield(Player player)
    {
        if (player.isUsingItem() && isGuardedShield(player.getUseItem()))
        {
            return player.getUseItem();
        }
        if (isGuardedShield(player.getOffhandItem()))
        {
            return player.getOffhandItem();
        }
        if (isGuardedShield(player.getMainHandItem()))
        {
            return player.getMainHandItem();
        }
        return ItemStack.EMPTY;
    }

    public static boolean shouldShowHud(Player player)
    {
        ItemStack shield = findDisplayShield(player);
        if (shield.isEmpty())
        {
            return false;
        }
        if (player.isUsingItem() && isGuardedShield(player.getUseItem()))
        {
            return true;
        }
        if (player.getCooldowns().isOnCooldown(shield.getItem()))
        {
            return true;
        }
        float max = maxHp(shield, player);
        float hp = getHp(shield);
        return hp >= 0.0f && hp < max - 0.05f;
    }

    public static float hudRatio(Player player)
    {
        ItemStack shield = findDisplayShield(player);
        if (shield.isEmpty())
        {
            return 0.0f;
        }
        float max = maxHp(shield, player);
        float hp = getHp(shield);
        if (hp < 0.0f)
        {
            hp = max;
        }
        return max <= 0.0f ? 0.0f : Mth.clamp(hp / max, 0.0f, 1.0f);
    }
}
