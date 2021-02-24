package net.minecraft;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import java.util.Random;
import java.util.function.Function;

public class class_5865 extends class_5863 {
    public static final Codec<class_5865> field_29012 = RecordCodecBuilder.<class_5865>create(
            instance -> instance.group(
                    Codec.FLOAT.fieldOf("min").forGetter(lvt0 -> lvt0.field_29013),
                    Codec.FLOAT.fieldOf("max").forGetter(lvt0 -> lvt0.field_29014),
                    Codec.FLOAT.fieldOf("plateau").forGetter(lvt0 -> lvt0.field_29015)
                )
                .apply(instance, class_5865::new)
        )
        .comapFlatMap(
            lvt0 -> {
                if (lvt0.field_29014 < lvt0.field_29013) {
                    return DataResult.error("Max must be larger than min: [" + lvt0.field_29013 + ", " + lvt0.field_29014 + "]");
                } else {
                    return lvt0.field_29015 > lvt0.field_29014 - lvt0.field_29013
                        ? DataResult.error("Plateau can at most be the full span: [" + lvt0.field_29013 + ", " + lvt0.field_29014 + "]")
                        : DataResult.success((class_5865)lvt0);
                }
            },
            Function.identity()
        );
    private float field_29013;
    private float field_29014;
    private float field_29015;

    public static class_5865 method_33926(float f, float g, float h) {
        return new class_5865(f, g, h);
    }

    private class_5865(float f, float g, float h) {
        this.field_29013 = f;
        this.field_29014 = g;
        this.field_29015 = h;
    }

    @Override
    public float method_33920(Random random) {
        float f = this.field_29014 - this.field_29013;
        float g = (f - this.field_29015) / 2.0F;
        float h = f - g;
        return this.field_29013 + random.nextFloat() * h + random.nextFloat() * g;
    }

    @Override
    public float method_33915() {
        return this.field_29013;
    }

    @Override
    public float method_33921() {
        return this.field_29014;
    }

    @Override
    public class_5864<?> method_33923() {
        return class_5864.field_29011;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (object != null && this.getClass() == object.getClass()) {
            class_5865 lvt2 = (class_5865)object;
            return this.field_29013 == lvt2.field_29013 && this.field_29014 == lvt2.field_29014 && this.field_29015 == lvt2.field_29015;
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.field_29013, this.field_29014, this.field_29015);
    }

    @Override
    public String toString() {
        return "trapezoid(" + this.field_29015 + ") in [" + this.field_29013 + '-' + this.field_29014 + ']';
    }
}

