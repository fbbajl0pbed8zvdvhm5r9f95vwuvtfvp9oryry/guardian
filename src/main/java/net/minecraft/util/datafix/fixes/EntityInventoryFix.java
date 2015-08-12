package net.minecraft.util.datafix.fixes;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFixer;
import net.minecraft.util.datafix.DataFixes;

public class EntityInventoryFix extends EntityNbtKeyFix {
    private final String[] inventoryIds;

    public EntityInventoryFix(String string, String... strings) {
        super("id", string);
        this.inventoryIds = strings;
    }

    @Override
    NbtCompound runFix(DataFixer dataFixer, NbtCompound nbtCompound, int i) {
        int j = 0;

        for (int k = this.inventoryIds.length; j < k; j++) {
            nbtCompound = DataFixes.runList(dataFixer, nbtCompound, i, this.inventoryIds[j]);
        }

        return nbtCompound;
    }
}

