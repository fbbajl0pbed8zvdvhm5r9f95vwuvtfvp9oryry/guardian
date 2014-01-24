package net.minecraft.entity.living.attribute;

import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;
import java.util.Collection;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.util.LowercaseMap;

public abstract class AbstractEntityAttributeContainer {
    protected final Map byType = Maps.newHashMap();
    protected final Map byName = new LowercaseMap();

    public EntityAttributeInstance get(EntityAttribute var1) {
        return (EntityAttributeInstance)this.byType.get(var1);
    }

    public EntityAttributeInstance get(String var1) {
        return (EntityAttributeInstance)this.byName.get(var1);
    }

    public abstract EntityAttributeInstance register(EntityAttribute entityAttribute);

    public Collection getAll() {
        return this.byName.values();
    }

    public void track(ModifiableEntityAttributeInstance var1) {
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

