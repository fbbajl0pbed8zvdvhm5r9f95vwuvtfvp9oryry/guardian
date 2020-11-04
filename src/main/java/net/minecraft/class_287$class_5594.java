package net.minecraft;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.util.math.Vector3f;

@Environment(EnvType.CLIENT)
public class class_287$class_5594 {
    private final VertexFormat.DrawMode field_27358;
    private final int field_27359;
    @Nullable
    private final Vector3f[] field_27360;
    private final float field_27361;
    private final float field_27362;
    private final float field_27363;

    private class_287$class_5594(VertexFormat.DrawMode drawMode, int i, @Nullable Vector3f[] vector3fs, float f, float g, float h) {
        this.field_27358 = drawMode;
        this.field_27359 = i;
        this.field_27360 = vector3fs;
        this.field_27361 = f;
        this.field_27362 = g;
        this.field_27363 = h;
    }
}

