package net.minecraft.entity.ai.goal;

import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.OcelotEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class OcelotSitOnBlockGoal extends GoToBlockGoal {
    private final OcelotEntity ocelot;

    public OcelotSitOnBlockGoal(OcelotEntity var1, double var2) {
        super(var1, var2, 8);
        this.ocelot = var1;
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
    protected boolean isValidTarget(World var1, BlockPos var2) {
        if (!var1.isAir(var2.up())) {
            return false;
        }

        Block var3 = var1.getBlockState(var2).getBlock();
        int var4 = var1.getBlockMetadata(var2);
        if (var3 == Blocks.CHEST) {
            ChestBlockEntity var5 = (ChestBlockEntity)var1.getBlockEntity(var2);
            if (var5.viewerCount < 1) {
                return true;
            }
        } else {
            if (var3 == Blocks.LIT_FURNACE) {
                return true;
            }

            if (var3 == Blocks.BED && !BedBlock.isHeadOfBed(var4)) {
                return true;
            }
        }

        return false;
    }
}

