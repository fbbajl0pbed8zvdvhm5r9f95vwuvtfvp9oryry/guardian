package net.minecraft.client.render.texture;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.TextureUtil;
import java.io.Closeable;
import java.io.IOException;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.metadata.TextureMetadata;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.manager.ResourceManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class SimpleTexture extends AbstractTexture {
    private static final Logger LOGGER = LogManager.getLogger();
    protected final Identifier location;

    public SimpleTexture(Identifier identifier) {
        this.location = identifier;
    }

    @Override
    public void load(ResourceManager resourceManager) throws IOException {
        try (SimpleTexture.C_9355505 c_9355505 = this.m_8770517(resourceManager)) {
            boolean bl = false;
            boolean bl2 = false;
            c_9355505.m_1586879();
            TextureMetadata textureMetadata = c_9355505.m_2691427();
            if (textureMetadata != null) {
                bl = textureMetadata.hasBlur();
                bl2 = textureMetadata.isClamped();
            }

            this.bind();
            TextureUtil.prepareImage(this.getGlId(), 0, c_9355505.m_6473741().getWidth(), c_9355505.m_6473741().getHeight());
            c_9355505.m_6473741().upload(0, 0, 0, 0, 0, c_9355505.m_6473741().getWidth(), c_9355505.m_6473741().getHeight(), bl, bl2, false);
        }
    }

    protected SimpleTexture.C_9355505 m_8770517(ResourceManager resourceManager) {
        return SimpleTexture.C_9355505.m_2931065(resourceManager, this.location);
    }

    @Environment(EnvType.CLIENT)
    public static class C_9355505 implements Closeable {
        private final TextureMetadata f_1247834;
        private final NativeImage f_3365891;
        private final IOException f_2820226;

        public C_9355505(IOException iOException) {
            this.f_2820226 = iOException;
            this.f_1247834 = null;
            this.f_3365891 = null;
        }

        public C_9355505(@Nullable TextureMetadata textureMetadata, NativeImage nativeImage) {
            this.f_2820226 = null;
            this.f_1247834 = textureMetadata;
            this.f_3365891 = nativeImage;
        }

        public static SimpleTexture.C_9355505 m_2931065(ResourceManager resourceManager, Identifier identifier) {
            try (Resource resource = resourceManager.getResource(identifier)) {
                NativeImage nativeImage = NativeImage.read(resource.asStream());
                TextureMetadata textureMetadata = null;

                try {
                    textureMetadata = resource.getMetadata(TextureMetadata.SERIALIZER);
                } catch (RuntimeException runtimeException) {
                    SimpleTexture.LOGGER.warn("Failed reading metadata of: {}", identifier, runtimeException);
                }

                return new SimpleTexture.C_9355505(textureMetadata, nativeImage);
            } catch (IOException iOException) {
                return new SimpleTexture.C_9355505(iOException);
            }
        }

        @Nullable
        public TextureMetadata m_2691427() {
            return this.f_1247834;
        }

        public NativeImage m_6473741() throws IOException {
            if (this.f_2820226 != null) {
                throw this.f_2820226;
            } else {
                return this.f_3365891;
            }
        }

        @Override
        public void close() {
            if (this.f_3365891 != null) {
                this.f_3365891.close();
            }
        }

        public void m_1586879() throws IOException {
            if (this.f_2820226 != null) {
                throw this.f_2820226;
            }
        }
    }
}

