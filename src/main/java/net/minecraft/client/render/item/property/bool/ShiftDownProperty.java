package net.minecraft.client.render.item.property.bool;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
public record ShiftDownProperty() implements BooleanProperty {
    public static final MapCodec<ShiftDownProperty> CODEC = MapCodec.unit(new ShiftDownProperty());

    @Override
    public boolean getValue(ItemStack stack, @Nullable ClientWorld world, @Nullable LivingEntity user, int seed) {
        return Screen.hasShiftDown();
    }

    @Override
    public MapCodec<ShiftDownProperty> getCodec() {
        return CODEC;
    }
}

