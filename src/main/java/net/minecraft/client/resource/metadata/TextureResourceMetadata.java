package net.minecraft.client.resource.metadata;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.metadata.ResourceMetadataSerializer;

@Environment(EnvType.CLIENT)
public record TextureResourceMetadata(boolean blur, boolean clamp, boolean darkenedCutoutMipmap) {
    public static final boolean field_32980 = false;
    public static final boolean field_32981 = false;
    public static final boolean field_63618 = false;
    public static final Codec<TextureResourceMetadata> CODEC = RecordCodecBuilder.create(
        instance -> instance.group(
                Codec.BOOL.optionalFieldOf("blur", false).forGetter(TextureResourceMetadata::blur),
                Codec.BOOL.optionalFieldOf("clamp", false).forGetter(TextureResourceMetadata::clamp),
                Codec.BOOL.optionalFieldOf("darkened_cutout_mipmap", false).forGetter(TextureResourceMetadata::darkenedCutoutMipmap)
            )
            .apply(instance, TextureResourceMetadata::new)
    );
    public static final ResourceMetadataSerializer<TextureResourceMetadata> SERIALIZER = new ResourceMetadataSerializer<>("texture", CODEC);
}

