package net.minecraft.client.render.model.block;

import com.google.common.collect.Maps;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.Reader;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class BlockModelDefinition {
    static final Gson GSON = new GsonBuilder()
        .registerTypeAdapter(BlockModelDefinition.class, new BlockModelDefinition__Serializer())
        .registerTypeAdapter(BlockModelDefinition__Variant.class, new BlockModelDefinition__Variant__Serializer())
        .create();
    private final Map variants = Maps.newHashMap();

    public static BlockModelDefinition fromJson(Reader var0) {
        return GSON.fromJson(var0, BlockModelDefinition.class);
    }

    public BlockModelDefinition(Collection var1) {
        for (BlockModelDefinition__MultiVariant var3 : var1) {
            this.variants.put(BlockModelDefinition__MultiVariant.m_68135460(var3), var3);
        }
    }

    public BlockModelDefinition(List var1) {
        for (BlockModelDefinition var3 : var1) {
            this.variants.putAll(var3.variants);
        }
    }

    public BlockModelDefinition__MultiVariant getVariant(String var1) {
        BlockModelDefinition__MultiVariant var2 = (BlockModelDefinition__MultiVariant)this.variants.get(var1);
        if (var2 == null) {
            throw new BlockModelDefinition__NoSuchVariantException(this);
        } else {
            return var2;
        }
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        } else if (var1 instanceof BlockModelDefinition) {
            BlockModelDefinition var2 = (BlockModelDefinition)var1;
            return this.variants.equals(var2.variants);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return this.variants.hashCode();
    }
}

