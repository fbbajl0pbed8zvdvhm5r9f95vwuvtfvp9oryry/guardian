package net.minecraft.block.entity;

import net.minecraft.util.Tickable;
import net.minecraft.util.math.Direction;

public class BellBlockEntity extends BlockEntity implements Tickable {
    public int ringingTime;
    public boolean ringing;
    public Direction ringingDirection;

    public BellBlockEntity() {
        super(BlockEntityType.BELL);
    }

    @Override
    public boolean doEvent(int i, int j) {
        if (i == 1) {
            this.ringingDirection = Direction.byId(j);
            this.ringingTime = 0;
            this.ringing = true;
            return true;
        } else {
            return super.doEvent(i, j);
        }
    }

    @Override
    public void tick() {
        if (this.ringing) {
            this.ringingTime++;
        }

        if (this.ringingTime >= 50) {
            this.ringing = false;
            this.ringingTime = 0;
        }
    }

    public void onRing(Direction direction) {
        this.ringingDirection = direction;
        if (this.ringing) {
            this.ringingTime = 0;
        } else {
            this.ringing = true;
        }

        if (!this.world.isClient) {
            this.world.addBlockEvent(this.getPos(), this.getBlockState().getBlock(), 1, direction.getId());
        }
    }
}

