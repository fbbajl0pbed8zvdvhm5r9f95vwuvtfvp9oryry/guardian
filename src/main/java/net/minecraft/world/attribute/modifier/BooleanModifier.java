package net.minecraft.world.attribute.modifier;

import com.mojang.serialization.Codec;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.LerpFunction;

public enum BooleanModifier implements AttributeModifier<Boolean, Boolean> {
    AND,
    NAND,
    OR,
    NOR,
    XOR,
    XNOR;

    public Boolean apply(Boolean boolean_, Boolean boolean_2) {
        return switch (this) {
            case AND -> boolean_2 && boolean_;
            case NAND -> !boolean_2 || !boolean_;
            case OR -> boolean_2 || boolean_;
            case NOR -> !boolean_2 && !boolean_;
            case XOR -> boolean_2 ^ boolean_;
            case XNOR -> boolean_2 == boolean_;
        };
    }

    @Override
    public Codec<Boolean> argumentCodec(EnvironmentAttribute<Boolean> environmentAttribute) {
        return Codec.BOOL;
    }

    @Override
    public LerpFunction<Boolean> argumentKeyframeLerp(EnvironmentAttribute<Boolean> environmentAttribute) {
        return LerpFunction.ofConstant();
    }
}

