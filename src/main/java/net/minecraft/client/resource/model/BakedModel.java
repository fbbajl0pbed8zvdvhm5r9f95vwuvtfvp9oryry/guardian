package net.minecraft.client.resource.model;

import com.google.common.base.Charsets;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.Resource;
import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.server.ChainedJsonException;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.math.Direction;
import org.apache.commons.io.IOUtils;

@Environment(EnvType.CLIENT)
public class BakedModel {
    private BakedModel__Quad[][] faces = new BakedModel__Quad[Direction.values().length + 1][];
    private String id;
    private boolean ambientOcclusion = true;
    private boolean offsetX = false;
    private boolean offsetY = false;
    private boolean offsetZ = false;
    private boolean gui3d = true;

    public BakedModel(ResourceManager var1, String var2) {
        JsonParser var3 = new JsonParser();
        Identifier var4 = new Identifier("models/block/" + var2 + ".json");
        InputStream var5 = null;

        try {
            Resource var7 = var1.getResource(var4);
            var5 = var7.asStream();
            JsonObject var6 = var3.parse(IOUtils.toString(var5, Charsets.UTF_8)).getAsJsonObject();
            this.id = JsonUtils.getString(var6, "name");
            this.ambientOcclusion = JsonUtils.getBooleanOrDefault(var6, "useAmbientOcclusion", true);
            this.offsetX = JsonUtils.getBooleanOrDefault(var6, "randomOffsetX", false);
            this.offsetY = JsonUtils.getBooleanOrDefault(var6, "randomOffsetY", false);
            this.offsetZ = JsonUtils.getBooleanOrDefault(var6, "randomOffsetZ", false);
            this.gui3d = JsonUtils.getBooleanOrDefault(var6, "inventoryRender3D", true);
            JsonArray var18 = JsonUtils.getJsonArray(var6, "faces");
            int[] var9 = new int[Direction.values().length + 1];

            for (int var10 = 0; var10 < var18.size(); var10++) {
                JsonObject var11 = var18.get(var10).getAsJsonObject();
                var9[this.m_71428945(JsonUtils.getStringOrDefault(var11, "cullFacing", "none").toLowerCase())]++;
            }

            for (int var19 = 0; var19 < this.faces.length; var19++) {
                this.faces[var19] = new BakedModel__Quad[var9[var19]];
            }

            Arrays.fill(var9, 0);

            for (int var20 = 0; var20 < var18.size(); var20++) {
                JsonObject var21 = var18.get(var20).getAsJsonObject();
                int var12 = this.m_71428945(JsonUtils.getStringOrDefault(var21, "cullFacing", "none").toLowerCase());
                this.faces[var12][var9[var12]] = new BakedModel__Quad(this, var21);
                var9[var12]++;
            }
        } catch (JsonParseException var16) {
            ChainedJsonException var8 = ChainedJsonException.forException(var16);
            var8.setFileNameAndFlush(var4.getPath());
            throw var8;
        } finally {
            IOUtils.closeQuietly(var5);
        }
    }

    private int m_71428945(String var1) {
        Direction var2 = Direction.byKey(var1);
        return var2 == null ? Direction.values().length : var2.getId();
    }

    public final String getId() {
        return this.id;
    }

    public BakedModel__Quad[] getQuads(int var1) {
        return this.faces[var1];
    }

    public BakedModel__Quad[] getQuads(Direction var1) {
        return var1 == null ? this.faces[Direction.values().length] : this.faces[var1.getId()];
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
}

