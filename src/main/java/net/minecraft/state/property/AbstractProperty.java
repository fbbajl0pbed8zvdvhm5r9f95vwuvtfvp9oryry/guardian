package net.minecraft.state.property;

import com.google.common.base.MoreObjects;

public abstract class AbstractProperty<T extends Comparable<T>> implements Property<T> {
    private final Class<T> type;
    private final String name;
    private Integer hashCode;

    protected AbstractProperty(String string, Class<T> class_) {
        this.type = class_;
        this.name = string;
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public Class<T> getType() {
        return this.type;
    }

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this).add("name", this.name).add("clazz", this.type).add("values", this.values()).toString();
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof AbstractProperty)) {
            return false;
        }

        AbstractProperty<?> abstractProperty = (AbstractProperty<?>)object;
        return this.type.equals(abstractProperty.type) && this.name.equals(abstractProperty.name);
    }

    @Override
    public final int hashCode() {
        if (this.hashCode == null) {
            this.hashCode = this.generateHashCode();
        }

        return this.hashCode;
    }

    public int generateHashCode() {
        return 31 * this.type.hashCode() + this.name.hashCode();
    }
}

