package net.minecraft.world.item.armortrim;

import com.mojang.datafixers.util.Function5;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.resources.RegistryFixedCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.Item;

public record TrimMaterial(String assetName, Holder<Item> ingredient, float itemModelIndex, Map<ArmorMaterials, String> overrideArmorMaterials, Component description) {
    public static final Codec<TrimMaterial> DIRECT_CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(ExtraCodecs.RESOURCE_PATH_CODEC.fieldOf("asset_name").forGetter(TrimMaterial::assetName), RegistryFixedCodec.create(Registries.ITEM).fieldOf("ingredient").forGetter(TrimMaterial::ingredient), Codec.FLOAT.fieldOf("item_model_index").forGetter(TrimMaterial::itemModelIndex), Codec.unboundedMap(ArmorMaterials.CODEC, Codec.STRING).optionalFieldOf("override_armor_materials", Map.of()).forGetter(TrimMaterial::overrideArmorMaterials), ComponentSerialization.CODEC.fieldOf("description").forGetter(TrimMaterial::description)).apply(instance, (Function5)(TrimMaterial::new));
    });
    public static final Codec<Holder<TrimMaterial>> CODEC;

    public TrimMaterial(String string, Holder<Item> holder, float f, Map<ArmorMaterials, String> map, Component component) {
        this.assetName = string;
        this.ingredient = holder;
        this.itemModelIndex = f;
        this.overrideArmorMaterials = map;
        this.description = component;
    }

    public static TrimMaterial create(String string, Item item, float f, Component component, Map<ArmorMaterials, String> map) {
        return new TrimMaterial(string, BuiltInRegistries.ITEM.wrapAsHolder(item), f, map, component);
    }

    public String assetName() {
        return this.assetName;
    }

    public Holder<Item> ingredient() {
        return this.ingredient;
    }

    public float itemModelIndex() {
        return this.itemModelIndex;
    }

    public Map<ArmorMaterials, String> overrideArmorMaterials() {
        return this.overrideArmorMaterials;
    }

    public Component description() {
        return this.description;
    }

    static {
        CODEC = RegistryFileCodec.create(Registries.TRIM_MATERIAL, DIRECT_CODEC);
    }
}

