package net.minecraft.entity.attribute;

public abstract class AbstractEntityAttribute implements EntityAttribute {
    private final String id;
    private final double defaultValue;
    private boolean tracked;

    protected AbstractEntityAttribute(String var1, double var2) {
        this.id = var1;
        this.defaultValue = var2;
        if (var1 == null) {
            throw new IllegalArgumentException("Name cannot be null!");
        }
    }

    @Override
    public String getId() {
        return this.id;
    }

    @Override
    public double getDefaultValue() {
        return this.defaultValue;
    }

    @Override
    public boolean isTracked() {
        return this.tracked;
    }

    public AbstractEntityAttribute setTracked(boolean var1) {
        this.tracked = var1;
        return this;
    }

    @Override
    public int hashCode() {
        return this.id.hashCode();
    }
}

