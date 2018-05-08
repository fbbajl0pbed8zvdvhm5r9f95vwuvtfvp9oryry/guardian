package net.minecraft.unmapped;

import java.util.Optional;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtEnd;

public final class C_8153027 extends C_1104079.C_7194046<NbtEnd> {
    @Override
    public C_3327223<NbtElement, Optional<NbtEnd>> m_8207017(NbtElement nbtElement) {
        return C_3327223.m_4516495(nbtElement, Optional.of(new NbtEnd()));
    }

    public NbtElement m_7349089(NbtElement nbtElement, NbtEnd nbtEnd) {
        return nbtElement;
    }

    @Override
    public String toString() {
        return "NilDrop";
    }

    @Override
    public Optional<NbtEnd> m_3233261() {
        return Optional.of(new NbtEnd());
    }
}

