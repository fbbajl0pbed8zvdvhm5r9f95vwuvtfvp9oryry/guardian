package net.minecraft.entity.living.attribute;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.util.LowercaseMap;

public class AbstractEntityAttributeContainer {
    private final Map byType = new HashMap();
    private final Map byName = new LowercaseMap();

    public ModifiableEntityAttributeInstance get(EntityAttribute var1) {
        return (ModifiableEntityAttributeInstance)this.byType.get(var1);
    }

    public ModifiableEntityAttributeInstance get(String var1) {
        return (ModifiableEntityAttributeInstance)this.byName.get(var1);
    }

    public ModifiableEntityAttributeInstance register(EntityAttribute var1) {
        if (this.byName.containsKey(var1.getName())) {
            throw new IllegalArgumentException("Attribute is already registered!");
        }

        ModifiableEntityAttributeInstance var2 = new ModifiableEntityAttributeInstance(var1);
        this.byName.put(var1.getName(), var2);
        this.byType.put(var1, var2);
        return var2;
    }

    public Collection getAll() {
        return this.byName.values();
    }
}

