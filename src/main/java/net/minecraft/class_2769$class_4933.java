package net.minecraft;

import net.minecraft.state.property.Property;

public final class class_2769$class_4933<T extends Comparable<T>> {
    private final Property<T> field_22879;
    private final T field_22880;

    private class_2769$class_4933(Property<T> property, T comparable) {
        if (!property.getValues().contains(comparable)) {
            throw new IllegalArgumentException("Value " + comparable + " does not belong to property " + property);
        }

        this.field_22879 = property;
        this.field_22880 = comparable;
    }

    public Property<T> method_25815() {
        return this.field_22879;
    }

    public T method_30045() {
        return this.field_22880;
    }

    @Override
    public String toString() {
        return this.field_22879.getName() + "=" + this.field_22879.name(this.field_22880);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof class_2769$class_4933)) {
            return false;
        }

        class_2769$class_4933<?> lvt2 = (class_2769$class_4933<?>)object;
        return this.field_22879 == lvt2.field_22879 && this.field_22880.equals(lvt2.field_22880);
    }

    @Override
    public int hashCode() {
        int i = this.field_22879.hashCode();
        return 31 * i + this.field_22880.hashCode();
    }
}

