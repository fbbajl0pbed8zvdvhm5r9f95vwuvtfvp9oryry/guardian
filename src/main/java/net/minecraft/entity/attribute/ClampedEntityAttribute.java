package net.minecraft.entity.attribute;

import net.minecraft.util.math.MathHelper;

public class ClampedEntityAttribute extends AbstractEntityAttribute {
    private final double minValue;
    private final double maxValue;
    private String name;

    public ClampedEntityAttribute(EntityAttribute var1, String var2, double var3, double var5, double var7) {
        super(var1, var2, var3);
        this.minValue = var5;
        this.maxValue = var7;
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

    public ClampedEntityAttribute setName(String var1) {
        this.name = var1;
        return this;
    }

    public String getName() {
        return this.name;
    }

    @Override
    public double clamp(double var1) {
        return MathHelper.clamp(var1, this.minValue, this.maxValue);
    }
}

