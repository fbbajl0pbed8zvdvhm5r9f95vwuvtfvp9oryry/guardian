package net.minecraft.client.render.texture;

import com.mojang.blaze3d.platform.GlStateManager;
import java.io.IOException;
import java.util.concurrent.Executor;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.manager.ResourceManager;

@Environment(EnvType.CLIENT)
public interface Texture {
    void pushFilter(boolean bl, boolean bl2);

    void popFilter();

    void load(ResourceManager resourceManager) throws IOException;

    int getGlId();

    default void bind() {
        GlStateManager.bindTexture(this.getGlId());
    }

    default void m_88148470(TextureManager textureManager, ResourceManager resourceManager, Identifier identifier, Executor executor) {
        textureManager.register(identifier, this);
    }
}

