package net.minecraft.client.renderer;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexConsumer;
import it.unimi.dsi.fastutil.objects.Reference2IntMap;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.SequencedSet;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;

@Environment(EnvType.CLIENT)
public interface MultiBufferSource {
    static MultiBufferSource.BufferSource create(final int initialBufferSize, final SequencedSet<RenderType> fixedTypes) {
        return new MultiBufferSource.BufferSource(initialBufferSize, fixedTypes);
    }

    VertexConsumer getBuffer(final RenderType renderType);

    @Environment(EnvType.CLIENT)
    class BufferSource implements MultiBufferSource, AutoCloseable {
        private static final int NO_FIXED_DRAW = -1;
        private final StagedVertexBuffer stagedBuffer;
        private final SequencedSet<RenderType> fixedTypes;
        private final List<StagedVertexBuffer.Draw> draws = new ArrayList<>();
        private final List<RenderType> drawTypes = new ArrayList<>();
        private final Reference2IntMap<RenderType> fixedDraws = new Reference2IntOpenHashMap<>();

        protected BufferSource(final int initialBufferSize, final SequencedSet<RenderType> fixedTypes) {
            this.stagedBuffer = new StagedVertexBuffer(() -> "MultiBufferSource", initialBufferSize);
            this.fixedTypes = fixedTypes;
        }

        @Override
        public VertexConsumer getBuffer(final RenderType renderType) {
            if (!this.drawTypes.isEmpty() && this.drawTypes.getLast() == renderType && renderType.canConsolidateConsecutiveGeometry()) {
                return this.stagedBuffer.getVertexBuilder(this.draws.getLast());
            }

            int fixedDrawIndex = this.fixedDraws.getOrDefault(renderType, -1);
            StagedVertexBuffer.Draw draw;
            if (fixedDrawIndex != -1) {
                draw = this.draws.get(fixedDrawIndex);
            } else {
                draw = this.appendDraw(renderType);
            }

            return this.stagedBuffer.getVertexBuilder(draw);
        }

        private StagedVertexBuffer.Draw appendDraw(final RenderType renderType) {
            StagedVertexBuffer.Draw draw = this.stagedBuffer
                .appendDraw(renderType.format(), renderType.mode(), renderType.sortOnUpload() ? RenderSystem.getProjectionType().vertexSorting() : null);
            this.draws.add(draw);
            this.drawTypes.add(renderType);
            if (this.fixedTypes.contains(renderType)) {
                this.fixedDraws.put(renderType, this.draws.size() - 1);
            }

            return draw;
        }

        public void uploadAndDraw() {
            if (!this.draws.isEmpty()) {
                ProfilerFiller profiler = Profiler.get();
                profiler.push("uploadMultiBufferSource");
                this.stagedBuffer.upload();
                profiler.popPush("drawMultiBufferSource");

                for (int i = 0; i < this.draws.size(); i++) {
                    StagedVertexBuffer.Draw draw = this.draws.get(i);
                    RenderType type = this.drawTypes.get(i);
                    if (!this.fixedDraws.containsKey(type)) {
                        StagedVertexBuffer.ExecuteInfo info = this.stagedBuffer.getExecuteInfo(draw);
                        if (info != null) {
                            type.drawFromBuffer(info);
                        }
                    }
                }

                for (RenderType fixedType : this.fixedTypes) {
                    int index = this.fixedDraws.getOrDefault(fixedType, -1);
                    if (index != -1) {
                        StagedVertexBuffer.Draw draw = this.draws.get(index);
                        StagedVertexBuffer.ExecuteInfo info = this.stagedBuffer.getExecuteInfo(draw);
                        if (info != null) {
                            fixedType.drawFromBuffer(info);
                        }
                    }
                }

                this.stagedBuffer.endDraw();
                profiler.pop();
                this.draws.clear();
                this.drawTypes.clear();
                this.fixedDraws.clear();
            }
        }

        public void endFrame() {
            this.stagedBuffer.endFrame();
        }

        @Override
        public void close() {
            this.stagedBuffer.close();
        }
    }
}

