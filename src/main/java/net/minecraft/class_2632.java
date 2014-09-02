package net.minecraft;

import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.passive.SquidEntity;
import net.minecraft.util.math.MathHelper;

class class_2632 extends Goal {
    private SquidEntity field_12007;

    public class_2632(SquidEntity var1) {
        this.field_12007 = var1;
    }

    @Override
    public boolean canStart() {
        return true;
    }

    @Override
    public void tick() {
        int var1 = this.field_12007.method_6117();
        if (var1 > 100) {
            this.field_12007.setConstantVelocity(0.0F, 0.0F, 0.0F);
        } else if (this.field_12007.getRandom().nextInt(50) == 0 || !SquidEntity.method_11104(this.field_12007) || !this.field_12007.hasConstantVelocity()) {
            float var2 = this.field_12007.getRandom().nextFloat() * (float) Math.PI * 2.0F;
            float var3 = MathHelper.cos(var2) * 0.2F;
            float var4 = -0.1F + this.field_12007.getRandom().nextFloat() * 0.2F;
            float var5 = MathHelper.sin(var2) * 0.2F;
            this.field_12007.setConstantVelocity(var3, var4, var5);
        }
    }
}

