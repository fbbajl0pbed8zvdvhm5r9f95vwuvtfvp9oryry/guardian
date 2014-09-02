package net.minecraft.entity.attribute;

public abstract class AbstractEntityAttribute implements EntityAttribute {
    private final EntityAttribute field_11926;
    private final String id;
    private final double defaultValue;
    private boolean tracked;

    protected AbstractEntityAttribute(EntityAttribute var1, String var2, double var3) {
        this.field_11926 = var1;
        this.id = var2;
        this.defaultValue = var3;
        if (var2 == null) {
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
    public EntityAttribute getParent() {
        return this.field_11926;
    }

    @Override
    public int hashCode() {
        return this.id.hashCode();
    }

    @Override
    public boolean equals(Object var1) {
        return var1 instanceof EntityAttribute && this.id.equals(((EntityAttribute)var1).getId());
    }
}

