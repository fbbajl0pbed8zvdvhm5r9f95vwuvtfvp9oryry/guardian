package net.minecraft.client.renderer.chunk;

import com.mojang.blaze3d.IndexType;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTextureView;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.EnumMap;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.oit.OitRenderPassProvider;
import net.minecraft.client.renderer.oit.OitStage;
import org.jspecify.annotations.Nullable;

@Environment(EnvType.CLIENT)
public record ChunkSectionsToRender(
    GpuTextureView textureView,
    EnumMap<ChunkSectionLayer, Int2ObjectOpenHashMap<List<RenderPass.Draw<GpuBufferSlice[]>>>> drawGroupsPerLayer,
    int maxIndicesRequired,
    GpuBufferSlice[] chunkSectionInfos
) {
    public void renderGroup(final ChunkSectionLayerGroup group, final RenderPass renderPass, final GpuSampler sampler, final boolean renderWireframeTerrain) {
        GameRenderer gameRenderer = Minecraft.getInstance().gameRenderer;
        GpuTextureView lightmap = gameRenderer.lightmap();
        this.renderLayers(group.layers(), sampler, renderPass, lightmap, renderWireframeTerrain ? RenderPipelines.WIREFRAME : null, true);
    }

    public void renderOit(final GpuSampler sampler, final OitStage stage, final OitRenderPassProvider.Parameters params, final GpuTextureView lightmap) {
        try (RenderPass renderPass = OitRenderPassProvider.createRenderPass(stage, () -> "Terrain", params)) {
            this.renderLayers(ChunkSectionLayerGroup.TRANSLUCENT.layers(), sampler, renderPass, lightmap, RenderPipelines.OIT_TERRAIN.getPipeline(stage), false);
        }
    }

    private void renderLayers(
        final ChunkSectionLayer[] layers,
        final GpuSampler sampler,
        final RenderPass renderPass,
        final GpuTextureView lightmap,
        final @Nullable RenderPipeline renderPipelineOverride,
        final boolean shouldReverseTranslucent
    ) {
        RenderSystem.AutoStorageIndexBuffer autoIndices = RenderSystem.getSequentialBuffer(PrimitiveTopology.QUADS);
        GpuBuffer defaultIndexBuffer = this.maxIndicesRequired == 0 ? null : autoIndices.getBuffer();
        IndexType defaultIndexType = this.maxIndicesRequired == 0 ? null : autoIndices.type();
        renderPass.bindTexture("Sampler0", this.textureView, sampler);
        renderPass.bindTexture("Sampler2", lightmap, RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR));

        for (ChunkSectionLayer layer : layers) {
            renderPass.pushDebugGroup(() -> "Terrain layer: " + layer.label());
            renderPass.setPipeline(RenderSystem.getCompiledPipeline(renderPipelineOverride != null ? renderPipelineOverride : layer.pipeline()));
            Int2ObjectOpenHashMap<List<RenderPass.Draw<GpuBufferSlice[]>>> drawGroup = this.drawGroupsPerLayer.get(layer);

            for (List<RenderPass.Draw<GpuBufferSlice[]>> draws : drawGroup.values()) {
                if (!draws.isEmpty()) {
                    if (shouldReverseTranslucent && layer == ChunkSectionLayer.TRANSLUCENT) {
                        draws = draws.reversed();
                    }

                    renderPass.drawMultipleIndexed(draws, defaultIndexBuffer, defaultIndexType, List.of("ChunkSection"), this.chunkSectionInfos);
                }
            }

            renderPass.popDebugGroup();
        }
    }
}

