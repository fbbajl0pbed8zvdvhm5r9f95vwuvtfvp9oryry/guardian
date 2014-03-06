package net.minecraft.entity.living.attribute;

public class RangedEntityAttribute extends BaseEntityAttribute {
    private final double min;
    private final double max;
    private String displayName;

    public RangedEntityAttribute(EntityAttribute var1, String var2, double var3, double var5, double var7) {
        super(var1, var2, var3);
        this.min = var5;
        this.max = var7;
        if (var5 > var7) {
            throw new IllegalArgumentException("Minimum value cannot be bigger than maximum value!");
        }

        if (var3 < var5) {
            throw new IllegalArgumentException("Default value cannot be lower than minimum value!");
        }

        if (var3 > var7) {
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

