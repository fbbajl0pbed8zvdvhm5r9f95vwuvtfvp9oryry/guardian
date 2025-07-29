package net.minecraft.client.render.item.property.numeric;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EntityPos;

@Environment(EnvType.CLIENT)
public class CrossbowPullProperty implements NumericProperty {
    public static final MapCodec<CrossbowPullProperty> CODEC = MapCodec.unit(new CrossbowPullProperty());

    @Override
    public float getValue(ItemStack stack, @Nullable ClientWorld world, @Nullable EntityPos pos, int seed) {
        LivingEntity livingEntity = pos == null ? null : pos.getEntity();
        if (livingEntity == null) {
            return 0.0F;
        }

        if (CrossbowItem.isCharged(stack)) {
            return 0.0F;
        }

        int i = CrossbowItem.getPullTime(stack, livingEntity);
        return (float)UseDurationProperty.getTicksUsedSoFar(stack, livingEntity) / i;
    }

    @Override
    public MapCodec<CrossbowPullProperty> getCodec() {
        return CODEC;
    }
}

