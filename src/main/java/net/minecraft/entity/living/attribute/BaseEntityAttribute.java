package net.minecraft.entity.living.attribute;

public abstract class BaseEntityAttribute implements EntityAttribute {
    private final EntityAttribute parent;
    private final String name;
    private final double defaultValue;
    private boolean trackable;

    protected BaseEntityAttribute(EntityAttribute var1, String var2, double var3) {
        this.parent = var1;
        this.name = var2;
        this.defaultValue = var3;
        if (var2 == null) {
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
    public EntityAttribute getParent() {
        return this.parent;
    }

    @Override
    public int hashCode() {
        return this.name.hashCode();
    }

    @Override
    public boolean equals(Object var1) {
        return var1 instanceof EntityAttribute && this.name.equals(((EntityAttribute)var1).getName());
    }
}

