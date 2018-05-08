package net.minecraft.unmapped;

import java.util.Optional;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtEnd;
import net.minecraft.nbt.NbtLong;
import net.minecraft.nbt.NbtNumber;

public final class C_93879908 extends C_87730211.C_70949897<Long> {
    @Override
    public C_16692459<NbtElement, Optional<Long>> m_84768565(NbtElement nbtElement) {
        return nbtElement instanceof NbtNumber
            ? C_16692459.m_80240729(new NbtEnd(), Optional.of(((NbtNumber)nbtElement).getLong()))
            : C_16692459.m_80240729(nbtElement, Optional.empty());
    }

    public NbtElement m_17713517(NbtElement nbtElement, Long long_) {
        return new NbtLong(long_);
    }

    @Override
    public String toString() {
        return "Long";
    }
}

