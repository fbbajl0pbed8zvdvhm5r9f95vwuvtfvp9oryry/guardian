package net.minecraft.unmapped;

import java.util.Optional;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtEnd;
import net.minecraft.nbt.NbtInt;
import net.minecraft.nbt.NbtNumber;

public final class C_00972285 extends C_87730211.C_70949897<Boolean> {
    @Override
    public C_16692459<NbtElement, Optional<Boolean>> m_84768565(NbtElement nbtElement) {
        return nbtElement instanceof NbtNumber
            ? C_16692459.m_80240729(new NbtEnd(), Optional.of(((NbtNumber)nbtElement).getInt() != 0))
            : C_16692459.m_80240729(nbtElement, Optional.empty());
    }

    public NbtElement m_89240508(NbtElement nbtElement, Boolean boolean_) {
        return new NbtInt(boolean_ ? 1 : 0);
    }

    @Override
    public String toString() {
        return "Bool";
    }
}

