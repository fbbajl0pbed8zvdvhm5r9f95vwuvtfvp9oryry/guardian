package net.minecraft.entity.ai.goal;

import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.enums.BedPart;
import net.minecraft.entity.passive.OcelotEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class CatSitOnBlockGoal extends MoveToTargetPosGoal {
    private final OcelotEntity ocelot;

    public CatSitOnBlockGoal(OcelotEntity var1, double var2) {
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
        if (!this.hasReached()) {
            this.ocelot.setSitting(false);
        } else if (!this.ocelot.isSitting()) {
            this.ocelot.setSitting(true);
        }
    }

    @Override
    protected boolean isTargetPos(World var1, BlockPos var2) {
        if (!var1.isAir(var2.up())) {
            return false;
        }

        BlockState var3 = var1.getBlockState(var2);
        Block var4 = var3.getBlock();
        if (var4 == Blocks.CHEST) {
            BlockEntity var5 = var1.getBlockEntity(var2);
            if (var5 instanceof ChestBlockEntity && ((ChestBlockEntity)var5).viewerCount < 1) {
                return true;
            }
        } else {
            if (var4 == Blocks.LIT_FURNACE) {
                return true;
            }

            if (var4 == Blocks.BED && var3.get(BedBlock.BED_TYPE) != BedPart.HEAD) {
                return true;
            }
        }

        return false;
    }
}

