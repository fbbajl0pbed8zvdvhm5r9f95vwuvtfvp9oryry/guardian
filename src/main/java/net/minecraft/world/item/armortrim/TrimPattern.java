package net.minecraft.world.item.armortrim;

import com.mojang.datafixers.util.Function4;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.resources.RegistryFixedCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

public record TrimPattern(ResourceLocation assetId, Holder<Item> templateItem, Component description, boolean decal) {
    public static final Codec<TrimPattern> DIRECT_CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(ResourceLocation.CODEC.fieldOf("asset_id").forGetter(TrimPattern::assetId), RegistryFixedCodec.create(Registries.ITEM).fieldOf("template_item").forGetter(TrimPattern::templateItem), ComponentSerialization.CODEC.fieldOf("description").forGetter(TrimPattern::description), Codec.BOOL.fieldOf("decal").orElse(false).forGetter(TrimPattern::decal)).apply(instance, (Function4)(TrimPattern::new));
    });
    public static final Codec<Holder<TrimPattern>> CODEC;

    public TrimPattern(ResourceLocation resourceLocation, Holder<Item> holder, Component component, boolean bl) {
        this.assetId = resourceLocation;
        this.templateItem = holder;
        this.description = component;
        this.decal = bl;
    }

    public Component copyWithStyle(Holder<TrimMaterial> holder) {
        return this.description.copy().withStyle(((TrimMaterial)holder.value()).description().getStyle());
    }

    public ResourceLocation assetId() {
        return this.assetId;
    }

    public Holder<Item> templateItem() {
        return this.templateItem;
    }

    public Component description() {
        return this.description;
    }

    public boolean decal() {
        return this.decal;
    }

    static {
        CODEC = RegistryFileCodec.create(Registries.TRIM_PATTERN, DIRECT_CODEC);
    }
}

