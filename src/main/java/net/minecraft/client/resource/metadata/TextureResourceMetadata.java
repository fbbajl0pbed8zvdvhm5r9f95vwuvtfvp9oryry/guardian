package net.minecraft.client.resource.metadata;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.texture.MipmapStrategy;
import net.minecraft.resource.metadata.ResourceMetadataSerializer;

@Environment(EnvType.CLIENT)
public record TextureResourceMetadata(boolean blur, boolean clamp, MipmapStrategy mipmapStrategy) {
    public static final boolean field_32980 = false;
    public static final boolean field_32981 = false;
    public static final Codec<TextureResourceMetadata> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                Codec.BOOL.optionalFieldOf("blur", false).forGetter(TextureResourceMetadata::blur),
                Codec.BOOL.optionalFieldOf("clamp", false).forGetter(TextureResourceMetadata::clamp),
                MipmapStrategy.CODEC.optionalFieldOf("mipmap_strategy", MipmapStrategy.AUTO).forGetter(TextureResourceMetadata::mipmapStrategy)
            )
            .apply(instance, TextureResourceMetadata::new)
    );
    public static final ResourceMetadataSerializer<TextureResourceMetadata> SERIALIZER = new ResourceMetadataSerializer<>("texture", CODEC);
}

