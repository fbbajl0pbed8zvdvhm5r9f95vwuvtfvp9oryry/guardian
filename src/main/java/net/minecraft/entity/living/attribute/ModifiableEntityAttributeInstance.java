package net.minecraft.entity.living.attribute;

import com.google.common.collect.Maps;
import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class ModifiableEntityAttributeInstance {
    private final EntityAttribute attribute;
    private final Map modifiersByOperation = Maps.newHashMap();
    private final Map modifiersByName = Maps.newHashMap();
    private final Map modifiersById = Maps.newHashMap();
    private double base;
    private boolean dirty = true;
    private double value;

    public ModifiableEntityAttributeInstance(EntityAttribute var1) {
        this.attribute = var1;
        this.base = var1.getDefault();

        for (int var2 = 0; var2 < 3; var2++) {
            this.modifiersByOperation.put(var2, new HashSet());
        }
    }

    public EntityAttribute getAttribute() {
        return this.attribute;
    }

    public double getBase() {
        return this.base;
    }

    public void setBase(double var1) {
        this.base = var1;
        this.dirty = true;
    }

    public Collection getModifiers(int var1) {
        return (Collection)this.modifiersByOperation.get(var1);
    }

    public Collection getModifiers() {
        HashSet var1 = new HashSet();

        for (int var2 = 0; var2 < 3; var2++) {
            var1.addAll(this.getModifiers(var2));
        }

        return var1;
    }

    public AttributeModifier getModifier(UUID var1) {
        return (AttributeModifier)this.modifiersById.get(var1);
    }

    public void addModifier(AttributeModifier var1) {
        if (this.getModifier(var1.getId()) != null) {
            throw new IllegalArgumentException("Modifier is already applied on this attribute!");
        }

        Set var2 = (Set)this.modifiersByName.get(var1.getName());
        if (var2 == null) {
            var2 = new HashSet();
            this.modifiersByName.put(var1.getName(), var2);
        }

        ((Set)this.modifiersByOperation.get(var1.getOperation())).add(var1);
        var2.add(var1);
        this.modifiersById.put(var1.getId(), var1);
        this.dirty = true;
    }

    public void removeModifier(AttributeModifier var1) {
        for (int var2 = 0; var2 < 3; var2++) {
            Set var3 = (Set)this.modifiersByOperation.get(var2);
            var3.remove(var1);
        }

        Set var4 = (Set)this.modifiersByName.get(var1.getName());
        var4.remove(var1);
        if (var4.isEmpty()) {
            this.modifiersByName.remove(var1.getName());
        }

        this.modifiersById.remove(var1.getId());
        this.dirty = true;
    }

    public void removeModifier(UUID var1) {
        AttributeModifier var2 = this.getModifier(var1);
        if (var2 != null) {
            this.removeModifier(var2);
        }
    }

    public double get() {
        if (this.dirty) {
            this.value = this.computeValue();
        }

        return this.value;
    }

    private double computeValue() {
        double var1 = this.getBase();

        for (AttributeModifier var4 : this.getModifiers(0)) {
            var1 += var4.get();
        }

        double var7 = var1;

        for (AttributeModifier var6 : this.getModifiers(1)) {
            var7 += var1 * var6.get();
        }

        for (AttributeModifier var9 : this.getModifiers(2)) {
            var7 *= 1.0 + var9.get();
        }

        return this.attribute.clamp(var7);
    }
}

