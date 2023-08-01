package net.minecraft.client.renderer.texture.atlas;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collection;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.metadata.MetadataSectionSerializer;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceMetadata;
import net.minecraft.util.Mth;
import org.slf4j.Logger;

@FunctionalInterface
@Environment(EnvType.CLIENT)
public interface SpriteResourceLoader {
    Logger LOGGER = LogUtils.getLogger();

    static SpriteResourceLoader create(Collection<MetadataSectionSerializer<?>> collection) {
        return (resourceLocation, resource) -> {
            ResourceMetadata resourceMetadata2;
            try {
                resourceMetadata2 = resource.metadata().copySections(collection);
            } catch (Exception var9) {
                LOGGER.error((String)"Unable to parse metadata from {}", (Object)resourceLocation, (Object)var9);
                return null;
            }

            NativeImage nativeImage3;
            try {
                InputStream inputStream = resource.open();

                try {
                    nativeImage3 = NativeImage.read(inputStream);
                } catch (Throwable var10) {
                    if (inputStream != null) {
                        try {
                            inputStream.close();
                        } catch (Throwable var8) {
                            var10.addSuppressed(var8);
                        }
                    }

                    throw var10;
                }

                if (inputStream != null) {
                    inputStream.close();
                }
            } catch (IOException var11) {
                LOGGER.error((String)"Using missing texture, unable to load {}", (Object)resourceLocation, (Object)var11);
                return null;
            }

            AnimationMetadataSection animationMetadataSection = (AnimationMetadataSection)resourceMetadata2.getSection(AnimationMetadataSection.SERIALIZER).orElse(AnimationMetadataSection.EMPTY);
            FrameSize frameSize = animationMetadataSection.calculateFrameSize(nativeImage3.getWidth(), nativeImage3.getHeight());
            if (Mth.isMultipleOf(nativeImage3.getWidth(), frameSize.width()) && Mth.isMultipleOf(nativeImage3.getHeight(), frameSize.height())) {
                return new SpriteContents(resourceLocation, frameSize, nativeImage3, resourceMetadata2);
            } else {
                LOGGER.error("Image {} size {},{} is not multiple of frame size {},{}", resourceLocation, nativeImage3.getWidth(), nativeImage3.getHeight(), frameSize.width(), frameSize.height());
                nativeImage3.close();
                return null;
            }
        };
    }

    @Nullable
    SpriteContents loadSprite(ResourceLocation var1, Resource var2);
}

