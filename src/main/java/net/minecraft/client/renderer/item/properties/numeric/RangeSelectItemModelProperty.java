package net.minecraft.client.renderer.item.properties.numeric;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

@Environment(EnvType.CLIENT)
public interface RangeSelectItemModelProperty {
    float get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed);

    MapCodec<? extends RangeSelectItemModelProperty> type();
}

