package net.minecraft.entity.ai.goal;

import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.mob.passive.animal.tameable.OcelotEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class OcelotSitOnBlockGoal extends GoToBlockGoal {
    private final OcelotEntity ocelot;

    public OcelotSitOnBlockGoal(OcelotEntity ocelotEntity, double d) {
        super(ocelotEntity, d, 8);
        this.ocelot = ocelotEntity;
    }

    @Override
    public boolean canStart() {
        return this.ocelot.isTamed() && !this.ocelot.isSitting() && super.canStart();
    }

    @Override
    public boolean shouldContinue() {
        return super.shouldContinue();
    }

    @Override
    public void start() {
        super.start();
        this.ocelot.getSitGoal().setEnabledWithOwner(false);
    }

    @Override
    public void stop() {
        super.stop();
        this.ocelot.setSitting(false);
    }

    @Override
    public void tick() {
        super.tick();
        this.ocelot.getSitGoal().setEnabledWithOwner(false);
        if (!this.hasReachedTarget()) {
            this.ocelot.setSitting(false);
        } else if (!this.ocelot.isSitting()) {
            this.ocelot.setSitting(true);
        }
    }

    @Override
    protected boolean isValidTarget(World world, BlockPos blockPos) {
        if (!world.isAir(blockPos.up())) {
            return false;
        }

        BlockState blockState = world.getBlockState(blockPos);
        Block block = blockState.getBlock();
        if (block == Blocks.CHEST) {
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity instanceof ChestBlockEntity && ((ChestBlockEntity)blockEntity).viewerCount < 1) {
                return true;
            }
        } else {
            if (block == Blocks.LIT_FURNACE) {
                return true;
            }

            if (block == Blocks.BED && blockState.get(BedBlock.PART) != BedBlock.Part.HEAD) {
                return true;
            }
        }

        return false;
    }
}

