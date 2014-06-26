package net.minecraft.client.render.model.block;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.Reader;
import java.io.StringReader;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class BlockModel {
    private static final Logger LOGGER = LogManager.getLogger();
    static final Gson GSON = new GsonBuilder()
        .registerTypeAdapter(BlockModel.class, new BlockModel__Serializer())
        .registerTypeAdapter(BlockElement.class, new BlockElement__Serializer())
        .registerTypeAdapter(BlockElementFace.class, new BlockElementFace__Serializer())
        .registerTypeAdapter(BlockElementTexture.class, new BlockElementTexture__Serializer())
        .registerTypeAdapter(ModelTransformation.class, new ModelTransformation__Serializer())
        .registerTypeAdapter(ModelTransformations.class, new ModelTransformations__Serializer())
        .create();
    private final List elements;
    private final boolean gui3d;
    private final boolean ambientOcclusion;
    private ModelTransformations transformations;
    public String name = "";
    protected final Map textures;
    protected BlockModel parent;
    protected Identifier parentLocation;

    public static BlockModel fromJson(Reader var0) {
        return GSON.fromJson(var0, BlockModel.class);
    }

    public static BlockModel fromJson(String var0) {
        return fromJson(new StringReader(var0));
    }

    protected BlockModel(List var1, Map var2, boolean var3, boolean var4, ModelTransformations var5) {
        this(null, var1, var2, var3, var4, var5);
    }

    protected BlockModel(Identifier var1, Map var2, boolean var3, boolean var4, ModelTransformations var5) {
        this(var1, Collections.emptyList(), var2, var3, var4, var5);
    }

    private BlockModel(Identifier var1, List var2, Map var3, boolean var4, boolean var5, ModelTransformations var6) {
        this.elements = var2;
        this.ambientOcclusion = var4;
        this.gui3d = var5;
        this.textures = var3;
        this.parentLocation = var1;
        this.transformations = var6;
    }

    public List getElements() {
        return this.hasParent() ? this.parent.getElements() : this.elements;
    }

    private boolean hasParent() {
        return this.parent != null;
    }

    public boolean usesAmbientOcclusion() {
        return this.hasParent() ? this.parent.usesAmbientOcclusion() : this.ambientOcclusion;
    }

    public boolean isGui3d() {
        return this.gui3d;
    }

    public boolean isComplete() {
        return this.parentLocation == null || this.parent != null && this.parent.isComplete();
    }

    public void findParent(Map var1) {
        if (this.parentLocation != null) {
            this.parent = (BlockModel)var1.get(this.parentLocation);
        }
    }

    public boolean hasTexture(String var1) {
        return !"missingno".equals(this.getTexture(var1));
    }

    public String getTexture(String var1) {
        if (!this.isTextureReference(var1)) {
            var1 = '#' + var1;
        }

        return this.getTexture(var1, new BlockModel__TextureContext(this, null));
    }

    private String getTexture(String var1, BlockModel__TextureContext var2) {
        if (this.isTextureReference(var1)) {
            if (this == var2.current) {
                LOGGER.warn("Unable to resolve texture due to upward reference: " + var1 + " in " + this.name);
                return "missingno";
            }

            String var3 = (String)this.textures.get(var1.substring(1));
            if (var3 == null && this.hasParent()) {
                var3 = this.parent.getTexture(var1, var2);
            }

            var2.current = this;
            if (var3 != null && this.isTextureReference(var3)) {
                var3 = var2.root.getTexture(var3, var2);
            }

            return var3 != null && !this.isTextureReference(var3) ? var3 : "missingno";
        } else {
            return var1;
        }
    }

    private boolean isTextureReference(String var1) {
        return var1.charAt(0) == '#';
    }

    public Identifier getParentLocation() {
        return this.parentLocation;
    }

    public BlockModel getRoot() {
        return this.hasParent() ? this.parent.getRoot() : this;
    }

    public ModelTransformation getThirdPersonTransformation() {
        return this.parent != null && this.transformations.thirdPerson == ModelTransformation.NONE
            ? this.parent.getThirdPersonTransformation()
            : this.transformations.thirdPerson;
    }

    public ModelTransformation getFirstPersonTransformation() {
        return this.parent != null && this.transformations.firstPerson == ModelTransformation.NONE
            ? this.parent.getFirstPersonTransformation()
            : this.transformations.firstPerson;
    }

    public ModelTransformation getHeadTransformation() {
        return this.parent != null && this.transformations.head == ModelTransformation.NONE ? this.parent.getHeadTransformation() : this.transformations.head;
    }

    public ModelTransformation getGuiTransformation() {
        return this.parent != null && this.transformations.gui == ModelTransformation.NONE ? this.parent.getGuiTransformation() : this.transformations.gui;
    }

    public static void checkHierarchy(Map var0) {
        for (BlockModel var2 : var0.values()) {
            try {
                BlockModel var3 = var2.parent;

                for (BlockModel var4 = var3.parent; var3 != var4; var4 = var4.parent.parent) {
                    var3 = var3.parent;
                }

                throw new BlockModel__InvalidHierarchyException();
            } catch (NullPointerException var5) {
            }
        }
    }
}

