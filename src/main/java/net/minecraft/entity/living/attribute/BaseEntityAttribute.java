package net.minecraft.entity.living.attribute;

public abstract class BaseEntityAttribute implements EntityAttribute {
    private final String name;
    private final double defaultValue;
    private boolean trackable = false;

    protected BaseEntityAttribute(String var1, double var2) {
        this.name = var1;
        this.defaultValue = var2;
        if (var1 == null) {
            throw new IllegalArgumentException("Name cannot be null!");
        }
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public double getDefault() {
        return this.defaultValue;
    }

    @Override
    public boolean isTrackable() {
        return this.trackable;
    }

    public BaseEntityAttribute setTrackable(boolean var1) {
        this.trackable = var1;
        return this;
    }

    @Override
    public int hashCode() {
        return this.name.hashCode();
    }
}

