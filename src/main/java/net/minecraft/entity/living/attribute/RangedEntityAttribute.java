package net.minecraft.entity.living.attribute;

import javax.annotation.Nullable;
import net.minecraft.util.math.MathHelper;

public class RangedEntityAttribute extends BaseEntityAttribute {
    private final double min;
    private final double max;
    private String displayName;

    public RangedEntityAttribute(@Nullable EntityAttribute entityAttribute, String string, double d, double e, double f) {
        super(entityAttribute, string, d);
        this.min = e;
        this.max = f;
        if (e > f) {
            throw new IllegalArgumentException("Minimum value cannot be bigger than maximum value!");
        }

        if (d < e) {
            throw new IllegalArgumentException("Default value cannot be lower than minimum value!");
        }

        if (d > f) {
            throw new IllegalArgumentException("Default value cannot be bigger than maximum value!");
        }
    }

    public RangedEntityAttribute setDisplayName(String string) {
        this.displayName = string;
        return this;
    }

    public String getDisplayName() {
        return this.displayName;
    }

    @Override
    public double clamp(double d) {
        return MathHelper.clamp(d, this.min, this.max);
    }
}

