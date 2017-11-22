package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFixer;
import net.minecraft.util.datafix.References;
import net.minecraft.util.datafix.fixes.EntityNbtKeyFix;

public class C_70811337 extends EntityNbtKeyFix {
    private final String[] f_70569349;

    public C_70811337(Class<?> class_, String... strings) {
        super(class_);
        this.f_70569349 = strings;
    }

    @Override
    NbtCompound runFix(DataFixer dataFixer, NbtCompound nbtCompound, int i) {
        for (String string : this.f_70569349) {
            if (nbtCompound.contains(string, 10)) {
                nbtCompound.put(string, dataFixer.run(References.BLOCK_STATE, nbtCompound.getCompound(string), i));
            }
        }

        return nbtCompound;
    }
}

