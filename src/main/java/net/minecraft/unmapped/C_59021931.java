package net.minecraft.unmapped;

import java.util.Optional;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtEnd;
import net.minecraft.nbt.NbtInt;
import net.minecraft.nbt.NbtNumber;

public final class C_59021931 extends C_87730211.C_70949897<Integer> {
    @Override
    public C_16692459<NbtElement, Optional<Integer>> m_84768565(NbtElement nbtElement) {
        return nbtElement instanceof NbtNumber
            ? C_16692459.m_80240729(new NbtEnd(), Optional.of(((NbtNumber)nbtElement).getInt()))
            : C_16692459.m_80240729(nbtElement, Optional.empty());
    }

    public NbtElement m_25434979(NbtElement nbtElement, Integer integer) {
        return new NbtInt(integer);
    }

    @Override
    public String toString() {
        return "Int";
    }
}

