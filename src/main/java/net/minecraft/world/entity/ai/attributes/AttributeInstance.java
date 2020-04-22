package net.minecraft.world.entity.ai.attributes;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.ObjectArraySet;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;

public class AttributeInstance {
    private final Attribute attribute;
    private final Map<AttributeModifier.Operation, Set<AttributeModifier>> modifiersByOperation = Maps.newEnumMap(AttributeModifier.Operation.class);
    private final Map<UUID, AttributeModifier> modifierById = new Object2ObjectArrayMap();
    private final Set<AttributeModifier> permanentModifiers = new ObjectArraySet();
    private double baseValue;
    private boolean dirty = true;
    private double cachedValue;
    private final Consumer<AttributeInstance> onDirty;

    public AttributeInstance(Attribute attribute, Consumer<AttributeInstance> consumer) {
        this.attribute = attribute;
        this.onDirty = consumer;
        this.baseValue = attribute.getDefaultValue();
    }

    public Attribute getAttribute() {
        return this.attribute;
    }

    public double getBaseValue() {
        return this.baseValue;
    }

    public void setBaseValue(double d) {
        if (d != this.baseValue) {
            this.baseValue = d;
            this.setDirty();
        }
    }

    public Set<AttributeModifier> getModifiers(AttributeModifier.Operation operation) {
        return (Set)this.modifiersByOperation.computeIfAbsent(operation, (operationx) -> {
            return Sets.newHashSet();
        });
    }

    public Set<AttributeModifier> getModifiers() {
        return ImmutableSet.copyOf(this.modifierById.values());
    }

    @Nullable
    public AttributeModifier getModifier(UUID uUID) {
        return (AttributeModifier)this.modifierById.get(uUID);
    }

    public boolean hasModifier(AttributeModifier attributeModifier) {
        return this.modifierById.get(attributeModifier.getId()) != null;
    }

    private void addModifier(AttributeModifier attributeModifier) {
        AttributeModifier attributeModifier2 = (AttributeModifier)this.modifierById.putIfAbsent(attributeModifier.getId(), attributeModifier);
        if (attributeModifier2 != null) {
            throw new IllegalArgumentException("Modifier is already applied on this attribute!");
        } else {
            this.getModifiers(attributeModifier.getOperation()).add(attributeModifier);
            this.setDirty();
        }
    }

    public void addTransientModifier(AttributeModifier attributeModifier) {
        this.addModifier(attributeModifier);
    }

    public void addPermanentModifier(AttributeModifier attributeModifier) {
        this.addModifier(attributeModifier);
        this.permanentModifiers.add(attributeModifier);
    }

    protected void setDirty() {
        this.dirty = true;
        this.onDirty.accept(this);
    }

    public void removeModifier(AttributeModifier attributeModifier) {
        this.getModifiers(attributeModifier.getOperation()).remove(attributeModifier);
        this.modifierById.remove(attributeModifier.getId());
        this.permanentModifiers.remove(attributeModifier);
        this.setDirty();
    }

    public void removeModifier(UUID uUID) {
        AttributeModifier attributeModifier = this.getModifier(uUID);
        if (attributeModifier != null) {
            this.removeModifier(attributeModifier);
        }

    }

    public boolean removePermanentModifier(UUID uUID) {
        AttributeModifier attributeModifier = this.getModifier(uUID);
        if (attributeModifier != null && this.permanentModifiers.contains(attributeModifier)) {
            this.removeModifier(attributeModifier);
            return true;
        } else {
            return false;
        }
    }

    @Environment(EnvType.CLIENT)
    public void removeModifiers() {
        Iterator var1 = this.getModifiers().iterator();

        while(var1.hasNext()) {
            AttributeModifier attributeModifier = (AttributeModifier)var1.next();
            this.removeModifier(attributeModifier);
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
        for(Iterator var3 = this.getModifiersOrEmpty(AttributeModifier.Operation.ADDITION).iterator(); var3.hasNext(); d += attributeModifier.getAmount()) {
            attributeModifier = (AttributeModifier)var3.next();
        }

        double e = d;

        Iterator var5;
        AttributeModifier attributeModifier3;
        for(var5 = this.getModifiersOrEmpty(AttributeModifier.Operation.MULTIPLY_BASE).iterator(); var5.hasNext(); e += d * attributeModifier3.getAmount()) {
            attributeModifier3 = (AttributeModifier)var5.next();
        }

        for(var5 = this.getModifiersOrEmpty(AttributeModifier.Operation.MULTIPLY_TOTAL).iterator(); var5.hasNext(); e *= 1.0 + attributeModifier3.getAmount()) {
            attributeModifier3 = (AttributeModifier)var5.next();
        }

        return this.attribute.sanitizeValue(e);
    }

    private Collection<AttributeModifier> getModifiersOrEmpty(AttributeModifier.Operation operation) {
        return (Collection)this.modifiersByOperation.getOrDefault(operation, Collections.emptySet());
    }

    public void replaceFrom(AttributeInstance attributeInstance) {
        this.baseValue = attributeInstance.baseValue;
        this.modifierById.clear();
        this.modifierById.putAll(attributeInstance.modifierById);
        this.permanentModifiers.clear();
        this.permanentModifiers.addAll(attributeInstance.permanentModifiers);
        this.modifiersByOperation.clear();
        attributeInstance.modifiersByOperation.forEach((operation, set) -> {
            this.getModifiers(operation).addAll(set);
        });
        this.setDirty();
    }

    public CompoundTag save() {
        CompoundTag compoundTag = new CompoundTag();
        compoundTag.putString("Name", Registry.ATTRIBUTES.getKey(this.attribute).toString());
        compoundTag.putDouble("Base", this.baseValue);
        if (!this.permanentModifiers.isEmpty()) {
            ListTag listTag = new ListTag();
            Iterator var3 = this.permanentModifiers.iterator();

            while(var3.hasNext()) {
                AttributeModifier attributeModifier = (AttributeModifier)var3.next();
                listTag.add(attributeModifier.save());
            }

            compoundTag.put("Modifiers", listTag);
        }

        return compoundTag;
    }

    public void load(CompoundTag compoundTag) {
        this.baseValue = compoundTag.getDouble("Base");
        if (compoundTag.contains("Modifiers", 9)) {
            ListTag listTag = compoundTag.getList("Modifiers", 10);

            for(int i = 0; i < listTag.size(); ++i) {
                AttributeModifier attributeModifier = AttributeModifier.load(listTag.getCompound(i));
                if (attributeModifier != null) {
                    this.modifierById.put(attributeModifier.getId(), attributeModifier);
                    this.getModifiers(attributeModifier.getOperation()).add(attributeModifier);
                    this.permanentModifiers.add(attributeModifier);
                }
            }
        }

        this.setDirty();
    }
}

