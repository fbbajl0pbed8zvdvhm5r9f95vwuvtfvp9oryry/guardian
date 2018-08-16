package net.minecraft.unmapped;

import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockLightView;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.border.WorldBorder;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.dimension.Dimension;

@Environment(EnvType.CLIENT)
public class C_8446601 implements BlockLightView {
    protected final int f_7738038;
    protected final int f_7676090;
    protected final BlockPos f_2945300;
    protected final int f_9632401;
    protected final int f_3006941;
    protected final int f_2261756;
    protected final WorldChunk[][] f_6670347;
    protected final C_8446601.C_2535151[] f_9865229;
    protected final World f_6722196;

    @Nullable
    public static C_8446601 m_9999057(World world, BlockPos blockPos, BlockPos blockPos2, int i) {
        int j = blockPos.getX() - i >> 4;
        int k = blockPos.getZ() - i >> 4;
        int l = blockPos2.getX() + i >> 4;
        int m = blockPos2.getZ() + i >> 4;
        WorldChunk[][] worldChunks = new WorldChunk[l - j + 1][m - k + 1];

        for (int n = j; n <= l; n++) {
            for (int o = k; o <= m; o++) {
                worldChunks[n - j][o - k] = world.getChunkAt(n, o);
            }
        }

        boolean bl = true;

        for (int p = blockPos.getX() >> 4; p <= blockPos2.getX() >> 4; p++) {
            for (int q = blockPos.getZ() >> 4; q <= blockPos2.getZ() >> 4; q++) {
                WorldChunk worldChunk = worldChunks[p - j][q - k];
                if (!worldChunk.isEmpty(blockPos.getY(), blockPos2.getY())) {
                    bl = false;
                }
            }
        }

        if (bl) {
            return null;
        }

        int r = 1;
        BlockPos blockPos3 = blockPos.add(-1, -1, -1);
        BlockPos blockPos4 = blockPos2.add(1, 1, 1);
        return new C_8446601(world, j, k, worldChunks, blockPos3, blockPos4);
    }

    public C_8446601(World world, int i, int j, WorldChunk[][] worldChunks, BlockPos blockPos, BlockPos blockPos2) {
        this.f_6722196 = world;
        this.f_7738038 = i;
        this.f_7676090 = j;
        this.f_6670347 = worldChunks;
        this.f_2945300 = blockPos;
        this.f_9632401 = blockPos2.getX() - blockPos.getX() + 1;
        this.f_3006941 = blockPos2.getY() - blockPos.getY() + 1;
        this.f_2261756 = blockPos2.getZ() - blockPos.getZ() + 1;
        this.f_9865229 = new C_8446601.C_2535151[this.f_9632401 * this.f_3006941 * this.f_2261756];

        for (BlockPos.Mutable mutable : BlockPos.iterateRegionMutable(blockPos, blockPos2)) {
            this.f_9865229[this.m_5410991(mutable)] = new C_8446601.C_2535151(world, mutable);
        }
    }

    protected int m_5410991(BlockPos blockPos) {
        int i = blockPos.getX() - this.f_2945300.getX();
        int j = blockPos.getY() - this.f_2945300.getY();
        int k = blockPos.getZ() - this.f_2945300.getZ();
        return k * this.f_9632401 * this.f_3006941 + j * this.f_9632401 + i;
    }

    @Override
    public BlockState getBlockState(BlockPos blockPos) {
        return this.f_9865229[this.m_5410991(blockPos)].f_7740907;
    }

    @Override
    public FluidState getFluidState(BlockPos blockPos) {
        return this.f_9865229[this.m_5410991(blockPos)].f_3989645;
    }

    @Override
    public Biome getBiome(BlockPos blockPos) {
        int i = (blockPos.getX() >> 4) - this.f_7738038;
        int j = (blockPos.getZ() >> 4) - this.f_7676090;
        return this.f_6670347[i][j].getBiome(blockPos);
    }

    private int m_9148379(LightType lightType, BlockPos blockPos) {
        return this.f_9865229[this.m_5410991(blockPos)].m_6747994(lightType, blockPos);
    }

    @Override
    public int getLightColor(BlockPos blockPos, int i) {
        int j = this.m_9148379(LightType.SKY, blockPos);
        int k = this.m_9148379(LightType.BLOCK, blockPos);
        if (k < i) {
            k = i;
        }

        return j << 20 | k << 4;
    }

    @Nullable
    @Override
    public BlockEntity getBlockEntity(BlockPos blockPos) {
        return this.m_7565334(blockPos, WorldChunk.BlockEntityCreationType.IMMEDIATE);
    }

