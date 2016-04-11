package net.minecraft.entity.living.attribute;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ModifiableEntityAttributeInstance implements EntityAttributeInstance {
    private final AbstractEntityAttributeContainer container;
    private final EntityAttribute attribute;
    private final Map<Integer, Set<AttributeModifier>> modifiersByOperation = Maps.newHashMap();
    private final Map<String, Set<AttributeModifier>> modifiersByName = Maps.newHashMap();
    private final Map<UUID, AttributeModifier> modifiersById = Maps.newHashMap();
    private double base;
    private boolean dirty = true;
    private double value;

    public ModifiableEntityAttributeInstance(AbstractEntityAttributeContainer abstractEntityAttributeContainer, EntityAttribute entityAttribute) {
        this.container = abstractEntityAttributeContainer;
        this.attribute = entityAttribute;
        this.base = entityAttribute.getDefault();

        for (int i = 0; i < 3; i++) {
            this.modifiersByOperation.put(i, Sets.newHashSet());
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
    public void setBase(double d) {
        if (d != this.getBase()) {
            this.base = d;
            this.markDirty();
        }
    }

    @Override
    public Collection<AttributeModifier> getModifiers(int i) {
        return this.modifiersByOperation.get(i);
    }

    @Override
    public Collection<AttributeModifier> getModifiers() {
        Set<AttributeModifier> set = Sets.newHashSet();

        for (int i = 0; i < 3; i++) {
            set.addAll(this.getModifiers(i));
        }

        return set;
    }

    @Nullable
    @Override
    public AttributeModifier getModifier(UUID uUID) {
        return this.modifiersById.get(uUID);
    }

    @Override
    public boolean hasModifier(AttributeModifier attributeModifier) {
        return this.modifiersById.get(attributeModifier.getId()) != null;
    }

    @Override
    public void addModifier(AttributeModifier attributeModifier) {
        if (this.getModifier(attributeModifier.getId()) != null) {
            throw new IllegalArgumentException("Modifier is already applied on this attribute!");
        }

        Set<AttributeModifier> set = this.modifiersByName.get(attributeModifier.getName());
        if (set == null) {
            set = Sets.newHashSet();
            this.modifiersByName.put(attributeModifier.getName(), set);
        }

        this.modifiersByOperation.get(attributeModifier.getOperation()).add(attributeModifier);
        set.add(attributeModifier);
        this.modifiersById.put(attributeModifier.getId(), attributeModifier);
        this.markDirty();
    }

    protected void markDirty() {
        this.dirty = true;
        this.container.track(this);
    }

    @Override
    public void removeModifier(AttributeModifier attributeModifier) {
        for (int i = 0; i < 3; i++) {
            Set<AttributeModifier> set = this.modifiersByOperation.get(i);
            set.remove(attributeModifier);
        }

        Set<AttributeModifier> set2 = this.modifiersByName.get(attributeModifier.getName());
        if (set2 != null) {
            set2.remove(attributeModifier);
            if (set2.isEmpty()) {
                this.modifiersByName.remove(attributeModifier.getName());
            }
        }

        this.modifiersById.remove(attributeModifier.getId());
        this.markDirty();
    }

    @Override
    public void removeModifier(UUID uUID) {
        AttributeModifier attributeModifier = this.getModifier(uUID);
        if (attributeModifier != null) {
            this.removeModifier(attributeModifier);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void clearModifiers() {
        Collection<AttributeModifier> collection = this.getModifiers();
        if (collection != null) {
            for (AttributeModifier attributeModifier : Lists.newArrayList(collection)) {
                this.removeModifier(attributeModifier);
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
        double d = this.getBase();

        for (AttributeModifier attributeModifier : this.getAppliedModifiers(0)) {
            d += attributeModifier.get();
        }

        double e = d;

        for (AttributeModifier attributeModifier2 : this.getAppliedModifiers(1)) {
            e += d * attributeModifier2.get();
        }

        for (AttributeModifier attributeModifier3 : this.getAppliedModifiers(2)) {
            e *= 1.0 + attributeModifier3.get();
        }

        return this.attribute.clamp(e);
    }

    private Collection<AttributeModifier> getAppliedModifiers(int i) {
        Set<AttributeModifier> set = Sets.newHashSet(this.getModifiers(i));

        for (EntityAttribute entityAttribute = this.attribute.getParent(); entityAttribute != null; entityAttribute = entityAttribute.getParent()) {
            EntityAttributeInstance entityAttributeInstance = this.container.get(entityAttribute);
            if (entityAttributeInstance != null) {
                set.addAll(entityAttributeInstance.getModifiers(i));
            }
        }

        return set;
    }
}

