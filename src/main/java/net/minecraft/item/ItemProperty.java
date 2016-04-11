package net.minecraft.item;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.world.World;

public interface ItemProperty {
    @Environment(EnvType.CLIENT)
    float apply(ItemStack itemStack, @Nullable World world, @Nullable LivingEntity livingEntity);
}

