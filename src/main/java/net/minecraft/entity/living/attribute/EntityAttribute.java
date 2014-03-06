package net.minecraft.entity.living.attribute;

public interface EntityAttribute {
    String getName();

    double clamp(double d);

    double getDefault();

    boolean isTrackable();

    EntityAttribute getParent();
}

