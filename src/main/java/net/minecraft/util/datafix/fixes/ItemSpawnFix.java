package net.minecraft.util.datafix.fixes;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFixer;
import net.minecraft.util.datafix.References;
import net.minecraft.util.datafix.Schema;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ItemSpawnFix implements Schema {
    private static final Logger LOGGER = LogManager.getLogger();

    @Override
    public NbtCompound run(DataFixer dataFixer, NbtCompound nbtCompound, int i) {
        NbtCompound nbtCompound2 = nbtCompound.getCompound("tag");
        if (nbtCompound2.contains("EntityTag", 10)) {
            NbtCompound nbtCompound3 = nbtCompound2.getCompound("EntityTag");
            String string = nbtCompound.getString("id");
            String string2;
            if ("minecraft:armor_stand".equals(string)) {
                string2 = i < 515 ? "ArmorStand" : "minecraft:armor_stand";
            } else {
                if (!"minecraft:spawn_egg".equals(string)) {
                    return nbtCompound;
                }

                string2 = nbtCompound3.getString("id");
            }

            boolean bl;
            if (string2 == null) {
                LOGGER.warn("Unable to resolve Entity for ItemInstance: {}", new Object[]{string});
                bl = false;
            } else {
                bl = !nbtCompound3.contains("id", 8);
                nbtCompound3.putString("id", string2);
            }

            dataFixer.run(References.ENTITY, nbtCompound3, i);
            if (bl) {
                nbtCompound3.remove("id");
            }
        }

        return nbtCompound;
    }
}

