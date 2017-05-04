package net.minecraft.util.datafix.fixes;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.datafix.DataFix;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class BedBlockEntityFix implements DataFix {
    private static final Logger LOGGER = LogManager.getLogger();

    @Override
    public int getVersion() {
        return 1125;
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        int i = 416;

        try {
            NbtCompound nbtCompound2 = nbtCompound.getCompound("Level");
            int j = nbtCompound2.getInt("xPos");
            int k = nbtCompound2.getInt("zPos");
            NbtList nbtList = nbtCompound2.getList("TileEntities", 10);
            NbtList nbtList2 = nbtCompound2.getList("Sections", 10);

            for (int l = 0; l < nbtList2.size(); l++) {
                NbtCompound nbtCompound3 = nbtList2.getCompound(l);
                int m = nbtCompound3.getByte("Y");
                byte[] bs = nbtCompound3.getByteArray("Blocks");

                for (int n = 0; n < bs.length; n++) {
                    if (416 == (bs[n] & 255) << 4) {
                        int o = n & 15;
                        int p = n >> 8 & 15;
                        int q = n >> 4 & 15;
                        NbtCompound nbtCompound4 = new NbtCompound();
                        nbtCompound4.putString("id", "bed");
                        nbtCompound4.putInt("x", o + (j << 4));
                        nbtCompound4.putInt("y", p + (m << 4));
                        nbtCompound4.putInt("z", q + (k << 4));
                        nbtList.addElement(nbtCompound4);
                    }
                }
            }
        } catch (Exception exception) {
            LOGGER.warn("Unable to datafix Bed blocks, level format may be missing tags.");
        }

        return nbtCompound;
    }
}

