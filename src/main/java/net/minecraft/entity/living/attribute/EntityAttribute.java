package net.minecraft.entity.living.attribute;

import javax.annotation.Nullable;

public interface EntityAttribute {
    String getName();

    double clamp(double d);

    double getDefault();

    boolean isTrackable();

    @Nullable
    EntityAttribute getParent();
}

