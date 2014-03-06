package net.minecraft.entity.living.attribute;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;
import java.util.Collection;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.util.LowercaseMap;

public abstract class AbstractEntityAttributeContainer {
    protected final Map byType = Maps.newHashMap();
    protected final Map byName = new LowercaseMap();
    protected final Multimap byParent = HashMultimap.create();

    public EntityAttributeInstance get(EntityAttribute var1) {
        return (EntityAttributeInstance)this.byType.get(var1);
    }

    public EntityAttributeInstance get(String var1) {
        return (EntityAttributeInstance)this.byName.get(var1);
    }

    public EntityAttributeInstance register(EntityAttribute var1) {
        if (this.byName.containsKey(var1.getName())) {
            throw new IllegalArgumentException("Attribute is already registered!");
        }

        EntityAttributeInstance var2 = this.newInstance(var1);
        this.byName.put(var1.getName(), var2);
        this.byType.put(var1, var2);

        for (EntityAttribute var3 = var1.getParent(); var3 != null; var3 = var3.getParent()) {
            this.byParent.put(var3, var1);
        }

        return var2;
    }

    protected abstract EntityAttributeInstance newInstance(EntityAttribute entityAttribute);

    public Collection getAll() {
        return this.byName.values();
    }

    public void track(EntityAttributeInstance var1) {
    }

    public void removeModifiers(Multimap var1) {
        for (Entry var3 : var1.entries()) {
            EntityAttributeInstance var4 = this.get((String)var3.getKey());
            if (var4 != null) {
                var4.removeModifier((AttributeModifier)var3.getValue());
            }
        }
    }

    public void addModifiers(Multimap var1) {
        for (Entry var3 : var1.entries()) {
            EntityAttributeInstance var4 = this.get((String)var3.getKey());
            if (var4 != null) {
                var4.removeModifier((AttributeModifier)var3.getValue());
                var4.addModifier((AttributeModifier)var3.getValue());
            }
        }
    }
}

