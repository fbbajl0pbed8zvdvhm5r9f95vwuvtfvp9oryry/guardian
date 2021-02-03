package net.minecraft;

import net.minecraft.block.Oxidizable;

public interface class_5810 extends Oxidizable<class_5810.class_5811> {
    @Override
    default float method_33620() {
        return this.method_33622() == class_5810.class_5811.field_28704 ? 0.75F : 1.0F;
    }

    enum class_5811 {
        field_28704,
        field_28705,
        field_28706,
        field_28707;
    }
}

