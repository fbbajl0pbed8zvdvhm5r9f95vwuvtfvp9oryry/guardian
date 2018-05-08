package net.minecraft.unmapped;

import java.util.Optional;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtEnd;
import net.minecraft.nbt.NbtNumber;
import net.minecraft.nbt.NbtShort;

public final class C_68070533 extends C_87730211.C_70949897<Short> {
    @Override
    public C_16692459<NbtElement, Optional<Short>> m_84768565(NbtElement nbtElement) {
        return nbtElement instanceof NbtNumber
            ? C_16692459.m_80240729(new NbtEnd(), Optional.of(((NbtNumber)nbtElement).getShort()))
            : C_16692459.m_80240729(nbtElement, Optional.empty());
    }

    public NbtElement m_79960236(NbtElement nbtElement, Short short_) {
        return new NbtShort(short_);
    }

    @Override
    public String toString() {
        return "Short";
    }
}

