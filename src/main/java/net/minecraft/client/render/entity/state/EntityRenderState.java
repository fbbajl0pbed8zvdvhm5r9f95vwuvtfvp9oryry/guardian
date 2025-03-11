package net.minecraft.client.render.entity.state;

import java.util.Locale;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_10933;
import net.minecraft.class_10934;
import net.minecraft.entity.EntityType;
import net.minecraft.text.Text;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class EntityRenderState {
    public EntityType<?> field_58171;
    public double x;
    public double y;
    public double z;
    public float age;
    public float width;
    public float height;
    public float standingEyeHeight;
    public double squaredDistanceToCamera;
    public boolean invisible;
    public boolean sneaking;
    public boolean onFire;
    @Nullable
    public Vec3d positionOffset;
    @Nullable
    public Text displayName;
    @Nullable
    public Vec3d nameLabelPos;
    @Nullable
    public EntityRenderState.LeashData leashData;
    @Nullable
    public class_10933 field_58169;
    @Nullable
    public class_10934 field_58170;

    public void method_68839(CrashReportSection crashReportSection) {
        crashReportSection.add("EntityRenderState", this.getClass().getCanonicalName());
        crashReportSection.add("Entity's Exact location", String.format(Locale.ROOT, "%.2f, %.2f, %.2f", this.x, this.y, this.z));
    }

    @Environment(EnvType.CLIENT)
    public static class LeashData {
        public Vec3d offset = Vec3d.ZERO;
        public Vec3d startPos = Vec3d.ZERO;
        public Vec3d endPos = Vec3d.ZERO;
        public int leashedEntityBlockLight = 0;
        public int leashHolderBlockLight = 0;
        public int leashedEntitySkyLight = 15;
        public int leashHolderSkyLight = 15;
    }
}

