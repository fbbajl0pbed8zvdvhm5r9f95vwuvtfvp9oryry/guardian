package net.minecraft.entity.data;

public class DataAttribute<T> {
    private final int id;
    private final DataSerializer<T> serializer;

    public DataAttribute(int i, DataSerializer<T> dataSerializer) {
        this.id = i;
        this.serializer = dataSerializer;
    }

    public int getId() {
        return this.id;
    }

    public DataSerializer<T> getSerializer() {
        return this.serializer;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (object != null && this.getClass() == object.getClass()) {
            DataAttribute<?> dataAttribute = (DataAttribute<?>)object;
            return this.id == dataAttribute.id;
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return this.id;
    }

    @Override
    public String toString() {
        return "<entity data: " + this.id + ">";
    }
}

