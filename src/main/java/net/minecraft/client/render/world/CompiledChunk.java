package net.minecraft.client.render.world;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.vertex.BufferBuilder__State;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class CompiledChunk {
    public static final CompiledChunk UNCOMPILED = new CompiledChunk__50094484();
    private final boolean[] blocks = new boolean[BlockLayer.values().length];
    private final boolean[] layers = new boolean[BlockLayer.values().length];
    private boolean empty = true;
    private final List renderableBlockEntities = Lists.newArrayList();
    private OcclusionData occlusion = new OcclusionData();
    private BufferBuilder__State transparencyState;

    public boolean isEmpty() {
        return this.empty;
    }

    protected void setBlock(BlockLayer var1) {
        this.empty = false;
        this.blocks[var1.ordinal()] = true;
    }

    public boolean hasBlock(BlockLayer var1) {
        return !this.blocks[var1.ordinal()];
    }

    public void setLayer(BlockLayer var1) {
        this.layers[var1.ordinal()] = true;
    }

    public boolean hasLayer(BlockLayer var1) {
        return this.layers[var1.ordinal()];
    }

    public List getRenderableBlockEntities() {
        return this.renderableBlockEntities;
    }

    public void addRenderableBlockEntity(BlockEntity var1) {
        this.renderableBlockEntities.add(var1);
    }

    public boolean isVisible(Direction var1, Direction var2) {
        return this.occlusion.isVisible(var1, var2);
    }

    public void setOcclusionData(OcclusionData var1) {
        this.occlusion = var1;
    }

    public BufferBuilder__State getTransparencyState() {
        return this.transparencyState;
    }

    public void setTransparencyState(BufferBuilder__State var1) {
        this.transparencyState = var1;
    }
}

