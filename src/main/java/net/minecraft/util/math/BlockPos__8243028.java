package net.minecraft.util.math;

import java.util.Iterator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class BlockPos__8243028 implements Iterable {
    BlockPos__8243028(BlockPos var1, BlockPos var2) {
        this.f_6268752 = var1;
        this.f_4202795 = var2;
    }

    @Override
    public Iterator iterator() {
        return new BlockPos__15871338__8920728(this);
    }
}

