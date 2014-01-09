package net.minecraft.block.entity;

import net.minecraft.block.DaylightDetectorBlock;

public class DaylightDetectorBlockEntity extends BlockEntity {
    @Override
    public void tick() {
        if (this.world != null && !this.world.isClient && this.world.getTime() % 20L == 0L) {
            this.block = this.getBlock();
            if (this.block instanceof DaylightDetectorBlock) {
                ((DaylightDetectorBlock)this.block).updateOutputState(this.world, this.pos);
            }
        }
    }
}

