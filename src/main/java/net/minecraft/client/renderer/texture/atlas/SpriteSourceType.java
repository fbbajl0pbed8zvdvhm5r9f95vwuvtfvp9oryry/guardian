package net.minecraft.client.renderer.texture.atlas;

import com.mojang.serialization.Codec;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public record SpriteSourceType(Codec<? extends SpriteSource> codec) {
    public SpriteSourceType(Codec<? extends SpriteSource> codec) {
        this.codec = codec;
    }

    public Codec<? extends SpriteSource> codec() {
        return this.codec;
    }
}

