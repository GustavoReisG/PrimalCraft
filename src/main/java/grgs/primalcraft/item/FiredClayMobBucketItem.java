package grgs.primalcraft.item;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MobBucketItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluids;

import java.util.function.Supplier;

/** Fired clay water bucket holding a mob; emptying returns the fired clay bucket instead of an iron one. */
public class FiredClayMobBucketItem extends MobBucketItem
{
    public FiredClayMobBucketItem(Supplier<? extends EntityType<?>> entity, Supplier<? extends SoundEvent> emptySound,
                                  Properties properties)
    {
        super(entity, () -> Fluids.WATER, emptySound, properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand)
    {
        InteractionResultHolder<ItemStack> result = super.use(level, player, hand);
        if (result.getObject().is(Items.BUCKET))
        {
            return new InteractionResultHolder<>(result.getResult(), new ItemStack(ModItems.FIRED_CLAY_BUCKET.get()));
        }
        return result;
    }
}
