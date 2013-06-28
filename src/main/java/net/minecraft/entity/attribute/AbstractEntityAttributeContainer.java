package net.minecraft.entity.attribute;

import com.google.common.collect.Multimap;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.util.collection.LowercaseMap;

public abstract class AbstractEntityAttributeContainer {
    protected final Map instancesByKey = new HashMap();
    protected final Map instancesById = new LowercaseMap();

    public EntityAttributeInstance get(EntityAttribute var1) {
        return (EntityAttributeInstance)this.instancesByKey.get(var1);
    }

    public EntityAttributeInstance get(String var1) {
        return (EntityAttributeInstance)this.instancesById.get(var1);
    }

    public abstract EntityAttributeInstance register(EntityAttribute attribute);

    public Collection values() {
        return this.instancesById.values();
    }

    public void method_6208(EntityAttributeInstanceImpl var1) {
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

