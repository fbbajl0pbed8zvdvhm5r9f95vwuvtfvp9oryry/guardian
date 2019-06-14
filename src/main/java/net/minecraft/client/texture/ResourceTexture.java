package net.minecraft.client.texture;

import com.mojang.blaze3d.platform.TextureUtil;
import java.io.Closeable;
import java.io.IOException;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.metadata.TextureResourceMetadata;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ResourceTexture extends AbstractTexture {
    private static final Logger LOGGER = LogManager.getLogger();
    protected final Identifier location;

    public ResourceTexture(Identifier identifier) {
        this.location = identifier;
    }

    @Override
    public void load(ResourceManager resourceManager) throws IOException {
        try (ResourceTexture.TextureData textureData = this.loadTextureData(resourceManager)) {
            boolean bl = false;
            boolean bl2 = false;
            textureData.checkException();
            TextureResourceMetadata textureResourceMetadata = textureData.method_18155();
            if (textureResourceMetadata != null) {
                bl = textureResourceMetadata.shouldBlur();
                bl2 = textureResourceMetadata.shouldClamp();
            }

            this.bindTexture();
            TextureUtil.prepareImage(this.getGlId(), 0, textureData.getImage().getWidth(), textureData.getImage().getHeight());
            textureData.getImage().upload(0, 0, 0, 0, 0, textureData.getImage().getWidth(), textureData.getImage().getHeight(), bl, bl2, false);
        }
    }

    protected ResourceTexture.TextureData loadTextureData(ResourceManager resourceManager) {
        return ResourceTexture.TextureData.load(resourceManager, this.location);
    }

    @Environment(EnvType.CLIENT)
    public static class TextureData implements Closeable {
        private final TextureResourceMetadata field_17895;
        private final NativeImage image;
        private final IOException exception;

        public TextureData(IOException iOException) {
            this.exception = iOException;
            this.field_17895 = null;
            this.image = null;
        }

        public TextureData(@Nullable TextureResourceMetadata textureResourceMetadata, NativeImage nativeImage) {
            this.exception = null;
            this.field_17895 = textureResourceMetadata;
            this.image = nativeImage;
        }

        public static ResourceTexture.TextureData load(ResourceManager resourceManager, Identifier identifier) {
            try (Resource resource = resourceManager.getResource(identifier)) {
                NativeImage nativeImage = NativeImage.fromInputStream(resource.getInputStream());
                TextureResourceMetadata textureResourceMetadata = null;

                try {
                    textureResourceMetadata = resource.getMetadata(TextureResourceMetadata.field_5344);
                } catch (RuntimeException runtimeException) {
                    ResourceTexture.LOGGER.warn("Failed reading metadata of: {}", identifier, runtimeException);
                }

                return new ResourceTexture.TextureData(textureResourceMetadata, nativeImage);
            } catch (IOException iOException) {
                return new ResourceTexture.TextureData(iOException);
            }
        }

        @Nullable
        public TextureResourceMetadata method_18155() {
            return this.field_17895;
        }

        public NativeImage getImage() throws IOException {
            if (this.exception != null) {
                throw this.exception;
            } else {
                return this.image;
            }
        }

        @Override
        public void close() {
            if (this.image != null) {
                this.image.close();
            }
        }

        public void checkException() throws IOException {
            if (this.exception != null) {
                throw this.exception;
            }
        }
    }
}

