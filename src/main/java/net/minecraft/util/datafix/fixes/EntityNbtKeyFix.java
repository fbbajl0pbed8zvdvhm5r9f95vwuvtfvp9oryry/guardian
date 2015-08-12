package net.minecraft.util.datafix.fixes;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFixer;
import net.minecraft.util.datafix.Schema;

public abstract class EntityNbtKeyFix implements Schema {
    private final String entityId;
    private final String f_67127939;

    public EntityNbtKeyFix(String string, String string2) {
        this.entityId = string;
        this.f_67127939 = string2;
    }

    @Override
    public NbtCompound run(DataFixer dataFixer, NbtCompound nbtCompound, int i) {
        if (nbtCompound.getString(this.entityId).equals(this.f_67127939)) {
            nbtCompound = this.runFix(dataFixer, nbtCompound, i);
        }

        return nbtCompound;
    }

    abstract NbtCompound runFix(DataFixer dataFixer, NbtCompound nbtCompound, int i);
}

