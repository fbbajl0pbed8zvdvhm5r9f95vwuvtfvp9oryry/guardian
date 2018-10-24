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
    private final Map<AttributeModifier.C_61314145, Set<AttributeModifier>> modifiersByOperation = Maps.newEnumMap(AttributeModifier.C_61314145.class);
    private final Map<String, Set<AttributeModifier>> modifiersByName = Maps.newHashMap();
    private final Map<UUID, AttributeModifier> modifiersById = Maps.newHashMap();
    private double base;
    private boolean dirty = true;
    private double value;

    public ModifiableEntityAttributeInstance(AbstractEntityAttributeContainer abstractEntityAttributeContainer, EntityAttribute entityAttribute) {
        this.container = abstractEntityAttributeContainer;
        this.attribute = entityAttribute;
        this.base = entityAttribute.getDefault();

        for (AttributeModifier.C_61314145 c_61314145 : AttributeModifier.C_61314145.values()) {
            this.modifiersByOperation.put(c_61314145, Sets.newHashSet());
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
    public Collection<AttributeModifier> getModifiers(AttributeModifier.C_61314145 c_61314145) {
        return this.modifiersByOperation.get(c_61314145);
    }

    @Override
    public Collection<AttributeModifier> getModifiers() {
        Set<AttributeModifier> set = Sets.newHashSet();

        for (AttributeModifier.C_61314145 c_61314145 : AttributeModifier.C_61314145.values()) {
            set.addAll(this.getModifiers(c_61314145));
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

        Set<AttributeModifier> set = this.modifiersByName.computeIfAbsent(attributeModifier.getName(), string -> Sets.newHashSet());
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
        for (AttributeModifier.C_61314145 c_61314145 : AttributeModifier.C_61314145.values()) {
            this.modifiersByOperation.get(c_61314145).remove(attributeModifier);
        }

        Set<AttributeModifier> set = this.modifiersByName.get(attributeModifier.getName());
        if (set != null) {
            set.remove(attributeModifier);
            if (set.isEmpty()) {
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

        for (AttributeModifier attributeModifier : this.getAppliedModifiers(AttributeModifier.C_61314145.ADDITION)) {
            d += attributeModifier.get();
        }

        double e = d;

        for (AttributeModifier attributeModifier2 : this.getAppliedModifiers(AttributeModifier.C_61314145.MULTIPLY_BASE)) {
            e += d * attributeModifier2.get();
        }

        for (AttributeModifier attributeModifier3 : this.getAppliedModifiers(AttributeModifier.C_61314145.MULTIPLY_TOTAL)) {
            e *= 1.0 + attributeModifier3.get();
        }

        return this.attribute.clamp(e);
    }

    private Collection<AttributeModifier> getAppliedModifiers(AttributeModifier.C_61314145 c_61314145) {
        Set<AttributeModifier> set = Sets.newHashSet(this.getModifiers(c_61314145));

        for (EntityAttribute entityAttribute = this.attribute.getParent(); entityAttribute != null; entityAttribute = entityAttribute.getParent()) {
            EntityAttributeInstance entityAttributeInstance = this.container.get(entityAttribute);
            if (entityAttributeInstance != null) {
                set.addAll(entityAttributeInstance.getModifiers(c_61314145));
            }
        }

        return set;
    }
}

