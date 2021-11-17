package net.minecraft;

import java.io.DataInput;
import java.io.IOException;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtType;

public interface class_4614$class_6839<T extends NbtElement> extends NbtType<T> {
    @Override
    default void method_39851(DataInput dataInput) throws IOException {
        dataInput.skipBytes(this.method_39853());
    }

    @Override
    default void method_39854(DataInput dataInput, int i) throws IOException {
        dataInput.skipBytes(this.method_39853() * i);
    }

    int method_39853();
}

