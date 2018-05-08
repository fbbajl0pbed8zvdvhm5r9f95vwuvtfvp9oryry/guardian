package net.minecraft.unmapped;

import java.util.Optional;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtEnd;

public final class C_6000805 extends C_1104079.C_7194046<NbtCompound> {
    @Override
    public C_3327223<NbtElement, Optional<NbtCompound>> m_8207017(NbtElement nbtElement) {
        if (nbtElement instanceof NbtCompound) {
            NbtCompound nbtCompound = (NbtCompound)nbtElement;
            return C_3327223.m_4516495(new NbtEnd(), Optional.of(nbtCompound));
        } else {
            return nbtElement instanceof NbtEnd
                ? C_3327223.m_4516495(new NbtEnd(), Optional.of(new NbtCompound()))
                : C_3327223.m_4516495(nbtElement, Optional.empty());
        }
    }

    public NbtElement m_7349089(NbtElement nbtElement, NbtCompound nbtCompound) {
        if (!(nbtElement instanceof NbtCompound)) {
            return nbtCompound;
        }

        NbtCompound nbtCompound2 = (NbtCompound)nbtElement;

        for (String string : nbtCompound.getKeys()) {
            nbtCompound2.put(string, nbtCompound.get(string));
        }

        return nbtCompound2;
    }

    @Override
    public String toString() {
        return "NilSave";
    }

    @Override
    public Optional<NbtCompound> m_3233261() {
        return Optional.of(new NbtCompound());
    }
}

