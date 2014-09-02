package net.minecraft.entity.attribute;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;
import java.util.Collection;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.util.collection.LowercaseMap;

public abstract class AbstractEntityAttributeContainer {
    protected final Map instancesByKey = Maps.newHashMap();
    protected final Map instancesById = new LowercaseMap();
    protected final Multimap attributeHierarchy = HashMultimap.create();

    public EntityAttributeInstance get(EntityAttribute var1) {
        return (EntityAttributeInstance)this.instancesByKey.get(var1);
    }

    public EntityAttributeInstance get(String var1) {
        return (EntityAttributeInstance)this.instancesById.get(var1);
    }

    public EntityAttributeInstance register(EntityAttribute var1) {
        if (this.instancesById.containsKey(var1.getId())) {
            throw new IllegalArgumentException("Attribute is already registered!");
        }

        EntityAttributeInstance var2 = this.createInstance(var1);
        this.instancesById.put(var1.getId(), var2);
        this.instancesByKey.put(var1, var2);

        for (EntityAttribute var3 = var1.getParent(); var3 != null; var3 = var3.getParent()) {
            this.attributeHierarchy.put(var3, var1);
        }

        return var2;
    }

    protected abstract EntityAttributeInstance createInstance(EntityAttribute attribute);

    public Collection values() {
        return this.instancesById.values();
    }

    public void add(EntityAttributeInstance var1) {
    }

    public void removeAll(Multimap var1) {
        for (Entry var3 : var1.entries()) {
            EntityAttributeInstance var4 = this.get((String)var3.getKey());
            if (var4 != null) {
                var4.method_6193((AttributeModifier)var3.getValue());
            }
        }
    }

    public void replaceAll(Multimap var1) {
        for (Entry var3 : var1.entries()) {
            EntityAttributeInstance var4 = this.get((String)var3.getKey());
            if (var4 != null) {
                var4.method_6193((AttributeModifier)var3.getValue());
                var4.addModifier((AttributeModifier)var3.getValue());
            }
        }
    }
}

