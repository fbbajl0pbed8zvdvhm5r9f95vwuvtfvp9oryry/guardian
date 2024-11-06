package net.minecraft.client.render.item.property.bool;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.block.entity.ChestBlockEntityRenderer;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
public record XmasProperty(boolean value) implements BooleanProperty {
    public static final MapCodec<XmasProperty> CODEC = MapCodec.unit(XmasProperty::new);

    public XmasProperty() {
        this(ChestBlockEntityRenderer.isAroundChristmas());
    }

    @Override
    public boolean getValue(ItemStack stack, @Nullable ClientWorld world, @Nullable LivingEntity user, int seed) {
        return this.value;
    }

    @Override
    public MapCodec<XmasProperty> getCodec() {
        return CODEC;
    }
}

