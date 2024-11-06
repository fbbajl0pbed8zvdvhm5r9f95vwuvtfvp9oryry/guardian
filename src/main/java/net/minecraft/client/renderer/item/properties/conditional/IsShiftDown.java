package net.minecraft.client.renderer.item.properties.conditional;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

@Environment(EnvType.CLIENT)
public record IsShiftDown() implements ConditionalItemModelProperty {
    public static final MapCodec<IsShiftDown> MAP_CODEC = MapCodec.unit(new IsShiftDown());

    @Override
    public boolean get(ItemStack itemStack, @Nullable ClientLevel clientLevel, @Nullable LivingEntity livingEntity, int i) {
        return Screen.hasShiftDown();
    }

    @Override
    public MapCodec<IsShiftDown> type() {
        return MAP_CODEC;
    }
}

