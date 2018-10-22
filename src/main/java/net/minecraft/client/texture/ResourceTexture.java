package net.minecraft.client.texture;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4277;
import net.minecraft.client.resource.metadata.TextureResourceMetadata;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ResourceTexture extends AbstractTexture {
    private static final Logger LOGGER = LogManager.getLogger();
    protected final Identifier field_6555;

    public ResourceTexture(Identifier identifier) {
        this.field_6555 = identifier;
    }

    @Override
    public void load(ResourceManager manager) throws IOException {
        try (
            Resource resource = manager.getResource(this.field_6555);
            class_4277 autoCloseable = class_4277.method_19472(resource.getInputStream());
        ) {
            boolean bl = false;
            boolean bl2 = false;
            if (resource.hasMetadata()) {
                try {
                    TextureResourceMetadata textureResourceMetadata = resource.method_21371(TextureResourceMetadata.field_21050);
                    if (textureResourceMetadata != null) {
                        bl = textureResourceMetadata.method_5980();
                        bl2 = textureResourceMetadata.method_5981();
                    }
                } catch (RuntimeException runtimeException) {
                    LOGGER.warn("Failed reading metadata of: {}", this.field_6555, runtimeException);
                }
            }

            this.method_19530();
            TextureUtil.prepareImage(this.getGlId(), 0, autoCloseable.method_19458(), autoCloseable.method_19478());
            autoCloseable.method_19463(0, 0, 0, 0, 0, autoCloseable.method_19458(), autoCloseable.method_19478(), bl, bl2, false);
        }
    }
}

