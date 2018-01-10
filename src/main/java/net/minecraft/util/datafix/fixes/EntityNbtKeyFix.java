package net.minecraft.util.datafix.fixes;

import java.util.Locale;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.util.datafix.DataFixer;
import net.minecraft.util.datafix.Schema;

public abstract class EntityNbtKeyFix implements Schema {
    private final Identifier entityId;

    public EntityNbtKeyFix(String string) {
        this.entityId = new Identifier(string);
    }

    @Override
    public NbtCompound run(DataFixer dataFixer, NbtCompound nbtCompound, int i) {
        if (new Identifier(nbtCompound.getString("id").toLowerCase(Locale.ROOT)).equals(this.entityId)) {
            nbtCompound = this.runFix(dataFixer, nbtCompound, i);
        }

        return nbtCompound;
    }

    abstract NbtCompound runFix(DataFixer dataFixer, NbtCompound nbtCompound, int i);
}

