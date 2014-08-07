package net.minecraft.block;

import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;

class BeaconBlock__83737086__38173728 implements Runnable {
    BeaconBlock__83737086__38173728(BeaconBlock__83737086 var1, BlockPos var2) {
        this.f_25459059 = var1;
        this.f_75775884 = var2;
    }

    @Override
    public void run() {
        BlockEntity var1 = this.f_25459059.f_74730221.getBlockEntity(this.f_75775884);
        if (var1 instanceof BeaconBlockEntity) {
            ((BeaconBlockEntity)var1).update();
            this.f_25459059.f_74730221.addBlockEvent(this.f_75775884, Blocks.BEACON, 1, 0);
        }
    }
}

