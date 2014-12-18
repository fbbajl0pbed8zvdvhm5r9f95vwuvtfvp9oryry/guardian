package net.minecraft;

import com.google.common.primitives.Floats;
import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.BufferBuilder;

@Environment(EnvType.CLIENT)
class class_4775 implements Comparator {
    class_4775(BufferBuilder var1, float[] var2) {
        this.field_10655 = var1;
        this.field_10654 = var2;
    }

    public int compare(Integer var1, Integer var2) {
        return Floats.compare(this.field_10654[var2], this.field_10654[var1]);
    }
}

