package net.minecraft.block.entity;

public class TrappedChestBlockEntity extends ChestBlockEntity {
    @Override
    protected void notifyViewerCountChange() {
        super.notifyViewerCountChange();
        this.world.updateNeighbors(this.pos.down(), this.getBlockState().getBlock());
    }
}

