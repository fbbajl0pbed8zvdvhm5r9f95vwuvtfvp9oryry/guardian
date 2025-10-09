package net.minecraft.client.renderer.chunk;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureManager;

@Environment(EnvType.CLIENT)
public enum ChunkSectionLayer {
    SOLID(RenderPipelines.SOLID, 4194304, false),
    CUTOUT(RenderPipelines.CUTOUT, 4194304, false),
    TRANSLUCENT(RenderPipelines.TRANSLUCENT, 786432, true),
    TRIPWIRE(RenderPipelines.TRIPWIRE, 1536, true);

    private final RenderPipeline pipeline;
    private final int bufferSize;
    private final boolean sortOnUpload;
    private final String label;

    ChunkSectionLayer(final RenderPipeline renderPipeline, final int i, final boolean bl) {
        this.pipeline = renderPipeline;
        this.bufferSize = i;
        this.sortOnUpload = bl;
        this.label = this.toString().toLowerCase(Locale.ROOT);
    }

    public RenderPipeline pipeline() {
        return this.pipeline;
    }

    public int bufferSize() {
        return this.bufferSize;
    }

    public String label() {
        return this.label;
    }

    public boolean sortOnUpload() {
        return this.sortOnUpload;
    }

    public AbstractTexture texture() {
        TextureManager textureManager = Minecraft.getInstance().getTextureManager();
        return textureManager.getTexture(TextureAtlas.LOCATION_BLOCKS);
    }
}

