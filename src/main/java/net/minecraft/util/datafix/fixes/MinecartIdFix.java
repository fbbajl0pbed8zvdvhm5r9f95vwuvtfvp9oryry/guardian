package net.minecraft.util.datafix.fixes;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFix;

public class MinecartIdFix implements DataFix {
    private static final List<String> IDS = Lists.newArrayList(
        "MinecartRideable", "MinecartChest", "MinecartFurnace", "MinecartTNT", "MinecartSpawner", "MinecartHopper", "MinecartCommandBlock"
    );

    @Override
    public int getVersion() {
        return 106;
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        if ("Minecart".equals(nbtCompound.getString("id"))) {
            String string = "MinecartRideable";
            int i = nbtCompound.getInt("Type");
            if (i > 0 && i < IDS.size()) {
                string = IDS.get(i);
            }

            nbtCompound.putString("id", string);
            nbtCompound.remove("Type");
        }

        return nbtCompound;
    }
}

