package net.minecraft.entity.living.attribute;

import java.util.Collection;
import java.util.UUID;

public interface EntityAttributeInstance {
    EntityAttribute getAttribute();

    double getBase();

    void setBase(double d);

    Collection getModifiers();

    AttributeModifier getModifier(UUID uUID);

    void addModifier(AttributeModifier attributeModifier);

    void removeModifier(AttributeModifier attributeModifier);

    double get();
}

