package net.minecraft.unmapped;

import java.util.Optional;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtEnd;
import net.minecraft.nbt.NbtString;

public final class C_40883618 extends C_87730211.C_70949897<String> {
    @Override
    public C_16692459<NbtElement, Optional<String>> m_84768565(NbtElement nbtElement) {
        return nbtElement instanceof NbtString
            ? C_16692459.m_80240729(new NbtEnd(), Optional.of(nbtElement.asString()))
            : C_16692459.m_80240729(nbtElement, Optional.empty());
    }

    public NbtElement m_90906052(NbtElement nbtElement, String string) {
        return new NbtString(string);
    }

    @Override
    public String toString() {
        return "String";
    }
}

