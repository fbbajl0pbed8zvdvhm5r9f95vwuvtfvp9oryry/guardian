package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldView;

@Environment(EnvType.CLIENT)
public abstract class BlockRenderer {
    public WorldView world;
    public boolean colored = true;
    protected double[] faceShape = new double[Direction.values().length * 2];
    protected double minX;
    protected double maxX;
    protected double minY;
    protected double maxY;
    protected double minZ;
    protected double maxZ;
    protected boolean maxAmbientOcclusion;
    protected final Minecraft minecraft = Minecraft.getInstance();
    protected boolean ambientOcclusion;

    public void setWorld(WorldView var1) {
        this.world = var1;
    }

    public void prepare(Block var1) {
        this.faceShape[Direction.WEST.getId()] = var1.getMinX();
        this.faceShape[Direction.EAST.getId()] = var1.getMaxX();
        this.faceShape[Direction.DOWN.getId()] = var1.getMinY();
        this.faceShape[Direction.UP.getId()] = var1.getMaxY();
        this.faceShape[Direction.NORTH.getId()] = var1.getMinZ();
        this.faceShape[Direction.SOUTH.getId()] = var1.getMaxZ();
        this.faceShape[Direction.values().length + Direction.WEST.getId()] = 1.0 - var1.getMinX();
        this.faceShape[Direction.values().length + Direction.EAST.getId()] = 1.0 - var1.getMaxX();
        this.faceShape[Direction.values().length + Direction.DOWN.getId()] = 1.0 - var1.getMinY();
        this.faceShape[Direction.values().length + Direction.UP.getId()] = 1.0 - var1.getMaxY();
        this.faceShape[Direction.values().length + Direction.NORTH.getId()] = 1.0 - var1.getMinZ();
        this.faceShape[Direction.values().length + Direction.SOUTH.getId()] = 1.0 - var1.getMaxZ();
        this.minX = var1.getMinX();
        this.maxX = var1.getMaxX();
        this.minY = var1.getMinY();
        this.maxY = var1.getMaxY();
        this.minZ = var1.getMinZ();
        this.maxZ = var1.getMaxZ();
        this.maxAmbientOcclusion = this.minecraft.options.ambientOcclusion >= 2
            && (this.minX > 0.0 || this.maxX < 1.0 || this.minY > 0.0 || this.maxY < 1.0 || this.minZ > 0.0 || this.maxZ < 1.0);
    }

    public boolean tesselateInWorld(BlockState var1, BlockPos var2, BufferBuilder var3) {
        return false;
    }

    public boolean tesselateBlock(BlockState var1, BlockPos var2, BufferBuilder var3) {
        return false;
    }

    public abstract void tesselateAsItem(Block block, int i, float f);
}

