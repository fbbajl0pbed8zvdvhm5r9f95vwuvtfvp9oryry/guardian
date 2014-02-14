package net.minecraft.client.resource.model;

import com.google.common.base.Charsets;
import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import javax.vecmath.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.Resource;
import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.server.ChainedJsonException;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.math.Direction;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class BakedModel {
    private static final Logger LOGGER = LogManager.getLogger();
    private List faces = Lists.newArrayList();
    private String id;
    private boolean ambientOcclusion = true;
    private boolean offsetX = false;
    private boolean offsetY = false;
    private boolean offsetZ = false;
    private boolean gui3d = true;
    private float pixelScale = 16.0F;
    private boolean f_73740972 = false;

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
            this.pixelScale = JsonUtils.getFloatOrDefault(var6, "pixelScale", 16.0F);

            for (int var27 = 0; var27 < Direction.values().length + 1; var27++) {
                this.faces.add(new ArrayList());
            }

            JsonArray var28 = JsonUtils.getJsonArrayOrDefault(var6, "elements", null);
            String var9 = JsonUtils.getStringOrDefault(var6, "inheritFrom", "");
            if (var28 != null) {
                for (JsonElement var11 : var28) {
                    JsonObject var12 = var11.getAsJsonObject();
                    String var13 = JsonUtils.getString(var12, "type").toLowerCase();
                    JsonArray var14 = JsonUtils.getJsonArray(var12, "from");
                    Vector3f var15 = new Vector3f(var14.get(0).getAsFloat(), var14.get(1).getAsFloat(), var14.get(2).getAsFloat());
                    var15.scale(1.0F / this.pixelScale);
                    JsonArray var16 = JsonUtils.getJsonArray(var12, "to");
                    Vector3f var17 = new Vector3f(var16.get(0).getAsFloat(), var16.get(1).getAsFloat(), var16.get(2).getAsFloat());
                    var17.scale(1.0F / this.pixelScale);
                    JsonArray var18 = JsonUtils.getJsonArray(var12, "uv");
                    if (var13.equals("cube")) {
                        this.m_34315761(var12, var15, var17, var18);
                    } else if (var13.equals("plane")) {
                        this.m_39209919(var12, var15, var17, var18);
                    } else {
                        LOGGER.warn("Unknown element type when parsing model '" + var2 + "': " + var13 + ". Ignoring element");
                    }
                }

                this.m_72639550();
            } else if (var9.length() > 0) {
                JsonArray var29 = JsonUtils.getJsonArray(var6, "translation");
                Vector3f var30 = new Vector3f(var29.get(0).getAsFloat(), var29.get(1).getAsFloat(), var29.get(2).getAsFloat());
                var30.scale(1.0F / this.pixelScale);
                JsonArray var31 = JsonUtils.getJsonArray(var6, "rotationOrigin");
                Vector3f var32 = new Vector3f(var31.get(0).getAsFloat(), var31.get(1).getAsFloat(), var31.get(2).getAsFloat());
                var32.scale(1.0F / this.pixelScale);
                JsonArray var33 = JsonUtils.getJsonArray(var6, "rotation");
                Vector3f var34 = new Vector3f(var33.get(0).getAsFloat(), var33.get(1).getAsFloat(), var33.get(2).getAsFloat());
                BakedModel var35 = new BakedModel(var1, var9);
                var35.bakeFaces(var34, var32);
                var35.m_06340736(var30);

                for (int var36 = 0; var36 < Direction.values().length + 1; var36++) {
                    ((List)this.faces.get(var36)).addAll(var35.getQuads(var36));
                }
            }
        } catch (JsonParseException var23) {
            ChainedJsonException var26 = ChainedJsonException.forException(var23);
            var26.setFileNameAndFlush(var4.getPath());
            throw var26;
        } catch (IllegalStateException var24) {
            ChainedJsonException var8 = ChainedJsonException.forException(var24);
            var8.setFileNameAndFlush(var4.getPath());
            throw var8;
        } finally {
            IOUtils.closeQuietly(var5);
        }
    }

    protected void bakeFaces(Vector3f var1, Vector3f var2) {
        for (List var4 : this.faces) {
            for (BakedModel__Quad var6 : var4) {
                var6.m_45106507(var1, var2, false);
            }
        }
    }

    protected void m_06340736(Vector3f var1) {
        for (List var3 : this.faces) {
            for (BakedModel__Quad var5 : var3) {
                var5.m_16048094(var1);
            }
        }
    }

    protected void m_34315761(JsonObject var1, Vector3f var2, Vector3f var3, JsonArray var4) {
        JsonArray var5 = JsonUtils.getJsonArrayOrDefault(var1, "shade", null);
        JsonArray var6 = JsonUtils.getJsonArrayOrDefault(var1, "tint", null);
        JsonArray var7 = JsonUtils.getJsonArrayOrDefault(var1, "overlay", null);
        JsonArray var8 = JsonUtils.getJsonArrayOrDefault(var1, "tintOverlay", null);
        JsonArray var9 = JsonUtils.getJsonArrayOrDefault(var1, "cull", null);

        for (Direction var13 : Direction.values()) {
            int var14 = var13.getId();
            JsonArray var15 = var4.get(var14).getAsJsonArray();
            float var16 = var5 == null ? 1.0F : var5.get(var14).getAsFloat();
            boolean var17 = var6 != null && var6.get(var14).getAsBoolean();
            boolean var18 = var7 != null && var7.get(var14).getAsBoolean();
            boolean var19 = var8 != null && var8.get(var14).getAsBoolean();
            Direction var20 = Direction.byKey(var15.get(4).getAsString().toLowerCase());
            boolean var21 = var9 == null || var9.get(var14).getAsBoolean();
            int var22 = var21 ? var14 : Direction.values().length;
            BakedModel__Quad var23 = new BakedModel__Quad(this, var13, var15, var2, var3, this.pixelScale);
            var23.m_74382258(var16);
            var23.m_06623585(var17);
            var23.m_23004009(var20);
            ((List)this.faces.get(var22)).add(var23);
            if (var18) {
                BakedModel__Quad var24 = new BakedModel__Quad(this, var13, var15, var2, var3, this.pixelScale);
                var24.m_74382258(var16);
                var24.m_06623585(var19);
                var24.m_10338817(true);
                var24.m_23004009(var20);
                ((List)this.faces.get(var22)).add(var24);
            }
        }
    }

    protected void m_39209919(JsonObject var1, Vector3f var2, Vector3f var3, JsonArray var4) {
        if (this.m_97112524(var2, var3)) {
            float var5 = JsonUtils.getFloatOrDefault(var1, "shade", 1.0F);
            boolean var6 = JsonUtils.getBooleanOrDefault(var1, "tint", false);
            boolean var7 = JsonUtils.getBooleanOrDefault(var1, "overlay", false);
            boolean var8 = JsonUtils.getBooleanOrDefault(var1, "tintOverlay", false);
            boolean var9 = JsonUtils.getBooleanOrDefault(var1, "cull", true);
            Direction var10 = Direction.byKey(var4.get(4).getAsString().toLowerCase());
            Direction var11 = Direction.byKey(JsonUtils.getStringOrDefault(var1, "facing", "none").toLowerCase());
            Direction var12 = var9 ? var11 : null;
            JsonArray var13 = JsonUtils.getJsonArrayOrDefault(var1, "rotation", null);
            Vector3f var14 = null;
            Vector3f var15 = null;
            if (var13 != null) {
                var15 = new Vector3f(var13.get(0).getAsFloat(), var13.get(1).getAsFloat(), var13.get(2).getAsFloat());
                var14 = new Vector3f(0.5F, 0.5F, 0.5F);
            }

            BakedModel__Quad var16 = new BakedModel__Quad(this, var11, var4, var2, var3, this.pixelScale);
            var16.m_74382258(var5);
            var16.m_06623585(var6);
            var16.m_23004009(var10);
            if (var13 != null) {
                var16.m_45106507(var15, var14, true);
            }

            this.getQuads(var12).add(var16);
            if (var7) {
                BakedModel__Quad var17 = new BakedModel__Quad(this, var11, var4, var2, var3, this.pixelScale);
                var17.m_74382258(var5);
                var17.m_06623585(var8);
                var17.m_10338817(true);
                var17.m_23004009(var10);
                if (var13 != null) {
                    var17.m_45106507(var15, var14, true);
                }

                this.getQuads(var12).add(var16);
            }
        }
    }

    private boolean m_97112524(Vector3f var1, Vector3f var2) {
        int var3 = 0;
        if (var1.x == var2.x) {
            var3++;
        }

        if (var1.y == var2.y) {
            var3++;
        }

        if (var1.z == var2.z) {
            var3++;
        }

        return var3 == 1;
    }

    private void m_72639550() {
        this.f_73740972 = false;

        for (List var2 : this.faces) {
            if (var2.size() > 0) {
                this.f_73740972 = true;
                break;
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
}

