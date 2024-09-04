package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public final class class_846$class_10196 {
    private int field_54170;
    private int field_54171;
    private int field_54172;

    public static class_846$class_10196 method_64069(Vec3d vec3d, long l) {
        return new class_846$class_10196().method_64070(vec3d, l);
    }

    public class_846$class_10196 method_64070(Vec3d vec3d, long l) {
        this.field_54170 = method_64068(vec3d.getX(), ChunkSectionPos.unpackX(l));
        this.field_54171 = method_64068(vec3d.getY(), ChunkSectionPos.unpackY(l));
        this.field_54172 = method_64068(vec3d.getZ(), ChunkSectionPos.unpackZ(l));
        return this;
    }

    private static int method_64068(double d, int i) {
        int j = ChunkSectionPos.getSectionCoordFloored(d) - i;
        return MathHelper.clamp(j, -1, 1);
    }

    public boolean method_64067() {
        return this.field_54170 == 0 || this.field_54171 == 0 || this.field_54172 == 0;
    }

    @Override
    public boolean equals(Object object) {
        if (object == this) {
            return true;
        } else {
            return !(object instanceof class_846$class_10196 lvt2)
                ? false
                : this.field_54170 == lvt2.field_54170 && this.field_54171 == lvt2.field_54171 && this.field_54172 == lvt2.field_54172;
        }
    }
}

