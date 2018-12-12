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
    }
}

