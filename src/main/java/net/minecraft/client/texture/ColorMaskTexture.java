package net.minecraft.client.texture;

import com.mojang.blaze3d.platform.GlStateManager;
import java.io.IOException;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4277;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class ColorMaskTexture extends AbstractTexture {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Identifier identifier;
    private final List<String> names;
    private final List<DyeColor> colors;

    public ColorMaskTexture(Identifier identifier, List<String> list, List<DyeColor> list2) {
        this.identifier = identifier;
        this.names = list;
        this.colors = list2;
    }

    @Override
    public void load(ResourceManager manager) throws IOException {
        try (
            Resource resource = manager.getResource(this.identifier);
            class_4277 autoCloseable = class_4277.method_19472(resource.getInputStream());
            class_4277 autoCloseable2 = new class_4277(autoCloseable.method_19458(), autoCloseable.method_19478(), false);
        ) {
            autoCloseable2.method_19470(autoCloseable);

            for (int i = 0; i < 17 && i < this.names.size() && i < this.colors.size(); i++) {
                String string = this.names.get(i);
                if (string != null) {
                    try (
                        Resource resource2 = manager.getResource(new Identifier(string));
                        class_4277 autoCloseable3 = class_4277.method_19472(resource2.getInputStream());
                    ) {
                        int j = this.colors.get(i).method_14222();
                        if (autoCloseable3.method_19458() == autoCloseable2.method_19458() && autoCloseable3.method_19478() == autoCloseable2.method_19478()) {
                            for (int k = 0; k < autoCloseable3.method_19478(); k++) {
                                for (int l = 0; l < autoCloseable3.method_19458(); l++) {
                                    int m = autoCloseable3.method_19459(l, k);
                                    if ((m & 0xFF000000) != 0) {
                                        int n = (m & 0xFF) << 24 & 0xFF000000;
                                        int o = autoCloseable.method_19459(l, k);
                                        int p = MathHelper.multiplyColors(o, j) & 16777215;
                                        autoCloseable2.method_19479(l, k, n | p);
                                    }
                                }
                            }
                        }
                    }
                }
            }

            TextureUtil.prepareImage(this.getGlId(), autoCloseable2.method_19458(), autoCloseable2.method_19478());
            GlStateManager.method_19122(3357, Float.MAX_VALUE);
            autoCloseable2.method_19466(0, 0, 0, false);
            GlStateManager.method_19122(3357, 0.0F);
        } catch (IOException iOException) {
            LOGGER.error("Couldn't load layered color mask image", iOException);
        }
    }
}

