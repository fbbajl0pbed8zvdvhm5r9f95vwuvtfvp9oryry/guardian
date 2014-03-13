package net.minecraft.block.state.property;

import com.google.common.base.Objects;

public abstract class AbstractProperty implements Property {
    private final Class type;
    private final String name;

    protected AbstractProperty(String var1, Class var2) {
        this.type = var2;
        this.name = var1;
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public Class getType() {
        return this.type;
    }

    @Override
    public String toString() {
        return Objects.toStringHelper(this).add("name", this.name).add("clazz", this.type).add("values", this.values()).toString();
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        } else if (var1 != null && this.getClass() == var1.getClass()) {
            AbstractProperty var2 = (AbstractProperty)var1;
            return this.type.equals(var2.type) && this.name.equals(var2.name);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return 31 * this.type.hashCode() + this.name.hashCode();
    }
}

