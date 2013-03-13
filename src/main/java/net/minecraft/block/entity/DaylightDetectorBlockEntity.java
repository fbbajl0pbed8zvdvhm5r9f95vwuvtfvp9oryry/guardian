package net.minecraft.block.entity;

import net.minecraft.block.DaylightDetectorBlock;

public class DaylightDetectorBlockEntity extends BlockEntity {
    @Override
    public void method_545() {
        if (this.world != null && !this.world.isClient && this.world.getLastUpdateTime() % 20L == 0L) {
            this.block = this.getBlock();
            if (this.block != null && this.block instanceof DaylightDetectorBlock) {
                ((DaylightDetectorBlock)this.block).method_4752(this.world, this.x, this.y, this.z);
            }
        }
    }
}

