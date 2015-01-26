package net.minecraft.client.render.world;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class CompiledChunk {
    public static final CompiledChunk UNCOMPILED = new CompiledChunk() {
        @Override
        protected void setBlock(BlockLayer blockLayer) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void setLayer(BlockLayer blockLayer) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean isVisible(Direction direction, Direction direction2) {
            return false;
        }
    };
    private final boolean[] blocks = new boolean[BlockLayer.values().length];
    private final boolean[] layers = new boolean[BlockLayer.values().length];
    private boolean empty = true;
    private final List<BlockEntity> renderableBlockEntities = Lists.newArrayList();
    private OcclusionData occlusion = new OcclusionData();
    private BufferBuilder.State transparencyState;

    public boolean isEmpty() {
        return this.empty;
    }

    protected void setBlock(BlockLayer blockLayer) {
        this.empty = false;
        this.blocks[blockLayer.ordinal()] = true;
    }

    public boolean hasBlock(BlockLayer blockLayer) {
        return !this.blocks[blockLayer.ordinal()];
    }

    public void setLayer(BlockLayer blockLayer) {
        this.layers[blockLayer.ordinal()] = true;
    }

    public boolean hasLayer(BlockLayer blockLayer) {
        return this.layers[blockLayer.ordinal()];
    }

    public List<BlockEntity> getRenderableBlockEntities() {
        return this.renderableBlockEntities;
    }

    public void addRenderableBlockEntity(BlockEntity blockEntity) {
        this.renderableBlockEntities.add(blockEntity);
    }

    public boolean isVisible(Direction direction, Direction direction2) {
        return this.occlusion.isVisible(direction, direction2);
    }

    public void setOcclusionData(OcclusionData occlusionData) {
        this.occlusion = occlusionData;
    }

    public BufferBuilder.State getTransparencyState() {
        return this.transparencyState;
    }

    public void setTransparencyState(BufferBuilder.State state) {
        this.transparencyState = state;
    }
}

