package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.block.Blocks;
import net.minecraft.block.IronBarsBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.EnderCrystalEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;

public class EndPillarFeature extends Feature<FlowerConfiguration> {
    private boolean crystalInvulnerable;
    private EndPillarFeature.Instance instance;
    private BlockPos crystalBeamTarget;

    public EndPillarFeature(Function<Dynamic<?>, ? extends FlowerConfiguration> function) {
        super(function);
    }

    public void prime(EndPillarFeature.Instance instance) {
        this.instance = instance;
    }

    public void setCrystalInvulnerable(boolean bl) {
        this.crystalInvulnerable = bl;
    }

    public boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        FlowerConfiguration flowerConfiguration
    ) {
        if (this.instance == null) {
            throw new IllegalStateException("Decoration requires priming with a spike");
        }

        int i = this.instance.getRadius();

        for (BlockPos.Mutable mutable : BlockPos.iterateRegionMutable(
            new BlockPos(blockPos.getX() - i, 0, blockPos.getZ() - i), new BlockPos(blockPos.getX() + i, this.instance.getHeight() + 10, blockPos.getZ() + i)
        )) {
            if (mutable.squaredDistanceTo(blockPos.getX(), mutable.getY(), blockPos.getZ()) <= i * i + 1 && mutable.getY() < this.instance.getHeight()) {
                this.setBlockState(worldAccess, mutable, Blocks.OBSIDIAN.defaultState());
            } else if (mutable.getY() > 65) {
                this.setBlockState(worldAccess, mutable, Blocks.AIR.defaultState());
            }
        }

        if (this.instance.isCrystalEncased()) {
            int j = -2;
            int k = 2;
            int l = 3;
            BlockPos.Mutable mutable2 = new BlockPos.Mutable();

            for (int m = -2; m <= 2; m++) {
                for (int n = -2; n <= 2; n++) {
                    for (int o = 0; o <= 3; o++) {
                        boolean bl = MathHelper.abs(m) == 2;
                        boolean bl2 = MathHelper.abs(n) == 2;
                        boolean bl3 = o == 3;
                        if (bl || bl2 || bl3) {
                            boolean bl4 = m == -2 || m == 2 || bl3;
                            boolean bl5 = n == -2 || n == 2 || bl3;
                            BlockState blockState = Blocks.IRON_BARS
                                .defaultState()
                                .set(IronBarsBlock.NORTH, bl4 && n != -2)
                                .set(IronBarsBlock.SOUTH, bl4 && n != 2)
                                .set(IronBarsBlock.WEST, bl5 && m != -2)
                                .set(IronBarsBlock.EAST, bl5 && m != 2);
                            this.setBlockState(worldAccess, mutable2.set(blockPos.getX() + m, this.instance.getHeight() + o, blockPos.getZ() + n), blockState);
                        }
                    }
                }
            }
        }

        EnderCrystalEntity enderCrystalEntity = new EnderCrystalEntity(worldAccess.getWorld());
        enderCrystalEntity.setBeamTarget(this.crystalBeamTarget);
        enderCrystalEntity.setInvulnerable(this.crystalInvulnerable);
        enderCrystalEntity.setPositionAndAngles(
            blockPos.getX() + 0.5F, this.instance.getHeight() + 1, blockPos.getZ() + 0.5F, random.nextFloat() * 360.0F, 0.0F
        );
        worldAccess.addEntity(enderCrystalEntity);
        this.setBlockState(worldAccess, new BlockPos(blockPos.getX(), this.instance.getHeight(), blockPos.getZ()), Blocks.BEDROCK.defaultState());
        return true;
    }

    public void setCrystalBeamTarget(@Nullable BlockPos blockPos) {
        this.crystalBeamTarget = blockPos;
    }

    public static class Instance {
        private final int centerX;
        private final int centerZ;
        private final int radius;
        private final int height;
        private final boolean encasedCrystal;
        private final Box crystalBox;

        public Instance(int i, int j, int k, int l, boolean bl) {
            this.centerX = i;
            this.centerZ = j;
            this.radius = k;
            this.height = l;
            this.encasedCrystal = bl;
            this.crystalBox = new Box(i - k, 0.0, j - k, i + k, 256.0, j + k);
        }

        public boolean isCenterInsideChunk(BlockPos blockPos) {
            int i = this.centerX - this.radius;
            int j = this.centerZ - this.radius;
            return blockPos.getX() == (i & -16) && blockPos.getZ() == (j & -16);
        }

        public int getCenterX() {
            return this.centerX;
        }

        public int getCenterZ() {
            return this.centerZ;
        }

        public int getRadius() {
            return this.radius;
        }

        public int getHeight() {
            return this.height;
        }

        public boolean isCrystalEncased() {
            return this.encasedCrystal;
        }

        public Box getCrystalBox() {
            return this.crystalBox;
        }
    }
}

