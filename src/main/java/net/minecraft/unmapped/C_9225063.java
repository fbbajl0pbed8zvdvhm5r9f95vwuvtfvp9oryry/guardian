package net.minecraft.unmapped;

import java.util.Optional;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtEnd;
import net.minecraft.nbt.NbtInt;
import net.minecraft.nbt.NbtNumber;

public final class C_9225063 extends C_1104079.C_7194046<Integer> {
    @Override
    public C_3327223<NbtElement, Optional<Integer>> m_8207017(NbtElement nbtElement) {
        return nbtElement instanceof NbtNumber
            ? C_3327223.m_4516495(new NbtEnd(), Optional.of(((NbtNumber)nbtElement).getInt()))
            : C_3327223.m_4516495(nbtElement, Optional.empty());
    }

    public NbtElement m_7349089(NbtElement nbtElement, Integer integer) {
        return new NbtInt(integer);
    }

    @Override
    public String toString() {
        return "Int";
    }
}

