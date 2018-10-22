package net.minecraft.client.texture;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4277;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class LayeredTexture extends AbstractTexture {
    private static final Logger LOGGER = LogManager.getLogger();
    public final List<String> locations;

    public LayeredTexture(String... strings) {
        this.locations = Lists.newArrayList(strings);
        if (this.locations.isEmpty()) {
            throw new IllegalStateException("Layered texture with no layers.");
        }
    }

    @Override
    public void load(ResourceManager manager) throws IOException {
        Iterator<String> iterator = this.locations.iterator();
        String string = iterator.next();

        try (
            Resource resource = manager.getResource(new Identifier(string));
            class_4277 autoCloseable = class_4277.method_19472(resource.getInputStream());
        ) {
            while (true) {
                if (!iterator.hasNext()) {
                    TextureUtil.prepareImage(this.getGlId(), autoCloseable.method_19458(), autoCloseable.method_19478());
                    autoCloseable.method_19466(0, 0, 0, false);
                    break;
                }

                String string2 = iterator.next();
                if (string2 != null) {
                    try (
                        Resource resource2 = manager.getResource(new Identifier(string2));
                        class_4277 autoCloseable2 = class_4277.method_19472(resource2.getInputStream());
                    ) {
                        for (int i = 0; i < autoCloseable2.method_19478(); i++) {
                            for (int j = 0; j < autoCloseable2.method_19458(); j++) {
                                autoCloseable.method_19479(j, i, autoCloseable2.method_19459(j, i));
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

