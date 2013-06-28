package net.minecraft;

import net.minecraft.entity.attribute.AbstractEntityAttributeContainer;
import net.minecraft.entity.attribute.EntityAttribute;

public class class_5110 extends AbstractEntityAttributeContainer {
    public class_5111 get(EntityAttribute var1) {
        return (class_5111)super.get(var1);
    }

    public class_5111 get(String var1) {
        return (class_5111)super.get(var1);
    }

    public class_5111 register(EntityAttribute var1) {
        if (this.instancesById.containsKey(var1.getId())) {
            throw new IllegalArgumentException("Attribute is already registered!");
        }

        class_5111 var2 = new class_5111(var1);
        this.instancesById.put(var1.getId(), var2);
        this.instancesByKey.put(var1, var2);
        return var2;
    }
}

