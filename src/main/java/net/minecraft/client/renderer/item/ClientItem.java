package net.minecraft.client.renderer.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public record ClientItem(ItemModel.Unbaked model) {
    public static final Codec<ClientItem> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(ItemModels.CODEC.fieldOf("model").forGetter(ClientItem::model)).apply(instance, ClientItem::new)
    );
}

