package net.minecraft.client.renderer.item.properties.conditional;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

@Environment(EnvType.CLIENT)
public record IsXmas(boolean value) implements ConditionalItemModelProperty {
    public static final MapCodec<IsXmas> MAP_CODEC = MapCodec.unit(IsXmas::new);

    public IsXmas() {
        this(ChestRenderer.xmasTextures());
    }

    @Override
    public boolean get(ItemStack itemStack, @Nullable ClientLevel clientLevel, @Nullable LivingEntity livingEntity, int i) {
        return this.value;
    }

    @Override
    public MapCodec<IsXmas> type() {
        return MAP_CODEC;
    }
}

