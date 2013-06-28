package net.minecraft.entity.attribute;

public class ClampedEntityAttribute extends AbstractEntityAttribute {
    private final double minValue;
    private final double maxValue;
    private String name;

    public ClampedEntityAttribute(String var1, double var2, double var4, double var6) {
        super(var1, var2);
        this.minValue = var4;
        this.maxValue = var6;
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

    public ClampedEntityAttribute setName(String var1) {
        this.name = var1;
        return this;
    }

    public String getName() {
        return this.name;
    }

    @Override
    public double clamp(double var1) {
        if (var1 < this.minValue) {
            var1 = this.minValue;
        }

        if (var1 > this.maxValue) {
            var1 = this.maxValue;
        }

        return var1;
    }
}

