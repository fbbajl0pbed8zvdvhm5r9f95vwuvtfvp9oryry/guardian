package net.minecraft.client.resources;

import java.util.stream.Stream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

@Environment(EnvType.CLIENT)
public abstract class TextureAtlasHolder extends SimplePreparableReloadListener<TextureAtlas.Preparations> implements AutoCloseable {
    private final TextureAtlas textureAtlas;
    private final String prefix;

    public TextureAtlasHolder(TextureManager textureManager, ResourceLocation textureAtlasLocation, String prefix) {
        this.prefix = prefix;
        this.textureAtlas = new TextureAtlas(textureAtlasLocation);
        textureManager.register(this.textureAtlas.location(), this.textureAtlas);
    }

    protected abstract Stream<ResourceLocation> getResourcesToLoad();

    /**
     * Gets a sprite associated with the passed resource location.
     */
    protected TextureAtlasSprite getSprite(ResourceLocation location) {
        return this.textureAtlas.getSprite(this.resolveLocation(location));
    }

    private ResourceLocation resolveLocation(ResourceLocation location) {
        return new ResourceLocation(location.getNamespace(), this.prefix + "/" + location.getPath());
    }

    /**
     * Performs any reloading that can be done off-thread, such as file IO
     */
    protected TextureAtlas.Preparations prepare(ResourceManager resourceManager, ProfilerFiller profiler) {
        profiler.startTick();
        profiler.push("stitching");
        TextureAtlas.Preparations preparations = this.textureAtlas
            .prepareToStitch(resourceManager, this.getResourcesToLoad().map(this::resolveLocation), profiler, 0);
        profiler.pop();
        profiler.endTick();
        return preparations;
    }

    protected void apply(TextureAtlas.Preparations object, ResourceManager resourceManager, ProfilerFiller profiler) {
        profiler.startTick();
        profiler.push("upload");
        this.textureAtlas.reload(object);
        profiler.pop();
        profiler.endTick();
    }

    @Override
    public void close() {
        this.textureAtlas.clearTextureData();
    }
}

