package net.minecraft.client.render.texture;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.platform.NativeImage;
import net.minecraft.client.renderer.system.TextureUtil;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.manager.ResourceManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class LayeredTexture extends AbstractTexture {
    private static final Logger LOGGER = LogManager.getLogger();
    public final List<String> paths;

    public LayeredTexture(String... strings) {
        this.paths = Lists.newArrayList(strings);
        if (this.paths.isEmpty()) {
            throw new IllegalStateException("Layered texture with no layers.");
        }
    }

    @Override
    public void load(ResourceManager resourceManager) throws IOException {
        Iterator<String> iterator = this.paths.iterator();
        String string = iterator.next();

        try (
            Resource resource = resourceManager.getResource(new Identifier(string));
            NativeImage nativeImage = NativeImage.read(resource.asStream());
        ) {
            while (true) {
                if (!iterator.hasNext()) {
                    TextureUtil.prepareImage(this.getGlId(), nativeImage.getWidth(), nativeImage.getHeight());
                    nativeImage.upload(0, 0, 0, false);
                    break;
                }

                String string2 = iterator.next();
                if (string2 != null) {
                    try (
                        Resource resource2 = resourceManager.getResource(new Identifier(string2));
                        NativeImage nativeImage2 = NativeImage.read(resource2.asStream());
                    ) {
                        for (int i = 0; i < nativeImage2.getHeight(); i++) {
                            for (int j = 0; j < nativeImage2.getWidth(); j++) {
                                nativeImage.blendPixel(j, i, nativeImage2.getPixelRGBA(j, i));
                            }
                        }
                    }
                }
            }
        } catch (IOException iOException) {
            LOGGER.error("Couldn't load layered image", iOException);
        }
    }
}

