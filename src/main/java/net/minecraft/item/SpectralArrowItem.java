package net.minecraft.item;

import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.projectile.SpectralArrowEntity;
import net.minecraft.world.World;

public class SpectralArrowItem extends ArrowItem {
    public SpectralArrowItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public AbstractArrowEntity asEntity(World world, ItemStack itemStack, LivingEntity livingEntity) {
        return new SpectralArrowEntity(world, livingEntity);
    }
}

