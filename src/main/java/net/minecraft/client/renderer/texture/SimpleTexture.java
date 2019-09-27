package net.minecraft.client.renderer.texture;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.Closeable;
import java.io.IOException;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resources.metadata.texture.TextureMetadataSection;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class SimpleTexture extends AbstractTexture {
    private static final Logger LOGGER = LogManager.getLogger();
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
    public static class TextureImage implements Closeable {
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
                Resource resource = resourceManager.getResource(resourceLocation);
                Throwable var3 = null;

                TextureImage var6;
                try {
                    NativeImage nativeImage = NativeImage.read(resource.getInputStream());
                    TextureMetadataSection textureMetadataSection = null;

                    try {
                        textureMetadataSection = (TextureMetadataSection)resource.getMetadata(TextureMetadataSection.SERIALIZER);
                    } catch (RuntimeException var17) {
                        SimpleTexture.LOGGER.warn((String)"Failed reading metadata of: {}", (Object)resourceLocation, (Object)var17);
                    }

                    var6 = new TextureImage(textureMetadataSection, nativeImage);
                } catch (Throwable var18) {
                    var3 = var18;
                    throw var18;
                } finally {
                    if (resource != null) {
                        if (var3 != null) {
                            try {
                                resource.close();
                            } catch (Throwable var16) {
                                var3.addSuppressed(var16);
                            }
                        } else {
                            resource.close();
                        }
                    }

                }

                return var6;
            } catch (IOException var20) {
                return new TextureImage(var20);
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

