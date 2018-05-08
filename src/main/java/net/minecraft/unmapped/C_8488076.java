package net.minecraft.unmapped;

import java.util.Optional;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtEnd;
import net.minecraft.nbt.NbtString;

public final class C_8488076 extends C_1104079.C_7194046<String> {
    @Override
    public C_3327223<NbtElement, Optional<String>> m_8207017(NbtElement nbtElement) {
        return nbtElement instanceof NbtString
            ? C_3327223.m_4516495(new NbtEnd(), Optional.of(nbtElement.asString()))
            : C_3327223.m_4516495(nbtElement, Optional.empty());
    }

    public NbtElement m_7349089(NbtElement nbtElement, String string) {
        return new NbtString(string);
    }

    @Override
    public String toString() {
        return "String";
    }
}

