package net.minecraft.unmapped;

import java.util.Optional;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtEnd;
import net.minecraft.nbt.NbtFloat;
import net.minecraft.nbt.NbtNumber;

public final class C_1877680 extends C_1104079.C_7194046<Float> {
    @Override
    public C_3327223<NbtElement, Optional<Float>> m_8207017(NbtElement nbtElement) {
        return nbtElement instanceof NbtNumber
            ? C_3327223.m_4516495(new NbtEnd(), Optional.of(((NbtNumber)nbtElement).getFloat()))
            : C_3327223.m_4516495(nbtElement, Optional.empty());
    }

    public NbtElement m_7349089(NbtElement nbtElement, Float float_) {
        return new NbtFloat(float_);
    }

    @Override
    public String toString() {
        return "Float";
    }
}

