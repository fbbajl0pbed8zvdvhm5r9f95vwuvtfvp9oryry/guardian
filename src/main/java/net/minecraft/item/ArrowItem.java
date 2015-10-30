package net.minecraft.item;

import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.world.World;

public class ArrowItem extends Item {
    public ArrowItem() {
        this.setCreativeModeTab(CreativeModeTab.COMBAT);
    }

    public AbstractArrowEntity asEntity(World world, ItemStack itemStack, LivingEntity livingEntity) {
        ArrowEntity arrowEntity = new ArrowEntity(world, livingEntity);
        arrowEntity.setEffects(itemStack);
        return arrowEntity;
    }
}

