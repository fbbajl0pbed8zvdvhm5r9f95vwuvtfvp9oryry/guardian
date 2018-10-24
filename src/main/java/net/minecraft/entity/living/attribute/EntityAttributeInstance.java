package net.minecraft.entity.living.attribute;

import java.util.Collection;
import java.util.UUID;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public interface EntityAttributeInstance {
    EntityAttribute getAttribute();

    double getBase();

    void setBase(double d);

    Collection<AttributeModifier> getModifiers(AttributeModifier.C_61314145 c_61314145);

    Collection<AttributeModifier> getModifiers();

    boolean hasModifier(AttributeModifier attributeModifier);

    @Nullable
    AttributeModifier getModifier(UUID uUID);

    void addModifier(AttributeModifier attributeModifier);

    void removeModifier(AttributeModifier attributeModifier);

    void removeModifier(UUID uUID);

    @Environment(EnvType.CLIENT)
    void clearModifiers();

    double get();
}

