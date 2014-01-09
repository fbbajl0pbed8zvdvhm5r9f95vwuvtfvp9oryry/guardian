package net.minecraft.entity.ai.goal;

import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.OcelotEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class OcelotSitOnBlockGoal extends Goal {
    private final OcelotEntity ocelot;
    private final double speed;
    private int timer;
    private int sittingTimer;
    private int maxStayTime;
    private int targetBlockX;
    private int targetBlockY;
    private int targetBlockZ;

    public OcelotSitOnBlockGoal(OcelotEntity var1, double var2) {
        this.ocelot = var1;
        this.speed = var2;
        this.setControls(5);
    }

    @Override
    public boolean canStart() {
        return this.ocelot.isTamed() && !this.ocelot.isSitting() && this.ocelot.getRandom().nextDouble() <= 0.0065F && this.isNearValidBlock();
    }

    @Override
    public boolean shouldContinue() {
        return this.timer <= this.maxStayTime
            && this.sittingTimer <= 60
            && this.canSitOnBlock(this.ocelot.world, this.targetBlockX, this.targetBlockY, this.targetBlockZ);
    }

    @Override
    public void start() {
        this.ocelot.getNavigation().moveTo(this.targetBlockX + 0.5, this.targetBlockY + 1, this.targetBlockZ + 0.5, this.speed);
        this.timer = 0;
        this.sittingTimer = 0;
        this.maxStayTime = this.ocelot.getRandom().nextInt(this.ocelot.getRandom().nextInt(1200) + 1200) + 1200;
        this.ocelot.getSitGoal().setEnabledWithOwner(false);
    }

    @Override
    public void stop() {
        this.ocelot.setSitting(false);
    }

    @Override
    public void tick() {
        this.timer++;
        this.ocelot.getSitGoal().setEnabledWithOwner(false);
        if (this.ocelot.squaredDistanceTo(this.targetBlockX, this.targetBlockY + 1, this.targetBlockZ) > 1.0) {
            this.ocelot.setSitting(false);
            this.ocelot.getNavigation().moveTo(this.targetBlockX + 0.5, this.targetBlockY + 1, this.targetBlockZ + 0.5, this.speed);
            this.sittingTimer++;
        } else if (!this.ocelot.isSitting()) {
            this.ocelot.setSitting(true);
        } else {
            this.sittingTimer--;
        }
    }

    private boolean isNearValidBlock() {
        int var1 = (int)this.ocelot.y;
        double var2 = 2.147483647E9;

        for (int var4 = (int)this.ocelot.x - 8; var4 < this.ocelot.x + 8.0; var4++) {
            for (int var5 = (int)this.ocelot.z - 8; var5 < this.ocelot.z + 8.0; var5++) {
                if (this.canSitOnBlock(this.ocelot.world, var4, var1, var5) && this.ocelot.world.isAir(new BlockPos(var4, var1 + 1, var5))) {
                    double var6 = this.ocelot.squaredDistanceTo(var4, var1, var5);
                    if (var6 < var2) {
                        this.targetBlockX = var4;
                        this.targetBlockY = var1;
                        this.targetBlockZ = var5;
                        var2 = var6;
                    }
                }
            }
        }

        return var2 < 2.147483647E9;
    }

    private boolean canSitOnBlock(World var1, int var2, int var3, int var4) {
        Block var5 = var1.getBlock(new BlockPos(var2, var3, var4));
        int var6 = var1.getBlockMetadata(new BlockPos(var2, var3, var4));
        if (var5 == Blocks.CHEST) {
            ChestBlockEntity var7 = (ChestBlockEntity)var1.getBlockEntity(new BlockPos(var2, var3, var4));
            if (var7.viewerCount < 1) {
                return true;
            }
        } else {
            if (var5 == Blocks.LIT_FURNACE) {
                return true;
            }

            if (var5 == Blocks.BED && !BedBlock.isHeadOfBed(var6)) {
                return true;
            }
        }

        return false;
    }
}

