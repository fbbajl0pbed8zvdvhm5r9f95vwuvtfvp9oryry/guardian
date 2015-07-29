package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.world.World;

public interface ItemProperty {
    @Environment(EnvType.CLIENT)
    float apply(ItemStack itemStack, World world, LivingEntity livingEntity);
}

