package net.minecraft.util.datafix.fixes;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.datafix.DataFix;

public class SkeletonSplitFix extends DataFix {
    public SkeletonSplitFix(int i) {
        super(i);
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        String string = nbtCompound.getString("id");
        if ("Skeleton".equals(string)) {
            int i = nbtCompound.getInt("SkeletonType");
            if (i == 1) {
                nbtCompound.putString("id", "WitherSkeleton");
            } else if (i == 2) {
                nbtCompound.putString("id", "Stray");
            }

            nbtCompound.remove("SkeletonType");
        }

        return nbtCompound;
    }
}

