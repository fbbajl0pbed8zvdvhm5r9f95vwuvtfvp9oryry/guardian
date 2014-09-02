package net.minecraft.client.render.model.json;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.Reader;
import java.io.StringReader;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2439;
import net.minecraft.class_2441;
import net.minecraft.class_2444;
import net.minecraft.class_2446;
import net.minecraft.class_2447;
import net.minecraft.class_2448;
import net.minecraft.class_2461;
import net.minecraft.class_2463;
import net.minecraft.class_4801;
import net.minecraft.util.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class BlockModel {
    private static final Logger LOGGER = LogManager.getLogger();
    static final Gson GSON = new GsonBuilder()
        .registerTypeAdapter(BlockModel.class, new class_2447())
        .registerTypeAdapter(ModelElement.class, new class_2439())
        .registerTypeAdapter(ModelElementFace.class, new class_2441())
        .registerTypeAdapter(ModelElementTexture.class, new class_2444())
        .registerTypeAdapter(Transformation.class, new class_2461())
        .registerTypeAdapter(class_4801.class, new class_2463())
        .create();
    private final List elements;
    private final boolean depth;
    private final boolean ambientOcclusion;
    private class_4801 field_10936;
    public String field_10928 = "";
    protected final Map textureMap;
    protected BlockModel parent;
    protected Identifier id;

    public static BlockModel getFromReader(Reader var0) {
        return GSON.fromJson(var0, BlockModel.class);
    }

    public static BlockModel create(String var0) {
        return getFromReader(new StringReader(var0));
    }

    protected BlockModel(List var1, Map var2, boolean var3, boolean var4, class_4801 var5) {
        this(null, var1, var2, var3, var4, var5);
    }

    protected BlockModel(Identifier var1, Map var2, boolean var3, boolean var4, class_4801 var5) {
        this(var1, Collections.emptyList(), var2, var3, var4, var5);
    }

    private BlockModel(Identifier var1, List var2, Map var3, boolean var4, boolean var5, class_4801 var6) {
        this.elements = var2;
        this.ambientOcclusion = var4;
        this.depth = var5;
        this.textureMap = var3;
        this.id = var1;
        this.field_10936 = var6;
    }

    public List getElements() {
        return this.hasParent() ? this.parent.getElements() : this.elements;
    }

    private boolean hasParent() {
        return this.parent != null;
    }

    public boolean hasAmbientOcclusion() {
        return this.hasParent() ? this.parent.hasAmbientOcclusion() : this.ambientOcclusion;
    }

    public boolean hasDepth() {
        return this.depth;
    }

    public boolean method_10018() {
        return this.id == null || this.parent != null && this.parent.method_10018();
    }

    public void refreshParent(Map var1) {
        if (this.id != null) {
            this.parent = (BlockModel)var1.get(this.id);
        }
    }

    public boolean isValidTexture(String var1) {
        return !"missingno".equals(this.resolveTexture(var1));
    }

    public String resolveTexture(String var1) {
        if (!this.isValidTextureReference(var1)) {
            var1 = '#' + var1;
        }

        return this.method_10011(var1, new class_2446(this, null));
    }

    private String method_10011(String var1, class_2446 var2) {
        if (this.isValidTextureReference(var1)) {
            if (this == var2.field_10938) {
                LOGGER.warn("Unable to resolve texture due to upward reference: " + var1 + " in " + this.field_10928);
                return "missingno";
            }

            String var3 = (String)this.textureMap.get(var1.substring(1));
            if (var3 == null && this.hasParent()) {
                var3 = this.parent.method_10011(var1, var2);
            }

            var2.field_10938 = this;
            if (var3 != null && this.isValidTextureReference(var3)) {
                var3 = var2.field_10937.method_10011(var3, var2);
            }

            return var3 != null && !this.isValidTextureReference(var3) ? var3 : "missingno";
        } else {
            return var1;
        }
    }

    private boolean isValidTextureReference(String var1) {
        return var1.charAt(0) == '#';
    }

    public Identifier getId() {
        return this.id;
    }

    /**
     * @return the actual model which contains elements.
     */
    public BlockModel getRootModel() {
        return this.hasParent() ? this.parent.getRootModel() : this;
    }

    public Transformation method_21810() {
        return this.parent != null && this.field_10936.field_22373 == Transformation.DEFAULT ? this.parent.method_21810() : this.field_10936.field_22373;
    }

    public Transformation method_21811() {
        return this.parent != null && this.field_10936.field_22374 == Transformation.DEFAULT ? this.parent.method_21811() : this.field_10936.field_22374;
    }

    public Transformation method_21812() {
        return this.parent != null && this.field_10936.field_22375 == Transformation.DEFAULT ? this.parent.method_21812() : this.field_10936.field_22375;
    }

    public Transformation method_21813() {
        return this.parent != null && this.field_10936.field_22376 == Transformation.DEFAULT ? this.parent.method_21813() : this.field_10936.field_22376;
    }

    public static void method_10015(Map var0) {
        for (BlockModel var2 : var0.values()) {
            try {
                BlockModel var3 = var2.parent;

                for (BlockModel var4 = var3.parent; var3 != var4; var4 = var4.parent.parent) {
                    var3 = var3.parent;
                }

                throw new class_2448();
            } catch (NullPointerException var5) {
            }
        }
    }
}

