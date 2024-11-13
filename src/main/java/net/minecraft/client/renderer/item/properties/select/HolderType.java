package net.minecraft.client.renderer.item.properties.select;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

@Environment(EnvType.CLIENT)
public record HolderType() implements SelectItemModelProperty<ResourceKey<EntityType<?>>> {
    public static final SelectItemModelProperty.Type<HolderType, ResourceKey<EntityType<?>>> TYPE = SelectItemModelProperty.Type.create(
        MapCodec.unit(new HolderType()), ResourceKey.codec(Registries.ENTITY_TYPE)
    );

    @Nullable
    public ResourceKey<EntityType<?>> get(
        ItemStack itemStack, @Nullable ClientLevel clientLevel, @Nullable LivingEntity livingEntity, int i, ItemDisplayContext itemDisplayContext
    ) {
        return livingEntity == null ? null : livingEntity.getType().builtInRegistryHolder().key();
    }

    @Override
    public SelectItemModelProperty.Type<HolderType, ResourceKey<EntityType<?>>> type() {
        return TYPE;
    }
}

