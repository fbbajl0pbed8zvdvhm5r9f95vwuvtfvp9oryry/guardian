package net.minecraft.entity.living.attribute;

public class ReadOnlyEntityAttributeContainer extends AbstractEntityAttributeContainer {
    public ReadOnlyEntityAttributeInstance get(EntityAttribute var1) {
        return (ReadOnlyEntityAttributeInstance)super.get(var1);
    }

    public ReadOnlyEntityAttributeInstance get(String var1) {
        return (ReadOnlyEntityAttributeInstance)super.get(var1);
    }

    public ReadOnlyEntityAttributeInstance register(EntityAttribute var1) {
        if (this.byName.containsKey(var1.getName())) {
            throw new IllegalArgumentException("Attribute is already registered!");
        }

        ReadOnlyEntityAttributeInstance var2 = new ReadOnlyEntityAttributeInstance(var1);
        this.byName.put(var1.getName(), var2);
        this.byType.put(var1, var2);
        return var2;
    }
}

