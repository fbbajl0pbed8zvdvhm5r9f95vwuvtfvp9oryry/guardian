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
public class C_07934004 implements BlockLightView {
    protected final int f_30738319;
    protected final int f_08240408;
    protected final BlockPos f_14078573;
    protected final int f_10114529;
    protected final int f_25272328;
    protected final int f_98645542;
    protected final WorldChunk[][] f_79466250;
    protected final C_07934004.C_73407539[] f_07590295;
    protected final World f_08134756;

    @Nullable
    public static C_07934004 m_51598896(World world, BlockPos blockPos, BlockPos blockPos2, int i) {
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
        return new C_07934004(world, j, k, worldChunks, blockPos3, blockPos4);
    }

    public C_07934004(World world, int i, int j, WorldChunk[][] worldChunks, BlockPos blockPos, BlockPos blockPos2) {
        this.f_08134756 = world;
        this.f_30738319 = i;
        this.f_08240408 = j;
        this.f_79466250 = worldChunks;
        this.f_14078573 = blockPos;
        this.f_10114529 = blockPos2.getX() - blockPos.getX() + 1;
        this.f_25272328 = blockPos2.getY() - blockPos.getY() + 1;
        this.f_98645542 = blockPos2.getZ() - blockPos.getZ() + 1;
        this.f_07590295 = new C_07934004.C_73407539[this.f_10114529 * this.f_25272328 * this.f_98645542];

        for (BlockPos.Mutable mutable : BlockPos.iterateRegionMutable(blockPos, blockPos2)) {
            this.f_07590295[this.m_30976625(mutable)] = new C_07934004.C_73407539(world, mutable);
        }
    }

    protected int m_30976625(BlockPos blockPos) {
        int i = blockPos.getX() - this.f_14078573.getX();
        int j = blockPos.getY() - this.f_14078573.getY();
        int k = blockPos.getZ() - this.f_14078573.getZ();
        return k * this.f_10114529 * this.f_25272328 + j * this.f_10114529 + i;
    }

    @Override
    public BlockState getBlockState(BlockPos blockPos) {
        return this.f_07590295[this.m_30976625(blockPos)].f_68260336;
    }

    @Override
    public FluidState getFluidState(BlockPos blockPos) {
        return this.f_07590295[this.m_30976625(blockPos)].f_31510318;
    }

    @Override
    public Biome getBiome(BlockPos blockPos) {
        int i = (blockPos.getX() >> 4) - this.f_30738319;
        int j = (blockPos.getZ() >> 4) - this.f_08240408;
        return this.f_79466250[i][j].getBiome(blockPos);
    }

    private int m_24690163(LightType lightType, BlockPos blockPos) {
        return this.f_07590295[this.m_30976625(blockPos)].m_06434487(lightType, blockPos);
    }

    @Override
    public int getLightColor(BlockPos blockPos, int i) {
        int j = this.m_24690163(LightType.SKY, blockPos);
        int k = this.m_24690163(LightType.BLOCK, blockPos);
        if (k < i) {
            k = i;
        }

        return j << 20 | k << 4;
    }

    @Nullable
    @Override
    public BlockEntity getBlockEntity(BlockPos blockPos) {
        return this.m_02624372(blockPos, WorldChunk.BlockEntityCreationType.IMMEDIATE);
    }

    @Nullable
    public BlockEntity m_02624372(BlockPos blockPos, WorldChunk.BlockEntityCreationType blockEntityCreationType) {
        int i = (blockPos.getX() >> 4) - this.f_30738319;
        int j = (blockPos.getZ() >> 4) - this.f_08240408;
        return this.f_79466250[i][j].getBlockEntity(blockPos, blockEntityCreationType);
    }

    @Override
    public float getBrightness(BlockPos blockPos) {
        return this.f_08134756.dimension.getBrightnessTable()[this.getRawBrightness(blockPos)];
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
        return this.f_08134756.getDimension();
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
            int k = (blockPos.getX() >> 4) - this.f_30738319;
            int l = (blockPos.getZ() >> 4) - this.f_08240408;
            return this.f_79466250[k][l].getLight(blockPos, i);
        }
    }

    @Override
    public boolean isChunkLoaded(int i, int j, boolean bl) {
        return this.m_53081322(i, j);
    }

    @Override
    public boolean hasSkyAccess(BlockPos blockPos) {
        return false;
    }

    public boolean m_53081322(int i, int j) {
        int k = i - this.f_30738319;
        int l = j - this.f_08240408;
        return k >= 0 && k < this.f_79466250.length && l >= 0 && l < this.f_79466250[k].length;
    }

    @Override
    public int getHeight(HeightMap.Type type, int i, int j) {
        throw new RuntimeException("NOT IMPLEMENTED!");
    }

    @Override
    public WorldBorder getWorldBorder() {
        return this.f_08134756.getWorldBorder();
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
            int i = (blockPos.getX() >> 4) - this.f_30738319;
            int j = (blockPos.getZ() >> 4) - this.f_08240408;
            return this.f_79466250[i][j].getLight(lightType, blockPos);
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
    public class C_73407539 {
        protected final BlockState f_68260336;
        protected final FluidState f_31510318;
        private int[] f_16674589;

        protected C_73407539(World world, BlockPos blockPos) {
            this.f_68260336 = world.getBlockState(blockPos);
            this.f_31510318 = world.getFluidState(blockPos);
        }

        protected int m_06434487(LightType lightType, BlockPos blockPos) {
            if (this.f_16674589 == null) {
                this.m_54100622(blockPos);
            }

            return this.f_16674589[lightType.ordinal()];
        }

        private void m_54100622(BlockPos blockPos) {
            this.f_16674589 = new int[LightType.values().length];

            for (LightType lightType : LightType.values()) {
                this.f_16674589[lightType.ordinal()] = this.m_86166765(lightType, blockPos);
            }
        }

        private int m_86166765(LightType lightType, BlockPos blockPos) {
            if (lightType == LightType.SKY && !C_07934004.this.f_08134756.getDimension().hasSkyLight()) {
                return 0;
            }

            if (blockPos.getY() >= 0 && blockPos.getY() < 256) {
                if (this.f_68260336.usesNeighborLight(C_07934004.this, blockPos)) {
                    int i = 0;

                    for (Direction direction : Direction.values()) {
                        int j = C_07934004.this.getLight(lightType, blockPos.offset(direction));
                        if (j > i) {
                            i = j;
                        }

                        if (i >= 15) {
                            return i;
                        }
                    }

                    return i;
                } else {
                    int k = (blockPos.getX() >> 4) - C_07934004.this.f_30738319;
                    int l = (blockPos.getZ() >> 4) - C_07934004.this.f_08240408;
                    return C_07934004.this.f_79466250[k][l].getLight(lightType, blockPos);
                }
            } else {
                return lightType.defaultValue;
            }
        }
    }
}

