package net.minecraft.world;

import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.border.WorldBorder;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.dimension.Dimension;

public class WorldRegion implements BlockLightView {
    protected int chunkX;
    protected int chunkZ;
    protected WorldChunk[][] chunks;
    protected boolean empty;
    protected World world;

    public WorldRegion(World world, BlockPos blockPos, BlockPos blockPos2, int i) {
        this.world = world;
        this.chunkX = blockPos.getX() - i >> 4;
        this.chunkZ = blockPos.getZ() - i >> 4;
        int j = blockPos2.getX() + i >> 4;
        int k = blockPos2.getZ() + i >> 4;
        this.chunks = new WorldChunk[j - this.chunkX + 1][k - this.chunkZ + 1];
        this.empty = true;

        for (int l = this.chunkX; l <= j; l++) {
            for (int m = this.chunkZ; m <= k; m++) {
                this.chunks[l - this.chunkX][m - this.chunkZ] = world.getChunkAt(l, m);
            }
        }

        for (int n = blockPos.getX() >> 4; n <= blockPos2.getX() >> 4; n++) {
            for (int o = blockPos.getZ() >> 4; o <= blockPos2.getZ() >> 4; o++) {
                WorldChunk worldChunk = this.chunks[n - this.chunkX][o - this.chunkZ];
                if (worldChunk != null && !worldChunk.isEmpty(blockPos.getY(), blockPos2.getY())) {
                    this.empty = false;
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public boolean isEmpty() {
        return this.empty;
    }

    @Nullable
    @Override
    public BlockEntity getBlockEntity(BlockPos blockPos) {
        return this.getBlockEntity(blockPos, WorldChunk.BlockEntityCreationType.IMMEDIATE);
    }

    @Nullable
    public BlockEntity getBlockEntity(BlockPos blockPos, WorldChunk.BlockEntityCreationType blockEntityCreationType) {
        int i = (blockPos.getX() >> 4) - this.chunkX;
        int j = (blockPos.getZ() >> 4) - this.chunkZ;
        return this.chunks[i][j].getBlockEntity(blockPos, blockEntityCreationType);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLightColor(BlockPos blockPos, int i) {
        int j = this.getBrightness(LightType.SKY, blockPos);
        int k = this.getBrightness(LightType.BLOCK, blockPos);
        if (k < i) {
            k = i;
        }

        return j << 20 | k << 4;
    }

    @Override
    public float getBrightness(BlockPos blockPos) {
        return this.world.dimension.getBrightnessTable()[this.getRawBrightness(blockPos)];
    }

    @Override
    public int getBrightness(BlockPos blockPos, int i) {
        if (this.getBlockState(blockPos).usesNeighborLight(this, blockPos)) {
            int j = 0;

            for (Direction direction : Direction.values()) {
                int k = this.getLight(blockPos.offset(direction), i);
                if (k > j) {
                    j = k;
                }

                if (j >= 15) {
                    return j;
                }
            }

            return j;
        } else {
            return this.getLight(blockPos, i);
        }
    }

    @Override
    public Dimension getDimension() {
        return this.world.getDimension();
    }

    @Override
    public int getLight(BlockPos blockPos, int i) {
        if (blockPos.getX() < -30000000 || blockPos.getZ() < -30000000 || blockPos.getX() >= 30000000 || blockPos.getZ() > 30000000) {
            return 15;
        }

        if (blockPos.getY() < 0) {
            return 0;
        }

        if (blockPos.getY() >= 256) {
            int j = 15 - i;
            if (j < 0) {
                j = 0;
            }

            return j;
        } else {
            int k = (blockPos.getX() >> 4) - this.chunkX;
            int l = (blockPos.getZ() >> 4) - this.chunkZ;
            return this.chunks[k][l].getLight(blockPos, i);
        }
    }

    @Override
    public boolean isChunkLoaded(int i, int j, boolean bl) {
        return this.contains(i, j);
    }

    @Override
    public boolean hasSkyAccess(BlockPos blockPos) {
        return false;
    }

    public boolean contains(int i, int j) {
        int k = i - this.chunkX;
        int l = j - this.chunkZ;
        return k >= 0 && k < this.chunks.length && l >= 0 && l < this.chunks[k].length;
    }

    @Override
    public int getHeight(HeightMap.Type type, int i, int j) {
        throw new RuntimeException("NOT IMPLEMENTED!");
    }

    @Override
    public BlockPos getHeight(HeightMap.Type type, BlockPos blockPos) {
        throw new RuntimeException("NOT IMPLEMENTED!");
    }

    @Override
    public WorldBorder getWorldBorder() {
        return this.world.getWorldBorder();
    }

    @Override
    public boolean isUnobstructed(@Nullable Entity entity, VoxelShape voxelShape) {
        throw new RuntimeException("This method should never be called here. No entity logic inside Region");
    }

    @Override
    public List<Entity> getEntities(@Nullable Entity entity, Box box) {
        throw new RuntimeException("This method should never be called here. No entity logic inside Region");
    }

    @Nullable
    @Override
    public PlayerEntity getNearestPlayer(double d, double e, double f, double g, java.util.function.Predicate<Entity> predicate) {
        throw new RuntimeException("This method should never be called here. No entity logic inside Region");
    }

    @Override
    public BlockState getBlockState(BlockPos blockPos) {
        if (blockPos.getY() >= 0 && blockPos.getY() < 256) {
            int i = (blockPos.getX() >> 4) - this.chunkX;
            int j = (blockPos.getZ() >> 4) - this.chunkZ;
            if (i >= 0 && i < this.chunks.length && j >= 0 && j < this.chunks[i].length) {
                WorldChunk worldChunk = this.chunks[i][j];
                if (worldChunk != null) {
                    return worldChunk.getBlockState(blockPos);
                }
            }
        }

        return Blocks.AIR.defaultState();
    }

    @Override
    public FluidState getFluidState(BlockPos blockPos) {
        if (blockPos.getY() >= 0 && blockPos.getY() < 256) {
            int i = (blockPos.getX() >> 4) - this.chunkX;
            int j = (blockPos.getZ() >> 4) - this.chunkZ;
            if (i >= 0 && i < this.chunks.length && j >= 0 && j < this.chunks[i].length) {
                WorldChunk worldChunk = this.chunks[i][j];
                if (worldChunk != null) {
                    return worldChunk.getFluidState(blockPos);
                }
            }
        }

        return Fluids.EMPTY.defaultState();
    }

    @Override
    public int getAmbientDarkness() {
        return 0;
    }

    @Override
    public Biome getBiome(BlockPos blockPos) {
        int i = (blockPos.getX() >> 4) - this.chunkX;
        int j = (blockPos.getZ() >> 4) - this.chunkZ;
        return this.chunks[i][j].getBiome(blockPos);
    }

    @Override
    public boolean isAir(BlockPos blockPos) {
        return this.getBlockState(blockPos).isAir();
    }

    @Environment(EnvType.CLIENT)
    private int getBrightness(LightType lightType, BlockPos blockPos) {
        if (lightType == LightType.SKY && !this.world.getDimension().hasSkyLight()) {
            return 0;
        }

        if (blockPos.getY() >= 0 && blockPos.getY() < 256) {
            if (this.getBlockState(blockPos).usesNeighborLight(this, blockPos)) {
                int i = 0;

                for (Direction direction : Direction.values()) {
                    int j = this.getLight(lightType, blockPos.offset(direction));
                    if (j > i) {
                        i = j;
                    }

                    if (i >= 15) {
                        return i;
                    }
                }

                return i;
            } else {
                int k = (blockPos.getX() >> 4) - this.chunkX;
                int l = (blockPos.getZ() >> 4) - this.chunkZ;
                return this.chunks[k][l].getLight(lightType, blockPos);
            }
        } else {
            return lightType.defaultValue;
        }
    }

    @Override
    public int getLight(LightType lightType, BlockPos blockPos) {
        if (blockPos.getY() >= 0 && blockPos.getY() < 256) {
            int i = (blockPos.getX() >> 4) - this.chunkX;
            int j = (blockPos.getZ() >> 4) - this.chunkZ;
            return this.chunks[i][j].getLight(lightType, blockPos);
        } else {
            return lightType.defaultValue;
        }
    }

    @Override
    public int getDirectSignal(BlockPos blockPos, Direction direction) {
        return this.getBlockState(blockPos).getDirectSignal(this, blockPos, direction);
    }

    @Override
    public boolean isClient() {
        throw new RuntimeException("Not yet implemented");
    }

    @Override
    public int getSeaLevel() {
        throw new RuntimeException("Not yet implemented");
    }
}

