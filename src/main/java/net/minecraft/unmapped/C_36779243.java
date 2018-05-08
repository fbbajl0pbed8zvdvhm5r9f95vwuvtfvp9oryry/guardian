package net.minecraft.unmapped;

import java.util.Optional;
import net.minecraft.nbt.NbtByte;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtEnd;
import net.minecraft.nbt.NbtNumber;

public final class C_36779243 extends C_87730211.C_70949897<Byte> {
    @Override
    public C_16692459<NbtElement, Optional<Byte>> m_84768565(NbtElement nbtElement) {
        return nbtElement instanceof NbtNumber
            ? C_16692459.m_80240729(new NbtEnd(), Optional.of(((NbtNumber)nbtElement).getByte()))
            : C_16692459.m_80240729(nbtElement, Optional.empty());
    }

    public NbtElement m_76160180(NbtElement nbtElement, Byte byte_) {
        return new NbtByte(byte_);
    }

    @Override
    public String toString() {
        return "Byte";
    }
}

