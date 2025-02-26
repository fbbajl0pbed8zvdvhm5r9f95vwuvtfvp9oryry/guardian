package net.minecraft;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;

class class_6844$class_10910 implements class_6844$class_10911 {
    private final NbtCompound field_58031 = new NbtCompound();
    private String field_58032 = "";

    @Override
    public void method_68665(String string) {
        this.field_58032 = string;
    }

    @Override
    public void method_68666(NbtElement nbtElement) {
        this.field_58031.put(this.field_58032, nbtElement);
    }

    @Override
    public NbtElement method_68664() {
        return this.field_58031;
    }
}

