package net.minecraft.client.render.chunk;

import java.util.Map;
import java.util.stream.Collectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.RenderLayer;

@Environment(EnvType.CLIENT)
public class BlockBufferBuilderStorage implements AutoCloseable {
    public static final int EXPECTED_TOTAL_SIZE = RenderLayer.getBlockLayers().stream().mapToInt(RenderLayer::getExpectedBufferSize).sum();
    private final Map<RenderLayer, BufferBuilder> builders = RenderLayer.getBlockLayers()
        .stream()
        .collect(Collectors.toMap(renderLayer -> (RenderLayer)renderLayer, renderLayer -> new BufferBuilder(renderLayer.getExpectedBufferSize())));

    public BufferBuilder get(RenderLayer layer) {
        return this.builders.get(layer);
    }

    public void clear() {
        this.builders.values().forEach(BufferBuilder::clear);
    }

    public void reset() {
        this.builders.values().forEach(BufferBuilder::reset);
    }

    @Override
    public void close() {
        this.builders.values().forEach(BufferBuilder::close);
    }
}

