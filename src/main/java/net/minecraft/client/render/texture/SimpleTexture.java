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
        try (SimpleTexture.C_87673425 c_87673425 = this.m_84315009(resourceManager)) {
            boolean bl = false;
            boolean bl2 = false;
            c_87673425.m_80088271();
            TextureMetadata textureMetadata = c_87673425.m_67759989();
            if (textureMetadata != null) {
                bl = textureMetadata.hasBlur();
                bl2 = textureMetadata.isClamped();
            }

            this.bind();
            TextureUtil.m_46691186(this.getGlId(), 0, c_87673425.m_65680129().getWidth(), c_87673425.m_65680129().getHeight());
            c_87673425.m_65680129().upload(0, 0, 0, 0, 0, c_87673425.m_65680129().getWidth(), c_87673425.m_65680129().getHeight(), bl, bl2, false);
        }
    }

    protected SimpleTexture.C_87673425 m_84315009(ResourceManager resourceManager) {
        return SimpleTexture.C_87673425.m_24911074(resourceManager, this.location);
    }

    @Environment(EnvType.CLIENT)
    public static class C_87673425 implements Closeable {
        private final TextureMetadata f_61240124;
        private final NativeImage f_48988730;
        private final IOException f_67668174;

        public C_87673425(IOException iOException) {
            this.f_67668174 = iOException;
            this.f_61240124 = null;
            this.f_48988730 = null;
        }

        public C_87673425(@Nullable TextureMetadata textureMetadata, NativeImage nativeImage) {
            this.f_67668174 = null;
            this.f_61240124 = textureMetadata;
            this.f_48988730 = nativeImage;
        }

        public static SimpleTexture.C_87673425 m_24911074(ResourceManager resourceManager, Identifier identifier) {
            try (Resource resource = resourceManager.getResource(identifier)) {
                NativeImage nativeImage = NativeImage.read(resource.asStream());
                TextureMetadata textureMetadata = null;

                try {
                    textureMetadata = resource.getMetadata(TextureMetadata.SERIALIZER);
                } catch (RuntimeException runtimeException) {
                    SimpleTexture.LOGGER.warn("Failed reading metadata of: {}", identifier, runtimeException);
                }

                return new SimpleTexture.C_87673425(textureMetadata, nativeImage);
            } catch (IOException iOException) {
                return new SimpleTexture.C_87673425(iOException);
            }
        }

        @Nullable
        public TextureMetadata m_67759989() {
            return this.f_61240124;
        }

        public NativeImage m_65680129() throws IOException {
            if (this.f_67668174 != null) {
                throw this.f_67668174;
            } else {
                return this.f_48988730;
            }
        }

        @Override
        public void close() {
            if (this.f_48988730 != null) {
                this.f_48988730.close();
            }
        }

        public void m_80088271() throws IOException {
            if (this.f_67668174 != null) {
                throw this.f_67668174;
            }
        }
    }
}

