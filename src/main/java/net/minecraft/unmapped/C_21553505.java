package net.minecraft.unmapped;

import java.util.Optional;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtEnd;

public final class C_21553505 extends C_87730211.C_70949897<NbtCompound> {
    @Override
    public C_16692459<NbtElement, Optional<NbtCompound>> m_84768565(NbtElement nbtElement) {
        if (nbtElement instanceof NbtCompound) {
            NbtCompound nbtCompound = (NbtCompound)nbtElement;
            return C_16692459.m_80240729(new NbtEnd(), Optional.of(nbtCompound));
        } else {
            return nbtElement instanceof NbtEnd
                ? C_16692459.m_80240729(new NbtEnd(), Optional.of(new NbtCompound()))
                : C_16692459.m_80240729(nbtElement, Optional.empty());
        }
    }

    public NbtElement m_19638780(NbtElement nbtElement, NbtCompound nbtCompound) {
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
    public Optional<NbtCompound> m_96014641() {
        return Optional.of(new NbtCompound());
    }
}

