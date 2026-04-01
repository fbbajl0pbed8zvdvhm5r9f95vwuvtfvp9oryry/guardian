package net.minecraft.world.entity.livingblock.hurt;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.livingblock.LivingBlock;
import net.minecraft.world.item.DispensibleContainerItem;

public class EmptyContentOnDeath implements OnHurt {
    @Override
    public void apply(final LivingBlock livingBlock, final ServerLevel level, final DamageSource source, final float damage, final boolean fatalDamage) {
        if (fatalDamage && livingBlock.getItemStack().getItem() instanceof DispensibleContainerItem bucketItem) {
            boolean result = bucketItem.emptyContents(null, livingBlock.level(), livingBlock.blockPosition(), null);
            if (bucketItem.emptyContents(null, livingBlock.level(), livingBlock.blockPosition(), null)) {
                bucketItem.checkExtraContent(null, livingBlock.level(), livingBlock.getItemStack(), livingBlock.blockPosition());
            }
        }
    }
}

