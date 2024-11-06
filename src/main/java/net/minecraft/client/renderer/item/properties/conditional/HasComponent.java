package net.minecraft.client.renderer.item.properties.conditional;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

@Environment(EnvType.CLIENT)
public record HasComponent(DataComponentType<?> componentType) implements ConditionalItemModelProperty {
    public static final MapCodec<HasComponent> MAP_CODEC = RecordCodecBuilder.mapCodec(
        instance -> instance.group(BuiltInRegistries.DATA_COMPONENT_TYPE.byNameCodec().fieldOf("component").forGetter(HasComponent::componentType))
            .apply(instance, HasComponent::new)
    );

    @Override
    public boolean get(ItemStack itemStack, @Nullable ClientLevel clientLevel, @Nullable LivingEntity livingEntity, int i) {
        return itemStack.has(this.componentType);
    }

    @Override
    public MapCodec<HasComponent> type() {
        return MAP_CODEC;
    }
}

