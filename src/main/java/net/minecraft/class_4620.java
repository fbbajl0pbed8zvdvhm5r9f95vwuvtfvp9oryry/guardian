package net.minecraft;

import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;

class class_4620 implements Runnable {
    class_4620(class_4619 var1, BlockPos var2) {
        this.field_9272 = var1;
        this.field_9271 = var2;
    }

    @Override
    public void run() {
        BlockEntity var1 = this.field_9272.field_9269.getBlockEntity(this.field_9271);
        if (var1 instanceof BeaconBlockEntity) {
            ((BeaconBlockEntity)var1).tickBeacon();
            this.field_9272.field_9269.addBlockAction(this.field_9271, Blocks.BEACON, 1, 0);
        }
    }
}

