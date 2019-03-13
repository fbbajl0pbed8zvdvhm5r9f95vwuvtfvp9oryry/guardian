package net.minecraft.unmapped;

import java.util.EnumSet;
import net.minecraft.entity.ai.goal.Goal;

public abstract class C_75188721 extends Goal {
    public C_75188721() {
        this.setControls(EnumSet.of(Goal.C_33472295.MOVE, Goal.C_33472295.JUMP));
    }

    protected float m_94109508(float f, float g, float h) {
        float i = g - f;

        while (i < -180.0F) {
            i += 360.0F;
        }

        while (i >= 180.0F) {
            i -= 360.0F;
        }

        return f + h * i;
    }
}

