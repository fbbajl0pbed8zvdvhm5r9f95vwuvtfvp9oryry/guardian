package net.minecraft.client.render.model.json;

import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;
import org.lwjgl.util.vector.Vector3f;

@Environment(EnvType.CLIENT)
public class ModelElement {
    public final Vector3f from;
    public final Vector3f to;
    public final Map faces;
    public final ModelRotation rotation;
    public final boolean shade;

    public ModelElement(Vector3f var1, Vector3f var2, Map var3, ModelRotation var4, boolean var5) {
        this.from = var1;
        this.to = var2;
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
                var2 = new float[]{this.from.x, this.from.z, this.to.x, this.to.z};
                break;
            case NORTH:
            case SOUTH:
                var2 = new float[]{this.from.x, 16.0F - this.to.y, this.to.x, 16.0F - this.from.y};
                break;
            case WEST:
            case EAST:
                var2 = new float[]{this.from.z, 16.0F - this.to.y, this.to.z, 16.0F - this.from.y};
                break;
            default:
                throw new NullPointerException();
        }

        return var2;
    }
}

