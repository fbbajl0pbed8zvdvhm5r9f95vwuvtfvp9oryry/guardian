package net.minecraft.util.datafix.fixes;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFixer;
import net.minecraft.util.datafix.DataFixes;

public class EntitySlotFix extends EntityNbtKeyFix {
    private final String[] slotInventoryId;

    public EntitySlotFix(String string, String... strings) {
        super("id", string);
        this.slotInventoryId = strings;
    }

    @Override
    NbtCompound runFix(DataFixer dataFixer, NbtCompound nbtCompound, int i) {
        int j = 0;

        for (int k = this.slotInventoryId.length; j < k; j++) {
            nbtCompound = DataFixes.runCompound(dataFixer, nbtCompound, i, this.slotInventoryId[j]);
        }

        return nbtCompound;
    }
}

