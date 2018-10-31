package net.minecraft.entity.ai.goal;

import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.FurnaceBlock;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.BedPart;
import net.minecraft.entity.living.mob.passive.animal.tameable.OcelotEntity;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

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
    protected boolean isValidTarget(WorldView worldView, BlockPos blockPos) {
        if (!worldView.isAir(blockPos.up())) {
            return false;
        } else {
            BlockState blockState = worldView.getBlockState(blockPos);
            Block block = blockState.getBlock();
            if (block == Blocks.CHEST) {
                return ChestBlockEntity.getViewerCount(worldView, blockPos) < 1;
            } else {
                return block == Blocks.FURNACE && blockState.get(FurnaceBlock.LIT)
                    ? true
                    : block.is(BlockTags.f_9902330) && blockState.get(BedBlock.PART) != BedPart.HEAD;
            }
        }
    }
}

