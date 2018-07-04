package net.minecraft.unmapped;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.font.GlyphProvider;
import net.minecraft.resource.manager.ResourceManager;

@Environment(EnvType.CLIENT)
public interface C_5410101 {
    @Nullable
    GlyphProvider m_9673130(ResourceManager resourceManager);
}

