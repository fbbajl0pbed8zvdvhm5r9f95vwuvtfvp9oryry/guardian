package net.minecraft.unmapped;

import java.util.Optional;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtEnd;
import net.minecraft.nbt.NbtNumber;
import net.minecraft.nbt.NbtShort;

public final class C_4157781 extends C_1104079.C_7194046<Short> {
    @Override
    public C_3327223<NbtElement, Optional<Short>> m_8207017(NbtElement nbtElement) {
        return nbtElement instanceof NbtNumber
            ? C_3327223.m_4516495(new NbtEnd(), Optional.of(((NbtNumber)nbtElement).getShort()))
            : C_3327223.m_4516495(nbtElement, Optional.empty());
    }

    public NbtElement m_7349089(NbtElement nbtElement, Short short_) {
        return new NbtShort(short_);
    }

    @Override
    public String toString() {
        return "Short";
    }
}

