package net.minecraft.entity.living.attribute;

import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ReadOnlyEntityAttributeInstance implements EntityAttributeInstance {
    private final EntityAttribute attribute;
    private double value;

    public ReadOnlyEntityAttributeInstance(EntityAttribute var1) {
        this.attribute = var1;
        this.value = var1.getDefault();
    }

    @Override
    public EntityAttribute getAttribute() {
        return this.attribute;
    }

    @Override
    public double getBase() {
        return this.value;
    }

    @Override
    public void setBase(double var1) {
    }

    @Override
    public Collection getModifiers() {
        return Sets.newHashSet();
    }

    @Override
    public AttributeModifier getModifier(UUID var1) {
        return null;
    }

    @Override
    public void addModifier(AttributeModifier var1) {
        throw new UnsupportedOperationException("Cannot modify readonly attribute");
    }

    @Override
    public void removeModifier(AttributeModifier var1) {
        throw new UnsupportedOperationException("Cannot modify readonly attribute");
    }

    @Override
    public double get() {
        return this.value;
    }

    @Environment(EnvType.CLIENT)
    public void set(double var1) {
        this.value = var1;
    }
}

