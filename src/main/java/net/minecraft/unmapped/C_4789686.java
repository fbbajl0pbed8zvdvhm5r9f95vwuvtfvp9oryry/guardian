package net.minecraft.unmapped;

import java.util.Optional;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtEnd;
import net.minecraft.nbt.NbtInt;
import net.minecraft.nbt.NbtNumber;

public final class C_4789686 extends C_1104079.C_7194046<Boolean> {
    @Override
    public C_3327223<NbtElement, Optional<Boolean>> m_8207017(NbtElement nbtElement) {
        return nbtElement instanceof NbtNumber
            ? C_3327223.m_4516495(new NbtEnd(), Optional.of(((NbtNumber)nbtElement).getInt() != 0))
            : C_3327223.m_4516495(nbtElement, Optional.empty());
    }

    public NbtElement m_7349089(NbtElement nbtElement, Boolean boolean_) {
        return new NbtInt(boolean_ ? 1 : 0);
    }

    @Override
    public String toString() {
        return "Bool";
    }
}

