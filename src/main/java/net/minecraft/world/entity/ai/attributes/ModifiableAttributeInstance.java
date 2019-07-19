package net.minecraft.world.entity.ai.attributes;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ModifiableAttributeInstance implements AttributeInstance {
    private final BaseAttributeMap attributeMap;
    private final Attribute attribute;
    private final Map<AttributeModifier.Operation, Set<AttributeModifier>> modifiers = Maps.newEnumMap(AttributeModifier.Operation.class);
    private final Map<String, Set<AttributeModifier>> modifiersByName = Maps.newHashMap();
    private final Map<UUID, AttributeModifier> modifierById = Maps.newHashMap();
    private double baseValue;
    private boolean dirty = true;
    private double cachedValue;

    public ModifiableAttributeInstance(BaseAttributeMap baseAttributeMap, Attribute attribute) {
        this.attributeMap = baseAttributeMap;
        this.attribute = attribute;
        this.baseValue = attribute.getDefaultValue();
        AttributeModifier.Operation[] var3 = AttributeModifier.Operation.values();
        int var4 = var3.length;

        for(int var5 = 0; var5 < var4; ++var5) {
            AttributeModifier.Operation operation = var3[var5];
            this.modifiers.put(operation, Sets.newHashSet());
        }

    }

    public Attribute getAttribute() {
        return this.attribute;
    }

    public double getBaseValue() {
        return this.baseValue;
    }

    public void setBaseValue(double d) {
        if (d != this.getBaseValue()) {
            this.baseValue = d;
            this.setDirty();
        }
    }

    public Collection<AttributeModifier> getModifiers(AttributeModifier.Operation operation) {
        return (Collection)this.modifiers.get(operation);
    }

    public Collection<AttributeModifier> getModifiers() {
        Set<AttributeModifier> set = Sets.newHashSet();
        AttributeModifier.Operation[] var2 = AttributeModifier.Operation.values();
        int var3 = var2.length;

        for(int var4 = 0; var4 < var3; ++var4) {
            AttributeModifier.Operation operation = var2[var4];
            set.addAll(this.getModifiers(operation));
        }

        return set;
    }

    @Nullable
    public AttributeModifier getModifier(UUID uUID) {
        return (AttributeModifier)this.modifierById.get(uUID);
    }

    public boolean hasModifier(AttributeModifier attributeModifier) {
        return this.modifierById.get(attributeModifier.getId()) != null;
    }

    public void addModifier(AttributeModifier attributeModifier) {
        if (this.getModifier(attributeModifier.getId()) != null) {
            throw new IllegalArgumentException("Modifier is already applied on this attribute!");
        } else {
            Set<AttributeModifier> set = (Set)this.modifiersByName.computeIfAbsent(attributeModifier.getName(), (string) -> {
                return Sets.newHashSet();
            });
            ((Set)this.modifiers.get(attributeModifier.getOperation())).add(attributeModifier);
            set.add(attributeModifier);
            this.modifierById.put(attributeModifier.getId(), attributeModifier);
            this.setDirty();
        }
    }

    protected void setDirty() {
        this.dirty = true;
        this.attributeMap.onAttributeModified(this);
    }

    public void removeModifier(AttributeModifier attributeModifier) {
        AttributeModifier.Operation[] var2 = AttributeModifier.Operation.values();
        int var3 = var2.length;

        for(int var4 = 0; var4 < var3; ++var4) {
            AttributeModifier.Operation operation = var2[var4];
            ((Set)this.modifiers.get(operation)).remove(attributeModifier);
        }

        Set<AttributeModifier> set = (Set)this.modifiersByName.get(attributeModifier.getName());
        if (set != null) {
            set.remove(attributeModifier);
            if (set.isEmpty()) {
                this.modifiersByName.remove(attributeModifier.getName());
            }
        }

        this.modifierById.remove(attributeModifier.getId());
        this.setDirty();
    }

    public void removeModifier(UUID uUID) {
        AttributeModifier attributeModifier = this.getModifier(uUID);
        if (attributeModifier != null) {
            this.removeModifier(attributeModifier);
        }

    }

    @Environment(EnvType.CLIENT)
    public void removeModifiers() {
        Collection<AttributeModifier> collection = this.getModifiers();
        if (collection != null) {
            Collection<AttributeModifier> collection = Lists.newArrayList((Iterable)collection);
            Iterator var2 = collection.iterator();

            while(var2.hasNext()) {
                AttributeModifier attributeModifier = (AttributeModifier)var2.next();
                this.removeModifier(attributeModifier);
            }

        }
    }

    public double getValue() {
        if (this.dirty) {
            this.cachedValue = this.calculateValue();
            this.dirty = false;
        }

        return this.cachedValue;
    }

    private double calculateValue() {
        double d = this.getBaseValue();

        AttributeModifier attributeModifier;
        for(Iterator var3 = this.getAppliedModifiers(AttributeModifier.Operation.ADDITION).iterator(); var3.hasNext(); d += attributeModifier.getAmount()) {
            attributeModifier = (AttributeModifier)var3.next();
        }

        double e = d;

        Iterator var5;
        AttributeModifier attributeModifier3;
        for(var5 = this.getAppliedModifiers(AttributeModifier.Operation.MULTIPLY_BASE).iterator(); var5.hasNext(); e += d * attributeModifier3.getAmount()) {
            attributeModifier3 = (AttributeModifier)var5.next();
        }

        for(var5 = this.getAppliedModifiers(AttributeModifier.Operation.MULTIPLY_TOTAL).iterator(); var5.hasNext(); e *= 1.0 + attributeModifier3.getAmount()) {
            attributeModifier3 = (AttributeModifier)var5.next();
        }

        return this.attribute.sanitizeValue(e);
    }

    private Collection<AttributeModifier> getAppliedModifiers(AttributeModifier.Operation operation) {
        Set<AttributeModifier> set = Sets.newHashSet((Iterable)this.getModifiers(operation));

        for(Attribute attribute = this.attribute.getParentAttribute(); attribute != null; attribute = attribute.getParentAttribute()) {
            AttributeInstance attributeInstance = this.attributeMap.getInstance(attribute);
            if (attributeInstance != null) {
                set.addAll(attributeInstance.getModifiers(operation));
            }
        }

        return set;
    }
}

