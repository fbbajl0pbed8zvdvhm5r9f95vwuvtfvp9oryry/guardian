package net.minecraft.entity.living.mob.monster;

import java.util.Random;
import net.minecraft.entity.ai.control.MovementControl;
import net.minecraft.entity.ai.goal.Goal;

class GhastEntity__MoveAroundGoal extends Goal {
    private GhastEntity ghast;

    public GhastEntity__MoveAroundGoal(GhastEntity var1) {
        this.ghast = var1;
        this.setControls(1);
    }

    @Override
    public boolean canStart() {
        MovementControl var1 = this.ghast.getMovementControl();
        if (!var1.isMoving()) {
            return true;
        }

        double var2 = var1.getX() - this.ghast.x;
        double var4 = var1.getY() - this.ghast.y;
        double var6 = var1.getZ() - this.ghast.z;
        double var8 = var2 * var2 + var4 * var4 + var6 * var6;
        return var8 < 1.0 || var8 > 3600.0;
    }

    @Override
    public boolean shouldContinue() {
        return false;
    }

    @Override
    public void start() {
        Random var1 = this.ghast.getRandom();
        double var2 = this.ghast.x + (var1.nextFloat() * 2.0F - 1.0F) * 16.0F;
        double var4 = this.ghast.y + (var1.nextFloat() * 2.0F - 1.0F) * 16.0F;
        double var6 = this.ghast.z + (var1.nextFloat() * 2.0F - 1.0F) * 16.0F;
        this.ghast.getMovementControl().update(var2, var4, var6, 1.0);
    }
}

