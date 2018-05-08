package net.minecraft.unmapped;

import java.util.Optional;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtEnd;

public final class C_81330223 extends C_87730211.C_70949897<NbtEnd> {
    @Override
    public C_16692459<NbtElement, Optional<NbtEnd>> m_84768565(NbtElement nbtElement) {
        return C_16692459.m_80240729(nbtElement, Optional.of(new NbtEnd()));
    }

    public NbtElement m_43168092(NbtElement nbtElement, NbtEnd nbtEnd) {
        return nbtElement;
    }

    @Override
    public String toString() {
        return "NilDrop";
    }

    @Override
    public Optional<NbtEnd> m_96014641() {
        return Optional.of(new NbtEnd());
    }
}

