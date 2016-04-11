package net.minecraft.entity.living.attribute;

import javax.annotation.Nullable;

public abstract class BaseEntityAttribute implements EntityAttribute {
    private final EntityAttribute parent;
    private final String name;
    private final double defaultValue;
    private boolean trackable;

    protected BaseEntityAttribute(@Nullable EntityAttribute entityAttribute, String string, double d) {
        this.parent = entityAttribute;
        this.name = string;
        this.defaultValue = d;
        if (string == null) {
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

    public BaseEntityAttribute setTrackable(boolean bl) {
        this.trackable = bl;
        return this;
    }

    @Nullable
    @Override
    public EntityAttribute getParent() {
        return this.parent;
    }

    @Override
    public int hashCode() {
        return this.name.hashCode();
    }

    @Override
    public boolean equals(Object object) {
        return object instanceof EntityAttribute && this.name.equals(((EntityAttribute)object).getName());
    }
}

