package net.minecraft.client.texture;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class LayeredTexture extends AbstractTexture {
    private static final Logger LOGGER = LogManager.getLogger();
    public final List<String> locations;

    public LayeredTexture(String... locations) {
        this.locations = Lists.newArrayList(locations);
        if (this.locations.isEmpty()) {
            throw new IllegalStateException("Layered texture with no layers.");
        }
    }

    @Override
    public void load(ResourceManager resourceManager) throws IOException {
        Iterator<String> iterator = this.locations.iterator();
        String string = iterator.next();

        try (Resource resource = resourceManager.getResource(new Identifier(string))) {
            NativeImage nativeImage = NativeImage.read(resource.getInputStream());

            while (iterator.hasNext()) {
                String string2 = iterator.next();
                if (string2 != null) {
                    try (
                        Resource resource2 = resourceManager.getResource(new Identifier(string2));
                        NativeImage nativeImage2 = NativeImage.read(resource2.getInputStream());
                    ) {
                        for (int i = 0; i < nativeImage2.getHeight(); i++) {
                            for (int j = 0; j < nativeImage2.getWidth(); j++) {
                                nativeImage.blendPixel(j, i, nativeImage2.getPixelRgba(j, i));
                            }
                        }
                    }
                }
            }

            if (!RenderSystem.isOnRenderThreadOrInit()) {
                RenderSystem.recordRenderCall(() -> this.method_22805(nativeImage));
            } else {
                this.method_22805(nativeImage);
            }
        } catch (IOException iOException) {
            LOGGER.error("Couldn't load layered image", iOException);
        }
    }

    private void method_22805(NativeImage nativeImage) {
        TextureUtil.prepareImage(this.getGlId(), nativeImage.getWidth(), nativeImage.getHeight());
        nativeImage.upload(0, 0, 0, true);
    }
}

