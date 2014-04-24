package net.minecraft.client.resource.model;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import javax.vecmath.Matrix4d;
import javax.vecmath.Vector3d;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class BakedModel {
    public static final EnumMap f_05216180 = Maps.newEnumMap(Direction.class);
    private final String id;
    private final List faces = Lists.newArrayList();
    private final boolean ambientOcclusion;
    private final boolean offsetX;
    private final boolean offsetY;
    private final boolean offsetZ;
    private final boolean gui3d;

    public BakedModel(String var1, boolean var2, boolean var3, boolean var4, boolean var5, boolean var6) {
        this.id = var1;
        this.ambientOcclusion = var2;
        this.offsetX = var3;
        this.offsetY = var4;
        this.offsetZ = var5;
        this.gui3d = var6;

        for (int var7 = 0; var7 < Direction.values().length + 1; var7++) {
            this.faces.add(new ArrayList());
        }
    }

    public void calculateTextureCoords() {
        for (List var2 : this.faces) {
            for (BakedQuad var4 : var2) {
                var4.calculateTextureCoords();
            }
        }
    }

    public void bakeFaces(Vector3d var1, Matrix4d var2, boolean var3) {
        Vector3d var4 = new Vector3d(1.0, 1.0, 1.0);

        for (List var6 : this.faces) {
            for (BakedQuad var8 : var6) {
                var8.rotate(var1, var2, var4);
                if (var3) {
                    var8.calculateTextureCoords();
                }
            }
        }
    }

    public final String getId() {
        return this.id;
    }

    public List getQuads(int var1) {
        return (List)this.faces.get(var1);
    }

    public List getQuads(Direction var1) {
        return var1 == null ? (List)this.faces.get(Direction.values().length) : (List)this.faces.get(var1.getId());
    }

    public boolean useAmbientOcclusion() {
        return this.ambientOcclusion;
    }

    public boolean isOffsetX() {
        return this.offsetX;
    }

    public boolean isOffsetY() {
        return this.offsetY;
    }

    public boolean isOffsetZ() {
        return this.offsetZ;
    }

    public boolean isOffset() {
        return this.offsetX || this.offsetY || this.offsetZ;
    }

    public boolean isGui3d() {
        return this.gui3d;
    }

    static {
        f_05216180.put(Direction.UP, 1.0F);
        f_05216180.put(Direction.DOWN, 0.5F);
        f_05216180.put(Direction.NORTH, 0.8F);
        f_05216180.put(Direction.SOUTH, 0.8F);
        f_05216180.put(Direction.WEST, 0.6F);
        f_05216180.put(Direction.EAST, 0.6F);
    }
}

