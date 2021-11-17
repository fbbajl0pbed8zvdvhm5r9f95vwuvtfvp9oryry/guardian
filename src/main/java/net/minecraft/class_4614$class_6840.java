package net.minecraft;

import java.io.DataInput;
import java.io.IOException;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtType;

public interface class_4614$class_6840<T extends NbtElement> extends NbtType<T> {
    @Override
    default void method_39854(DataInput dataInput, int i) throws IOException {
        for (int j = 0; j < i; j++) {
            this.method_39851(dataInput);
        }
    }
}

