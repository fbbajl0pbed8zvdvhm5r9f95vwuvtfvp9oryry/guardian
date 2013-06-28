package net.minecraft.entity.attribute;

import java.util.Collection;
import java.util.UUID;

public interface EntityAttributeInstance {
    EntityAttribute getAttribute();

    double getBaseValue();

    void setBaseValue(double baseValue);

    Collection getModifiers();

    AttributeModifier getByUuid(UUID id);

    void addModifier(AttributeModifier modifier);

    void method_6193(AttributeModifier modifier);

    double getValue();
}

