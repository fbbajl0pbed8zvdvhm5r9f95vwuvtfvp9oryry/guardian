package net.minecraft.util.datafix.fixes;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.util.datafix.DataFix;

public class CookedFishedIdFix implements DataFix {
    private static final Identifier WRONG_ID = new Identifier("cooked_fished");

    @Override
    public int getVersion() {
        return 502;
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        if (nbtCompound.contains("id", 8) && WRONG_ID.equals(new Identifier(nbtCompound.getString("id")))) {
            nbtCompound.putString("id", "minecraft:cooked_fish");
        }

        return nbtCompound;
    }
}

