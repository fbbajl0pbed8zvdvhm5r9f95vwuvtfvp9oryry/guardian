package net.minecraft.client.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.item.model.ItemModel;
import net.minecraft.client.render.item.model.ItemModelTypes;

@Environment(EnvType.CLIENT)
public record ItemAsset(ItemModel.Unbaked model) {
    public static final Codec<ItemAsset> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(ItemModelTypes.CODEC.fieldOf("model").forGetter(ItemAsset::model)).apply(instance, ItemAsset::new)
    );
}

