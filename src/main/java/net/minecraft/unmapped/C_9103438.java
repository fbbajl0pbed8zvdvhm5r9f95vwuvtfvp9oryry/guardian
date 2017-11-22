package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFixer;
import net.minecraft.util.datafix.References;
import net.minecraft.util.datafix.fixes.EntityNbtKeyFix;

public class C_9103438 extends EntityNbtKeyFix {
    private final String[] f_9763610;

    public C_9103438(Class<?> class_, String... strings) {
        super(class_);
        this.f_9763610 = strings;
    }

    @Override
    NbtCompound runFix(DataFixer dataFixer, NbtCompound nbtCompound, int i) {
        for (String string : this.f_9763610) {
            if (nbtCompound.contains(string, 10)) {
                nbtCompound.put(string, dataFixer.run(References.f_0671132, nbtCompound.getCompound(string), i));
            }
        }

        return nbtCompound;
    }
}

