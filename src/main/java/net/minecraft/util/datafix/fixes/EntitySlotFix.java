package net.minecraft.util.datafix.fixes;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFixer;
import net.minecraft.util.datafix.DataFixes;

public class EntitySlotFix extends EntityNbtKeyFix {
    private final String[] slotInventoryId;

    public EntitySlotFix(Class<?> class_, String... strings) {
        super(class_);
        this.slotInventoryId = strings;
    }

    @Override
    NbtCompound runFix(DataFixer dataFixer, NbtCompound nbtCompound, int i) {
        for (String string : this.slotInventoryId) {
            nbtCompound = DataFixes.runCompound(dataFixer, nbtCompound, i, string);
        }

        return nbtCompound;
    }
}

