package grgs.primalcraft.item;

import grgs.primalcraft.PrimalCraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Material bonus damage for bows/crossbows/tridents, and client texture tags for thrown tridents.
 * <p>
 * Bow/crossbow bonus is applied as <b>flat final damage</b> on hit (+1 per tier), not to arrow
 * baseDamage (which would be multiplied by velocity).
 */
@Mod.EventBusSubscriber(modid = PrimalCraft.MODID)
public final class RangedWeaponEvents
{
    public static final String TAG_ARROW_BONUS = PrimalCraft.MODID + ":ArrowBonus";

    /** Owner entity id → tier, used so client renderers see the right texture (NBT is not auto-synced). */
    private static final Map<Integer, RangedWeaponTier> PENDING_TRIDENT_TIER = new ConcurrentHashMap<>();

    private RangedWeaponEvents()
    {
    }

    @SubscribeEvent
    public static void onUseItemStop(LivingEntityUseItemEvent.Stop event)
    {
        ItemStack stack = event.getItem();
        if (stack.getItem() instanceof ModTridentItem trident)
        {
            PENDING_TRIDENT_TIER.put(event.getEntity().getId(), trident.tier());
        }
    }

    @SubscribeEvent
    public static void onProjectileJoin(EntityJoinLevelEvent event)
    {
        if (event.getEntity() instanceof ThrownTrident trident)
        {
            stampTrident(trident);
            return;
        }
        if (!(event.getEntity() instanceof AbstractArrow arrow))
        {
            return;
        }
        if (!(arrow.getOwner() instanceof LivingEntity living))
        {
            return;
        }
        float bonus = bonusOf(living.getUseItem());
        if (bonus <= 0.0f)
        {
            bonus = Math.max(bonusOf(living.getMainHandItem()), bonusOf(living.getOffhandItem()));
        }
        if (bonus > 0.0f)
        {
            // Stamp only — applied on hit as flat damage (not multiplied by arrow speed).
            arrow.getPersistentData().putFloat(TAG_ARROW_BONUS, bonus);
        }
    }

    @SubscribeEvent
    public static void onProjectileHurt(LivingHurtEvent event)
    {
        Entity direct = event.getSource().getDirectEntity();
        if (direct instanceof ThrownTrident trident)
        {
            float bonus = trident.getPersistentData().getFloat(ModTridentTextures.TAG_BONUS);
            if (bonus <= 0.0f)
            {
                RangedWeaponTier tier = tierOf(trident);
                if (tier != null)
                {
                    bonus = tier.bonusDamage();
                }
            }
            if (bonus > 0.0f)
            {
                event.setAmount(event.getAmount() + bonus);
            }
            return;
        }
        if (direct instanceof AbstractArrow arrow)
        {
            float bonus = arrow.getPersistentData().getFloat(TAG_ARROW_BONUS);
            if (bonus > 0.0f)
            {
                event.setAmount(event.getAmount() + bonus);
            }
        }
    }

    private static void stampTrident(ThrownTrident trident)
    {
        RangedWeaponTier tier = null;
        Entity owner = trident.getOwner();
        if (owner != null)
        {
            tier = PENDING_TRIDENT_TIER.remove(owner.getId());
        }
        if (tier == null)
        {
            tier = tierFromOwnerHands(trident);
        }
        if (tier == null)
        {
            return;
        }
        trident.getPersistentData().putFloat(ModTridentTextures.TAG_BONUS, tier.bonusDamage());
        trident.getPersistentData().putString(
                ModTridentTextures.TAG_TEXTURE,
                ModTridentTextures.entityTexture(tier).toString());
        trident.getPersistentData().putInt(ModTridentTextures.TAG_TIER, tier.ordinal());
    }

    private static RangedWeaponTier tierOf(ThrownTrident trident)
    {
        if (trident.getPersistentData().contains(ModTridentTextures.TAG_TIER))
        {
            int ord = trident.getPersistentData().getInt(ModTridentTextures.TAG_TIER);
            RangedWeaponTier[] values = RangedWeaponTier.values();
            if (ord >= 0 && ord < values.length)
            {
                return values[ord];
            }
        }
        return null;
    }

    private static RangedWeaponTier tierFromOwnerHands(ThrownTrident trident)
    {
        if (!(trident.getOwner() instanceof LivingEntity living))
        {
            return null;
        }
        if (living.getUseItem().getItem() instanceof ModTridentItem mod)
        {
            return mod.tier();
        }
        if (living.getMainHandItem().getItem() instanceof ModTridentItem mod)
        {
            return mod.tier();
        }
        if (living.getOffhandItem().getItem() instanceof ModTridentItem mod)
        {
            return mod.tier();
        }
        return null;
    }

    private static float bonusOf(ItemStack stack)
    {
        if (stack.getItem() instanceof ModBowItem bow)
        {
            return bow.bonusDamage();
        }
        if (stack.getItem() instanceof ModCrossbowItem crossbow)
        {
            return crossbow.bonusDamage();
        }
        return 0.0f;
    }
}
