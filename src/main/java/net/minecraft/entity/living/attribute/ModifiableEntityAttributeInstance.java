package net.minecraft.entity.living.attribute;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ModifiableEntityAttributeInstance implements EntityAttributeInstance {
    private final AbstractEntityAttributeContainer container;
    private final EntityAttribute attribute;
    private final Map modifiersByOperation = Maps.newHashMap();
    private final Map modifiersByName = Maps.newHashMap();
    private final Map modifiersById = Maps.newHashMap();
    private double base;
    private boolean dirty = true;
    private double value;

    public ModifiableEntityAttributeInstance(AbstractEntityAttributeContainer var1, EntityAttribute var2) {
        this.container = var1;
        this.attribute = var2;
        this.base = var2.getDefault();

        for (int var3 = 0; var3 < 3; var3++) {
            this.modifiersByOperation.put(var3, Sets.newHashSet());
        }
    }

    @Override
    public EntityAttribute getAttribute() {
        return this.attribute;
    }

    @Override
    public double getBase() {
        return this.base;
    }

    @Override
    public void setBase(double var1) {
        if (var1 != this.getBase()) {
            this.base = var1;
            this.markDirty();
        }
    }

    @Override
    public Collection getModifiers(int var1) {
        return (Collection)this.modifiersByOperation.get(var1);
    }

    @Override
    public Collection getModifiers() {
        HashSet var1 = Sets.newHashSet();

        for (int var2 = 0; var2 < 3; var2++) {
            var1.addAll(this.getModifiers(var2));
        }

        return var1;
    }

    @Override
    public AttributeModifier getModifier(UUID var1) {
        return (AttributeModifier)this.modifiersById.get(var1);
    }

    @Override
    public boolean hasModifier(AttributeModifier var1) {
        return this.modifiersById.get(var1.getId()) != null;
    }

    @Override
    public void addModifier(AttributeModifier var1) {
        if (this.getModifier(var1.getId()) != null) {
            throw new IllegalArgumentException("Modifier is already applied on this attribute!");
        }

        Set var2 = (Set)this.modifiersByName.get(var1.getName());
        if (var2 == null) {
            var2 = Sets.newHashSet();
            this.modifiersByName.put(var1.getName(), var2);
        }

        ((Set)this.modifiersByOperation.get(var1.getOperation())).add(var1);
        var2.add(var1);
        this.modifiersById.put(var1.getId(), var1);
        this.markDirty();
    }

    protected void markDirty() {
        this.dirty = true;
        this.container.track(this);
    }

    @Override
    public void removeModifier(AttributeModifier var1) {
        for (int var2 = 0; var2 < 3; var2++) {
            Set var3 = (Set)this.modifiersByOperation.get(var2);
            var3.remove(var1);
        }

        Set var4 = (Set)this.modifiersByName.get(var1.getName());
        if (var4 != null) {
            var4.remove(var1);
            if (var4.isEmpty()) {
                this.modifiersByName.remove(var1.getName());
            }
        }

        this.modifiersById.remove(var1.getId());
        this.markDirty();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void clearModifiers() {
        Collection var1 = this.getModifiers();
        if (var1 != null) {
            for (AttributeModifier var3 : Lists.newArrayList(var1)) {
                this.removeModifier(var3);
            }
        }
    }

    @Override
    public double get() {
        if (this.dirty) {
            this.value = this.computeValue();
            this.dirty = false;
        }

        return this.value;
    }

    private double computeValue() {
        double var1 = this.getBase();

        for (AttributeModifier var4 : this.getAppliedModifiers(0)) {
            var1 += var4.get();
        }

        double var7 = var1;

        for (AttributeModifier var6 : this.getAppliedModifiers(1)) {
            var7 += var1 * var6.get();
        }

        for (AttributeModifier var9 : this.getAppliedModifiers(2)) {
            var7 *= 1.0 + var9.get();
        }

        return this.attribute.clamp(var7);
    }

    private Collection getAppliedModifiers(int var1) {
        HashSet var2 = Sets.newHashSet(this.getModifiers(var1));

        for (EntityAttribute var3 = this.attribute.getParent(); var3 != null; var3 = var3.getParent()) {
            EntityAttributeInstance var4 = this.container.get(var3);
            if (var4 != null) {
                var2.addAll(var4.getModifiers(var1));
            }
        }

        return var2;
    }
}

