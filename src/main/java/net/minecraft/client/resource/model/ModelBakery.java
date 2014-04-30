package net.minecraft.client.resource.model;

import com.google.common.base.Charsets;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.block.BlockElement;
import net.minecraft.client.render.model.block.BlockElementFace;
import net.minecraft.client.render.model.block.BlockElementFace__Serializer;
import net.minecraft.client.render.model.block.BlockElement__Serializer;
import net.minecraft.client.render.model.block.BlockModel;
import net.minecraft.client.render.model.block.BlockModelDefinition;
import net.minecraft.client.render.model.block.BlockModelDefinition__Serializer;
import net.minecraft.client.render.model.block.BlockModelDefinition__Variant;
import net.minecraft.client.render.model.block.BlockModel__Serializer;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.Resource;
import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import org.apache.commons.io.IOUtils;

@Environment(EnvType.CLIENT)
public class ModelBakery {
    private final GsonBuilder gson = new GsonBuilder();
    private final ResourceManager resourceManager;
    private Map blockModels = Maps.newHashMap();

    public ModelBakery(ResourceManager var1) {
        this.resourceManager = var1;
        this.gson.registerTypeAdapter(BlockElement.class, new BlockElement__Serializer());
        this.gson.registerTypeAdapter(BlockModel.class, new BlockModel__Serializer());
        this.gson.registerTypeAdapter(BlockElementFace.class, new BlockElementFace__Serializer());
        this.gson.registerTypeAdapter(BlockModelDefinition.class, new BlockModelDefinition__Serializer());
    }

    public BlockModelDefinition loadDefinition(String var1) {
        Identifier var2 = new Identifier(var1);
        Identifier var3 = new Identifier(var2.getNamespace(), "models/block/" + var2.getPath() + ".json");
        ArrayList var4 = Lists.newArrayList();

        try {
            List var5 = this.resourceManager.getResources(var3);

            for (int var6 = 0; var6 < var5.size(); var6++) {
                try {
                    JsonObject var7 = new JsonParser().parse(new InputStreamReader(((Resource)var5.get(var6)).asStream(), Charsets.UTF_8)).getAsJsonObject();
                    var4.add(this.gson.create().fromJson(var7, BlockModelDefinition.class));
                } catch (Throwable var10) {
                    CrashReport var8 = CrashReport.of(var10, "Parsing block model definition");
                    CrashReportCategory var9 = var8.addCategory("Block model definition being parsed");
                    var9.add("Base location", var2);
                    var9.add("Location", var3);
                    throw new CrashException(var8);
                }
            }
        } catch (IOException var11) {
            throw new RuntimeException("Encountered an exception when loading model definition of model " + var3.toString(), var11);
        }

        return new BlockModelDefinition(var4);
    }

    public BlockModelDefinition parseDefinition(String var1, String var2) {
        ArrayList var3 = Lists.newArrayList();
        JsonObject var4 = new JsonParser().parse(var2).getAsJsonObject();
        var3.add(this.gson.create().fromJson(var4, BlockModelDefinition.class));
        return new BlockModelDefinition(var3);
    }

    public BlockModel loadBlockModel(String var1, String var2) {
        JsonObject var3 = new JsonParser().parse(var2).getAsJsonObject();
        BlockModel var4 = this.gson.create().fromJson(var3, BlockModel.class);
        this.blockModels.put(var1, var4);
        return var4;
    }

    public BlockModel getBlockModel(String var1) {
        BlockModel var2 = (BlockModel)this.blockModels.get(var1);
        if (var2 == null) {
            Identifier var4 = new Identifier(var1);
            Identifier var5 = new Identifier(var4.getNamespace(), "models/block/meshes/" + var4.getPath() + ".json");

            JsonObject var3;
            try {
                JsonParser var6 = new JsonParser();
                Resource var7 = this.resourceManager.getResource(var5);
                InputStream var8 = var7.asStream();
                var3 = var6.parse(IOUtils.toString(var8, Charsets.UTF_8)).getAsJsonObject();
            } catch (Exception var9) {
                throw new RuntimeException("Encountered an exception when parsing model " + var5.toString() + ": " + var9.toString());
            }

            var2 = this.gson.create().fromJson(var3, BlockModel.class);
            this.blockModels.put(var1, var2);
        }

        return var2;
    }

    public BakedModel bakeModel(BlockModelDefinition__Variant var1, String var2) {
        return var1 == null ? null : this.loadBlockModel(var1.getParent(), var2).bake(var1);
    }

    public BakedModel bakeModel(BlockModelDefinition__Variant var1) {
        return var1 == null ? null : this.getBlockModel(var1.getParent()).bake(var1);
    }
}

