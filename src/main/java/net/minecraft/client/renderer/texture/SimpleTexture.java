package net.minecraft.client.renderer.texture;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resources.metadata.texture.TextureMetadataSection;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class SimpleTexture extends AbstractTexture {
    static final Logger LOGGER = LogUtils.getLogger();
    protected final ResourceLocation location;

    public SimpleTexture(ResourceLocation resourceLocation) {
        this.location = resourceLocation;
    }

    public void load(ResourceManager resourceManager) throws IOException {
        TextureImage textureImage = this.getTextureImage(resourceManager);
        textureImage.throwIfError();
        TextureMetadataSection textureMetadataSection = textureImage.getTextureMetadata();
        boolean bl3;
        boolean bl4;
        if (textureMetadataSection != null) {
            bl3 = textureMetadataSection.isBlur();
            bl4 = textureMetadataSection.isClamp();
        } else {
            bl3 = false;
            bl4 = false;
        }

        NativeImage nativeImage = textureImage.getImage();
        if (!RenderSystem.isOnRenderThreadOrInit()) {
            RenderSystem.recordRenderCall(() -> {
                this.doLoad(nativeImage, bl3, bl4);
            });
        } else {
            this.doLoad(nativeImage, bl3, bl4);
        }

    }

    private void doLoad(NativeImage nativeImage, boolean bl, boolean bl2) {
        TextureUtil.prepareImage(this.getId(), 0, nativeImage.getWidth(), nativeImage.getHeight());
        nativeImage.upload(0, 0, 0, 0, 0, nativeImage.getWidth(), nativeImage.getHeight(), bl, bl2, false, true);
    }

    protected TextureImage getTextureImage(ResourceManager resourceManager) {
        return SimpleTexture.TextureImage.load(resourceManager, this.location);
    }

    @Environment(EnvType.CLIENT)
    protected static class TextureImage implements Closeable {
        @Nullable
        private final TextureMetadataSection metadata;
        @Nullable
        private final NativeImage image;
        @Nullable
        private final IOException exception;

        public TextureImage(IOException iOException) {
            this.exception = iOException;
            this.metadata = null;
            this.image = null;
        }

        public TextureImage(@Nullable TextureMetadataSection textureMetadataSection, NativeImage nativeImage) {
            this.exception = null;
            this.metadata = textureMetadataSection;
            this.image = nativeImage;
        }

        public static TextureImage load(ResourceManager resourceManager, ResourceLocation resourceLocation) {
            try {
                Resource resource = resourceManager.getResourceOrThrow(resourceLocation);
                InputStream inputStream = resource.open();

                NativeImage nativeImage2;
                try {
                    nativeImage2 = NativeImage.read(inputStream);
                } catch (Throwable var9) {
                    if (inputStream != null) {
                        try {
                            inputStream.close();
                        } catch (Throwable var7) {
                            var9.addSuppressed(var7);
                        }
                    }

                    throw var9;
                }

                if (inputStream != null) {
                    inputStream.close();
                }

                TextureMetadataSection textureMetadataSection = null;

                try {
                    textureMetadataSection = (TextureMetadataSection)resource.metadata().getSection(TextureMetadataSection.SERIALIZER).orElse((Object)null);
                } catch (RuntimeException var8) {
                    SimpleTexture.LOGGER.warn((String)"Failed reading metadata of: {}", (Object)resourceLocation, (Object)var8);
                }

                return new TextureImage(textureMetadataSection, nativeImage2);
            } catch (IOException var10) {
                return new TextureImage(var10);
            }
        }

        @Nullable
        public TextureMetadataSection getTextureMetadata() {
            return this.metadata;
        }

        public NativeImage getImage() throws IOException {
            if (this.exception != null) {
                throw this.exception;
            } else {
                return this.image;
            }
        }

        public void close() {
            if (this.image != null) {
                this.image.close();
            }

        }

        public void throwIfError() throws IOException {
            if (this.exception != null) {
                throw this.exception;
            }
        }
    }
}

