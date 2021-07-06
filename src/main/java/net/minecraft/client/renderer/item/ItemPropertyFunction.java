package net.minecraft.client.renderer.item;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

@Deprecated
@Environment(EnvType.CLIENT)
public interface ItemPropertyFunction {
    float call(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed);
}

