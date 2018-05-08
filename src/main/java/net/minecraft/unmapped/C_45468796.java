package net.minecraft.unmapped;

import java.util.Optional;
import net.minecraft.nbt.NbtDouble;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtEnd;
import net.minecraft.nbt.NbtNumber;

public final class C_45468796 extends C_87730211.C_70949897<Double> {
    @Override
    public C_16692459<NbtElement, Optional<Double>> m_84768565(NbtElement nbtElement) {
        return nbtElement instanceof NbtNumber
            ? C_16692459.m_80240729(new NbtEnd(), Optional.of(((NbtNumber)nbtElement).getDouble()))
            : C_16692459.m_80240729(nbtElement, Optional.empty());
    }

    public NbtElement m_62058592(NbtElement nbtElement, Double double_) {
        return new NbtDouble(double_);
    }

    @Override
    public String toString() {
        return "Double";
    }
}

