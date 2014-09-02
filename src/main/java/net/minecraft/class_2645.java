package net.minecraft;

import net.minecraft.entity.ai.control.MoveControl;
import net.minecraft.entity.mob.GhastEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;

class class_2645 extends MoveControl {
    private GhastEntity field_12067;
    private int field_12068;

    public class_2645(GhastEntity var1) {
        super(var1);
        this.field_12067 = var1;
    }

    @Override
    public void updateMovement() {
        if (this.moving) {
            double var1 = this.targetX - this.field_12067.x;
            double var3 = this.targetY - this.field_12067.y;
            double var5 = this.targetZ - this.field_12067.z;
            double var7 = var1 * var1 + var3 * var3 + var5 * var5;
            if (this.field_12068-- <= 0) {
                this.field_12068 = this.field_12068 + this.field_12067.getRandom().nextInt(5) + 2;
                var7 = MathHelper.sqrt(var7);
                if (this.method_11190(this.targetX, this.targetY, this.targetZ, var7)) {
                    this.field_12067.velocityX += var1 / var7 * 0.1;
                    this.field_12067.velocityY += var3 / var7 * 0.1;
                    this.field_12067.velocityZ += var5 / var7 * 0.1;
                } else {
                    this.moving = false;
                }
            }
        }
    }

    private boolean method_11190(double var1, double var3, double var5, double var7) {
        double var9 = (var1 - this.field_12067.x) / var7;
        double var11 = (var3 - this.field_12067.y) / var7;
        double var13 = (var5 - this.field_12067.z) / var7;
        Box var15 = this.field_12067.getBoundingBox();

        for (int var16 = 1; var16 < var7; var16++) {
            var15 = var15.offset(var9, var11, var13);
            if (!this.field_12067.world.doesBoxCollide(this.field_12067, var15).isEmpty()) {
                return false;
            }
        }

        return true;
    }
}

