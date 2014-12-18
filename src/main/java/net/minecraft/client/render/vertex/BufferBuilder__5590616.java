package net.minecraft.client.render.vertex;

import com.google.common.primitives.Floats;
import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class BufferBuilder__5590616 implements Comparator {
    BufferBuilder__5590616(BufferBuilder var1, float[] var2) {
        this.f_2638863 = var1;
        this.f_1744942 = var2;
    }

    public int compare(Integer var1, Integer var2) {
        return Floats.compare(this.f_1744942[var2], this.f_1744942[var1]);
    }
}

