package net.minecraft;

import java.util.EnumSet;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.boss.WitherEntity;

class class_1528$class_1529 extends Goal {
    public class_1528$class_1529(WitherEntity var1) {
        this.field_7096 = var1;
        this.setControls(EnumSet.of(Goal.Control.MOVE, Goal.Control.JUMP, Goal.Control.LOOK));
    }

    @Override
    public boolean canStart() {
        return this.field_7096.getInvulnerableTimer() > 0;
    }
}

