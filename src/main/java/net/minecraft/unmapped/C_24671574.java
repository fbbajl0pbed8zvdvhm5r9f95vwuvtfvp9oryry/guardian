package net.minecraft.unmapped;

import java.util.Optional;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtEnd;
import net.minecraft.nbt.NbtFloat;
import net.minecraft.nbt.NbtNumber;

public final class C_24671574 extends C_87730211.C_70949897<Float> {
    @Override
    public C_16692459<NbtElement, Optional<Float>> m_84768565(NbtElement nbtElement) {
        return nbtElement instanceof NbtNumber
            ? C_16692459.m_80240729(new NbtEnd(), Optional.of(((NbtNumber)nbtElement).getFloat()))
            : C_16692459.m_80240729(nbtElement, Optional.empty());
    }

    public NbtElement m_49721782(NbtElement nbtElement, Float float_) {
        return new NbtFloat(float_);
    }

    @Override
    public String toString() {
        return "Float";
    }
}

