package net.minecraft.entity.ai.goal;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.entity.particle.ItemParticleOptions;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.chunk.ChunkStatus;

public class StepAndDestroyBlockGoal extends GoToBlockGoal {
    private final Block f_29631119;
    private final MobEntity f_14720197;
    private int f_47044819;

    public StepAndDestroyBlockGoal(Block block, PathFinderMobEntity pathFinderMobEntity, double d, int i) {
        super(pathFinderMobEntity, d, 24, i);
        this.f_29631119 = block;
        this.f_14720197 = pathFinderMobEntity;
    }

    @Override
    public boolean canStart() {
        if (!this.f_14720197.world.getGameRules().getBoolean(GameRules.MOB_GRIEFING)) {
            return false;
        } else if (this.cooldown > 0) {
            this.cooldown--;
            return false;
        } else if (this.m_07639882()) {
            this.cooldown = 20;
            return true;
        } else {
            this.cooldown = this.m_60719607(this.entity);
            return false;
        }
    }

    private boolean m_07639882() {
        return this.target != null && this.isValidTarget(this.entity.world, this.target) ? true : this.findNearestBlock();
    }

    @Override
    public void stop() {
        super.stop();
        this.f_14720197.fallDistance = 1.0F;
    }

    @Override
    public void start() {
        super.start();
        this.f_47044819 = 0;
    }

    public void tickStepping(WorldAccess worldAccess, BlockPos blockPos) {
    }

    public void onDestroyBlock(World world, BlockPos blockPos) {
    }

    @Override
    public void tick() {
        super.tick();
        World world = this.f_14720197.world;
        BlockPos blockPos = new BlockPos(this.f_14720197);
        BlockPos blockPos2 = this.m_93806559(blockPos, world);
        Random random = this.f_14720197.getRandom();
        if (this.hasReachedTarget() && blockPos2 != null) {
            if (this.f_47044819 > 0) {
                Vec3d vec3d = this.f_14720197.m_94091929();
                this.f_14720197.m_32166403(vec3d.x, 0.3, vec3d.z);
                if (!world.isClient) {
                    double d = 0.08;
                    ((ServerWorld)world)
                        .addParticle(
                            new ItemParticleOptions(ParticleTypes.ITEM, new ItemStack(Items.EGG)),
                            blockPos2.getX() + 0.5,
                            blockPos2.getY() + 0.7,
                            blockPos2.getZ() + 0.5,
                            3,
                            (random.nextFloat() - 0.5) * 0.08,
                            (random.nextFloat() - 0.5) * 0.08,
                            (random.nextFloat() - 0.5) * 0.08,
                            0.15F
                        );
                }
            }

            if (this.f_47044819 % 2 == 0) {
                Vec3d vec3d2 = this.f_14720197.m_94091929();
                this.f_14720197.m_32166403(vec3d2.x, -0.3, vec3d2.z);
                if (this.f_47044819 % 6 == 0) {
                    this.tickStepping(world, this.target);
                }
            }

            if (this.f_47044819 > 60) {
                world.removeBlock(blockPos2, false);
                if (!world.isClient) {
                    for (int i = 0; i < 20; i++) {
                        double e = random.nextGaussian() * 0.02;
                        double f = random.nextGaussian() * 0.02;
                        double g = random.nextGaussian() * 0.02;
                        ((ServerWorld)world)
                            .addParticle(ParticleTypes.POOF, blockPos2.getX() + 0.5, blockPos2.getY(), blockPos2.getZ() + 0.5, 1, e, f, g, 0.15F);
                    }

                    this.onDestroyBlock(world, blockPos2);
                }
            }

            this.f_47044819++;
        }
    }

    @Nullable
    private BlockPos m_93806559(BlockPos blockPos, BlockView blockView) {
        if (blockView.getBlockState(blockPos).getBlock() == this.f_29631119) {
            return blockPos;
        }

        BlockPos[] blockPoss = new BlockPos[]{blockPos.down(), blockPos.west(), blockPos.east(), blockPos.north(), blockPos.south(), blockPos.down().down()};

        for (BlockPos blockPos2 : blockPoss) {
            if (blockView.getBlockState(blockPos2).getBlock() == this.f_29631119) {
                return blockPos2;
            }
        }

        return null;
    }

    @Override
    protected boolean isValidTarget(WorldView worldView, BlockPos blockPos) {
        ChunkAccess chunkAccess = worldView.m_62555072(blockPos.getX() >> 4, blockPos.getZ() >> 4, ChunkStatus.FULL_CHUNK, false);
        return chunkAccess == null
            ? false
            : chunkAccess.getBlockState(blockPos).getBlock() == this.f_29631119
                && chunkAccess.getBlockState(blockPos.up()).isAir()
                && chunkAccess.getBlockState(blockPos.up(2)).isAir();
    }
}

