package net.minecraft.unmapped;

import java.util.EnumSet;
import net.minecraft.entity.ai.goal.Goal;

public abstract class C_7188936 extends Goal {
    public C_7188936() {
        this.setControls(EnumSet.of(Goal.C_6614172.f_0740888, Goal.C_6614172.f_8551593));
    }

    protected float m_1437338(float f, float g, float h) {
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

