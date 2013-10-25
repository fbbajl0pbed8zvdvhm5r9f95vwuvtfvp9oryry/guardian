package net.minecraft.entity.ai.goal;

import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.entity.passive.OcelotEntity;
import net.minecraft.world.World;

public class CatSitOnBlockGoal extends Goal {
    private final OcelotEntity ocelot;
    private final double field_6852;
    private int field_3564;
    private int field_3565;
    private int field_3566;
    private int field_3567;
    private int field_3568;
    private int field_3569;

    public CatSitOnBlockGoal(OcelotEntity var1, double var2) {
        this.ocelot = var1;
        this.field_6852 = var2;
        this.setCategoryBits(5);
    }

    @Override
    public boolean canStart() {
        return this.ocelot.isTamed() && !this.ocelot.isSitting() && this.ocelot.getRandom().nextDouble() <= 0.0065F && this.method_2764();
    }

    @Override
    public boolean shouldContinue() {
        return this.field_3564 <= this.field_3566
            && this.field_3565 <= 60
            && this.method_2763(this.ocelot.world, this.field_3567, this.field_3568, this.field_3569);
    }

    @Override
    public void start() {
        this.ocelot.getNavigation().startMovingTo(this.field_3567 + 0.5, this.field_3568 + 1, this.field_3569 + 0.5, this.field_6852);
        this.field_3564 = 0;
        this.field_3565 = 0;
        this.field_3566 = this.ocelot.getRandom().nextInt(this.ocelot.getRandom().nextInt(1200) + 1200) + 1200;
        this.ocelot.getSitGoal().setEnabledWithOwner(false);
    }

    @Override
    public void stop() {
        this.ocelot.setSitting(false);
    }

    @Override
    public void tick() {
        this.field_3564++;
        this.ocelot.getSitGoal().setEnabledWithOwner(false);
        if (this.ocelot.squaredDistanceTo(this.field_3567, this.field_3568 + 1, this.field_3569) > 1.0) {
            this.ocelot.setSitting(false);
            this.ocelot.getNavigation().startMovingTo(this.field_3567 + 0.5, this.field_3568 + 1, this.field_3569 + 0.5, this.field_6852);
            this.field_3565++;
        } else if (!this.ocelot.isSitting()) {
            this.ocelot.setSitting(true);
        } else {
            this.field_3565--;
        }
    }

    private boolean method_2764() {
        int var1 = (int)this.ocelot.y;
        double var2 = 2.147483647E9;

        for (int var4 = (int)this.ocelot.x - 8; var4 < this.ocelot.x + 8.0; var4++) {
            for (int var5 = (int)this.ocelot.z - 8; var5 < this.ocelot.z + 8.0; var5++) {
                if (this.method_2763(this.ocelot.world, var4, var1, var5) && this.ocelot.world.isAir(var4, var1 + 1, var5)) {
                    double var6 = this.ocelot.squaredDistanceTo(var4, var1, var5);
                    if (var6 < var2) {
                        this.field_3567 = var4;
                        this.field_3568 = var1;
                        this.field_3569 = var5;
                        var2 = var6;
                    }
                }
            }
        }

        return var2 < 2.147483647E9;
    }

    private boolean method_2763(World var1, int var2, int var3, int var4) {
        Block var5 = var1.getBlock(var2, var3, var4);
        int var6 = var1.getBlockData(var2, var3, var4);
        if (var5 == Blocks.CHEST) {
            ChestBlockEntity var7 = (ChestBlockEntity)var1.getBlockEntity(var2, var3, var4);
            if (var7.viewerCount < 1) {
                return true;
            }
        } else {
            if (var5 == Blocks.LIT_FURNACE) {
                return true;
            }

            if (var5 == Blocks.BED && !BedBlock.method_278(var6)) {
                return true;
            }
        }

        return false;
    }
}

