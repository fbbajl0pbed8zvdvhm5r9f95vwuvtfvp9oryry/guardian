package net.minecraft.client.render.model.json;

import java.util.Map;
import java.util.Map.Entry;
import javax.vecmath.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class ModelElement {
    public final Vector3f field_10910;
    public final Vector3f field_10911;
    public final Map faces;
    public final ModelRotation rotation;
    public final boolean shade;

    public ModelElement(Vector3f var1, Vector3f var2, Map var3, ModelRotation var4, boolean var5) {
        this.field_10910 = var1;
        this.field_10911 = var2;
        this.faces = var3;
        this.rotation = var4;
        this.shade = var5;
        this.initTextures();
    }

    private void initTextures() {
        for (Entry var2 : this.faces.entrySet()) {
            float[] var3 = this.getRotatedMatrix((Direction)var2.getKey());
            ((ModelElementFace)var2.getValue()).textureReference.setUvs(var3);
        }
    }

    private float[] getRotatedMatrix(Direction var1) {
        float[] var2;
        switch (var1) {
            case DOWN:
            case UP:
                var2 = new float[]{this.field_10910.x, this.field_10910.z, this.field_10911.x, this.field_10911.z};
                break;
            case NORTH:
            case SOUTH:
                var2 = new float[]{this.field_10910.x, 16.0F - this.field_10911.y, this.field_10911.x, 16.0F - this.field_10910.y};
                break;
            case WEST:
            case EAST:
                var2 = new float[]{this.field_10910.z, 16.0F - this.field_10911.y, this.field_10911.z, 16.0F - this.field_10910.y};
                break;
            default:
                throw new NullPointerException();
        }

        return var2;
    }
}