    @Nullable
    public BlockEntity m_7565334(BlockPos blockPos, WorldChunk.BlockEntityCreationType blockEntityCreationType) {
        int i = (blockPos.getX() >> 4) - this.f_7738038;
        int j = (blockPos.getZ() >> 4) - this.f_7676090;
        return this.f_6670347[i][j].getBlockEntity(blockPos, blockEntityCreationType);
    }

    @Override
    public float getBrightness(BlockPos blockPos) {
        return this.f_6722196.dimension.getBrightnessTable()[this.getRawBrightness(blockPos)];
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
        return this.f_6722196.getDimension();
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
            int k = (blockPos.getX() >> 4) - this.f_7738038;
            int l = (blockPos.getZ() >> 4) - this.f_7676090;
            return this.f_6670347[k][l].getLight(blockPos, i);
        }
    }

    @Override
    public boolean isChunkLoaded(int i, int j, boolean bl) {
        return this.m_3018043(i, j);
    }

    @Override
    public boolean hasSkyAccess(BlockPos blockPos) {
        return false;
    }

    public boolean m_3018043(int i, int j) {
        int k = i - this.f_7738038;
        int l = j - this.f_7676090;
        return k >= 0 && k < this.f_6670347.length && l >= 0 && l < this.f_6670347[k].length;
    }

    @Override
    public int getHeight(HeightMap.Type type, int i, int j) {
        throw new RuntimeException("NOT IMPLEMENTED!");
    }

    @Override
    public WorldBorder getWorldBorder() {
        return this.f_6722196.getWorldBorder();
    }

    @Override
    public boolean isUnobstructed(@Nullable Entity entity, VoxelShape voxelShape) {
        throw new RuntimeException("This method should never be called here. No entity logic inside Region");
    }

    @Nullable
    @Override
    public PlayerEntity getNearestPlayer(double d, double e, double f, double g, Predicate<Entity> predicate) {
        throw new RuntimeException("This method should never be called here. No entity logic inside Region");
    }

    @Override
    public int getAmbientDarkness() {
        return 0;
    }

    @Override
    public boolean isAir(BlockPos blockPos) {
        return this.getBlockState(blockPos).isAir();
    }

    @Override
    public int getLight(LightType lightType, BlockPos blockPos) {
        if (blockPos.getY() >= 0 && blockPos.getY() < 256) {
            int i = (blockPos.getX() >> 4) - this.f_7738038;
            int j = (blockPos.getZ() >> 4) - this.f_7676090;
            return this.f_6670347[i][j].getLight(lightType, blockPos);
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

    @Environment(EnvType.CLIENT)
    public class C_2535151 {
        protected final BlockState f_7740907;
        protected final FluidState f_3989645;
        private int[] f_6172111;

        protected C_2535151(World world, BlockPos blockPos) {
            this.f_7740907 = world.getBlockState(blockPos);
            this.f_3989645 = world.getFluidState(blockPos);
        }

        protected int m_6747994(LightType lightType, BlockPos blockPos) {
            if (this.f_6172111 == null) {
                this.m_2657366(blockPos);
            }

            return this.f_6172111[lightType.ordinal()];
        }

        private void m_2657366(BlockPos blockPos) {
            this.f_6172111 = new int[LightType.values().length];

            for (LightType lightType : LightType.values()) {
                this.f_6172111[lightType.ordinal()] = this.m_8711910(lightType, blockPos);
            }
        }

        private int m_8711910(LightType lightType, BlockPos blockPos) {
            if (lightType == LightType.SKY && !C_8446601.this.f_6722196.getDimension().hasSkyLight()) {
                return 0;
            }

            if (blockPos.getY() >= 0 && blockPos.getY() < 256) {
                if (this.f_7740907.usesNeighborLight(C_8446601.this, blockPos)) {
                    int i = 0;

                    for (Direction direction : Direction.values()) {
                        int j = C_8446601.this.getLight(lightType, blockPos.offset(direction));
                        if (j > i) {
                            i = j;
                        }

                        if (i >= 15) {
                            return i;
                        }
                    }

                    return i;
                } else {
                    int k = (blockPos.getX() >> 4) - C_8446601.this.f_7738038;
                    int l = (blockPos.getZ() >> 4) - C_8446601.this.f_7676090;
                    return C_8446601.this.f_6670347[k][l].getLight(lightType, blockPos);
                }
            } else {
                return lightType.defaultValue;
            }
        }
    }
}

