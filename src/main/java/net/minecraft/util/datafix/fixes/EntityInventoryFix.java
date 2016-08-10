package net.minecraft.util.datafix.fixes;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFixer;
import net.minecraft.util.datafix.DataFixes;

public class EntityInventoryFix extends EntityNbtKeyFix {
    private final String[] inventoryIds;

    public EntityInventoryFix(Class<?> class_, String... strings) {
        super(class_);
        this.inventoryIds = strings;
    }

    @Override
    NbtCompound runFix(DataFixer dataFixer, NbtCompound nbtCompound, int i) {
        for (String string : this.inventoryIds) {
            nbtCompound = DataFixes.runList(dataFixer, nbtCompound, i, string);
        }

        return nbtCompound;
    }
}

