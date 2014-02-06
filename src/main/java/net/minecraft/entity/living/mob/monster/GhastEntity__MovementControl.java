package net.minecraft.entity.living.mob.monster;

import net.minecraft.entity.ai.control.MovementControl;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;

class GhastEntity__MovementControl extends MovementControl {
    private GhastEntity ghast;
    private int cooldown;

    public GhastEntity__MovementControl(GhastEntity var1) {
        super(var1);
        this.ghast = var1;
    }

    @Override
    public void tick() {
        if (this.moving) {
            double var1 = this.x - this.ghast.x;
            double var3 = this.y - this.ghast.y;
            double var5 = this.z - this.ghast.z;
            double var7 = var1 * var1 + var3 * var3 + var5 * var5;
            if (this.cooldown-- <= 0) {
                this.cooldown = this.cooldown + this.ghast.getRandom().nextInt(5) + 2;
                var7 = MathHelper.sqrt(var7);
                if (this.hasLineOfSight(this.x, this.y, this.z, var7)) {
                    this.ghast.velocityX += var1 / var7 * 0.1;
                    this.ghast.velocityY += var3 / var7 * 0.1;
                    this.ghast.velocityZ += var5 / var7 * 0.1;
                } else {
                    this.moving = false;
                }
            }
        }
    }

    private boolean hasLineOfSight(double var1, double var3, double var5, double var7) {
        double var9 = (var1 - this.ghast.x) / var7;
        double var11 = (var3 - this.ghast.y) / var7;
        double var13 = (var5 - this.ghast.z) / var7;
        Box var15 = this.ghast.getShape();

        for (int var16 = 1; var16 < var7; var16++) {
            var15 = var15.moved(var9, var11, var13);
            if (!this.ghast.world.getCollisions(this.ghast, var15).isEmpty()) {
                return false;
            }
        }

        return true;
    }
}

