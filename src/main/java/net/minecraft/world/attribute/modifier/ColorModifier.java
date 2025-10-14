package net.minecraft.world.attribute.modifier;

import com.mojang.serialization.Codec;
import net.minecraft.util.ARGB;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.attribute.EnvironmentAttribute;

public interface ColorModifier<Argument> extends AttributeModifier<Integer, Argument> {
    ColorModifier<Integer> ALPHA_BLEND = new ColorModifier<Integer>() {
        public Integer apply(Integer integer, Integer integer2) {
            float f = ARGB.alphaFloat(integer2);
            if (f == 0.0F) {
                return integer;
            } else {
                return f == 1.0F ? integer2 : ARGB.srgbLerp(f, integer, integer2);
            }
        }

        @Override
        public Codec<Integer> argumentCodec(EnvironmentAttribute<Integer> environmentAttribute) {
            return ExtraCodecs.STRING_ARGB_COLOR;
        }
    };
    ColorModifier<Integer> ADD = ARGB::addRgb;
    ColorModifier<Integer> SUBTRACT = ARGB::subtractRgb;
    ColorModifier<Integer> MULTIPLY = ARGB::multiply;

    @FunctionalInterface
    interface RgbModifier extends ColorModifier<Integer> {
        @Override
        default Codec<Integer> argumentCodec(EnvironmentAttribute<Integer> environmentAttribute) {
            return ExtraCodecs.STRING_RGB_COLOR;
        }
    }
}

