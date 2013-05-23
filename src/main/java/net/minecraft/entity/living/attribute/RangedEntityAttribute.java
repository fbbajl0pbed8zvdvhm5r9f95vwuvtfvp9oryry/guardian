package net.minecraft.entity.living.attribute;

public class RangedEntityAttribute extends BaseEntityAttribute {
    private final double min;
    private final double max;
    private String displayName;

    public RangedEntityAttribute(String var1, double var2, double var4, double var6) {
        super(var1, var2);
        this.min = var4;
        this.max = var6;
        if (var4 > var6) {
            throw new IllegalArgumentException("Minimum value cannot be bigger than maximum value!");
        }

        if (var2 < var4) {
            throw new IllegalArgumentException("Default value cannot be lower than minimum value!");
        }

        if (var2 > var6) {
            throw new IllegalArgumentException("Default value cannot be bigger than maximum value!");
        }
    }

    public RangedEntityAttribute setDisplayName(String var1) {
        this.displayName = var1;
        return this;
    }

    public String getDisplayName() {
        return this.displayName;
    }

    @Override
    public double clamp(double var1) {
        if (var1 < this.min) {
            var1 = this.min;
        }

        if (var1 > this.max) {
            var1 = this.max;
        }

        return var1;
    }
}

