package net.minecraft.entity.ai.control;

import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.MathHelper;

public class BodyControl {
    private MobEntity field_3428;
    private int activeTicks = 0;
    private float lastHeadYaw = 0.0F;

    public BodyControl(MobEntity var1) {
        this.field_3428 = var1;
    }

    public void tick() {
        double var1 = this.field_3428.x - this.field_3428.prevX;
        double var3 = this.field_3428.z - this.field_3428.prevZ;
        if (var1 * var1 + var3 * var3 > 2.5000003E-7F) {
            this.field_3428.field_3313 = this.field_3428.yaw;
            this.field_3428.field_3315 = this.clampAndWrapAngle(this.field_3428.field_3313, this.field_3428.field_3315, 75.0F);
            this.lastHeadYaw = this.field_3428.field_3315;
            this.activeTicks = 0;
        } else {
            float var5 = 75.0F;
            if (Math.abs(this.field_3428.field_3315 - this.lastHeadYaw) > 15.0F) {
                this.activeTicks = 0;
                this.lastHeadYaw = this.field_3428.field_3315;
            } else {
                this.activeTicks++;
                if (this.activeTicks > 10) {
                    var5 = Math.max(1.0F - (this.activeTicks - 10) / 10.0F, 0.0F) * 75.0F;
                }
            }

            this.field_3428.field_3313 = this.clampAndWrapAngle(this.field_3428.field_3315, this.field_3428.field_3313, var5);
        }
    }

    private float clampAndWrapAngle(float var1, float var2, float var3) {
        float var4 = MathHelper.wrapDegrees(var1 - var2);
        if (var4 < -var3) {
            var4 = -var3;
        }

        if (var4 >= var3) {
            var4 = var3;
        }

        return var1 - var4;
    }
}

