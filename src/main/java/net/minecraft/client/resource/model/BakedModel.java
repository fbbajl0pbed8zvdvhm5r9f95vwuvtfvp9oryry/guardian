package net.minecraft.client.resource.model;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import javax.vecmath.Matrix4f;
import javax.vecmath.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class BakedModel {
    public static final EnumMap f_05216180 = Maps.newEnumMap(Direction.class);
    private String id;
    private List faces = Lists.newArrayList();
    private boolean ambientOcclusion = true;
    private boolean offsetX = false;
    private boolean offsetY = false;
    private boolean offsetZ = false;
    private boolean gui3d = true;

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

    public void bakeFaces(Vector3f var1, Matrix4f var2) {
        Vector3f var3 = new Vector3f(1.0F, 1.0F, 1.0F);

        for (List var5 : this.faces) {
            for (BakedQuad var7 : var5) {
                var7.m_04816876(var1, var2, var3);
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

    public List m_98901455() {
        return this.faces;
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

