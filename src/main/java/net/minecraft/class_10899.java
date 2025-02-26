package net.minecraft;

import net.minecraft.nbt.AbstractNbtNumber;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtString;

public sealed interface class_10899 extends NbtElement permits AbstractNbtNumber, NbtString {
    @Override
    default NbtElement copy() {
        return this;
    }
}

