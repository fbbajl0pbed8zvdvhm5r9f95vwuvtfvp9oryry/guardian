package net.minecraft;

import java.util.Random;
import net.minecraft.entity.ai.control.MoveControl;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.mob.GhastEntity;

class class_2647 extends Goal {
    private GhastEntity field_12071;

    public class_2647(GhastEntity var1) {
        this.field_12071 = var1;
        this.setCategoryBits(1);
    }

    @Override
    public boolean canStart() {
        MoveControl var1 = this.field_12071.getMotionHelper();
        if (!var1.isMoving()) {
            return true;
        }

        double var2 = var1.getTargetX() - this.field_12071.x;
        double var4 = var1.getTargetY() - this.field_12071.y;
        double var6 = var1.getTargetZ() - this.field_12071.z;
        double var8 = var2 * var2 + var4 * var4 + var6 * var6;
        return var8 < 1.0 || var8 > 3600.0;
    }

    @Override
    public boolean shouldContinue() {
        return false;
    }

    @Override
    public void start() {
        Random var1 = this.field_12071.getRandom();
        double var2 = this.field_12071.x + (var1.nextFloat() * 2.0F - 1.0F) * 16.0F;
        double var4 = this.field_12071.y + (var1.nextFloat() * 2.0F - 1.0F) * 16.0F;
        double var6 = this.field_12071.z + (var1.nextFloat() * 2.0F - 1.0F) * 16.0F;
        this.field_12071.getMotionHelper().moveTo(var2, var4, var6, 1.0);
    }
}

