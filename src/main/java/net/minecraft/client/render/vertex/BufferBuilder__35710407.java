package net.minecraft.client.render.vertex;

import com.google.common.primitives.Floats;
import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class BufferBuilder__35710407 implements Comparator {
    BufferBuilder__35710407(BufferBuilder var1, float[] var2) {
        this.f_35055988 = var1;
        this.f_63586790 = var2;
    }

    public int compare(Integer var1, Integer var2) {
        return Floats.compare(this.f_63586790[var2], this.f_63586790[var1]);
    }
}

