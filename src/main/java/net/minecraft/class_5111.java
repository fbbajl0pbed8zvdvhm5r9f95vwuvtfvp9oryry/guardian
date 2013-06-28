package net.minecraft;

import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.attribute.AttributeModifier;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;

public class class_5111 implements EntityAttributeInstance {
    private final EntityAttribute field_23070;
    private double field_23071;

    public class_5111(EntityAttribute var1) {
        this.field_23070 = var1;
        this.field_23071 = var1.getDefaultValue();
    }

    @Override
    public EntityAttribute getAttribute() {
        return this.field_23070;
    }

    @Override
    public double getBaseValue() {
        return this.field_23071;
    }

    @Override
    public void setBaseValue(double var1) {
    }

    @Override
    public Collection getModifiers() {
        return Sets.newHashSet();
    }

    @Override
    public AttributeModifier getByUuid(UUID var1) {
        return null;
    }

    @Override
    public void addModifier(AttributeModifier var1) {
        throw new UnsupportedOperationException("Cannot modify readonly attribute");
    }

    @Override
    public void method_6193(AttributeModifier var1) {
        throw new UnsupportedOperationException("Cannot modify readonly attribute");
    }

    @Override
    public double getValue() {
        return this.field_23071;
    }

    @Environment(EnvType.CLIENT)
    public void method_22503(double var1) {
        this.field_23071 = var1;
    }
}

