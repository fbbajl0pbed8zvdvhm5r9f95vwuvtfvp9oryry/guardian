package net.minecraft.block;

import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;

class BeaconBlock__83737086__2149193 implements Runnable {
    BeaconBlock__83737086__2149193(BeaconBlock__7564364 var1, BlockPos var2) {
        this.f_8844632 = var1;
        this.f_0766307 = var2;
    }

    @Override
    public void run() {
        BlockEntity var1 = this.f_8844632.f_9399162.getBlockEntity(this.f_0766307);
        if (var1 instanceof BeaconBlockEntity) {
            ((BeaconBlockEntity)var1).update();
            this.f_8844632.f_9399162.addBlockEvent(this.f_0766307, Blocks.BEACON, 1, 0);
        }
    }
}

