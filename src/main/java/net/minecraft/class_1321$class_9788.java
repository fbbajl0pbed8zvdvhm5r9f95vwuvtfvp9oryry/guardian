package net.minecraft;

import net.minecraft.entity.ai.goal.EscapeDangerGoal;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.registry.tag.TagKey;

public class class_1321$class_9788 extends EscapeDangerGoal {
    public class_1321$class_9788(final TameableEntity tameableEntity, final double d, final TagKey tagKey) {
        super(tameableEntity, d, tagKey);
        this.field_52006 = tameableEntity;
    }

    public class_1321$class_9788(final TameableEntity tameableEntity, final double d) {
        super(tameableEntity, d);
        this.field_52006 = tameableEntity;
    }

    @Override
    public void tick() {
        if (!this.field_52006.method_60715() && this.field_52006.method_60714()) {
            this.field_52006.method_60713();
        }

        super.tick();
    }
}

