package net.minecraft.client.render.model.block;

import java.util.List;
import javax.vecmath.Vector3f;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resource.model.BakedModel;
import net.minecraft.client.resource.model.BakedQuad;
import net.minecraft.client.resource.model.ModelBakery;
import net.minecraft.client.resource.model.ModelRotation;

@Environment(EnvType.CLIENT)
public class BlockModel {
    private List elements = null;
    private boolean ambientOcclusion = true;
    private boolean offsetX = false;
    private boolean offsetY = false;
    private boolean offsetZ = false;
    private boolean gui3d = true;
    private String parent = null;
    private Vector3f translation = BlockModel__Serializer.DEFAULT_TRANSLATION;
    private Vector3f origin = BlockModel__Serializer.DEFAULT_ORIGIN;
    private Vector3f rotation = BlockModel__Serializer.DEFAULT_ROTATION;

    public BlockModel(boolean var1, boolean var2, boolean var3, boolean var4, boolean var5, List var6) {
        this.ambientOcclusion = var1;
        this.offsetX = var2;
        this.offsetY = var3;
        this.offsetZ = var4;
        this.gui3d = var5;
        this.elements = var6;
    }

    public BlockModel(String var1, Vector3f var2, Vector3f var3, Vector3f var4) {
        this.parent = var1;
        this.translation = var2;
        this.origin = var3;
        this.rotation = var4;
    }

    public BakedModel bake(BlockModelDefinition__Variant var1) {
        ModelRotation var2 = var1.getRotation();
        String var3 = var1.getParent();
        String var4 = var1.getName();
        BakedModel var5 = new BakedModel(var3 + "_" + var4, this.ambientOcclusion, this.offsetX, this.offsetY, this.offsetZ, this.gui3d);
        if (this.parent == null) {
            for (BlockElement var7 : this.elements) {
                var7.bake(var5, var2);
            }

            if (var2 != ModelRotation.X0_Y0) {
                var5.bakeFaces(new Vector3f(0.5F, 0.5F, 0.5F), var2.getRotationVector());
            }
        } else {
            ModelBakery var15 = new ModelBakery(Minecraft.getInstance().getResourceManager());
            BlockModel var16 = var15.getBlockModel(this.parent);
            if (var16 == null) {
                throw new RuntimeException(
                    "Unsatisfied parent dependency in model '" + var3 + "': Model relies on parent '" + this.parent + "', which does not exist."
                );
            }

            this.ambientOcclusion = var16.useAmbientOcclusion();
            this.offsetX = var16.getOffsetX();
            this.offsetY = var16.getOffsetY();
            this.offsetZ = var16.getOffsetZ();
            this.gui3d = var16.isGui3d();

            for (BlockElement var10 : var16.getElements()) {
                var10.bake(var5, var2);
            }

            Vector3f var17 = new Vector3f(1.0F, 1.0F, 1.0F);

            for (List var11 : var5.m_98901455()) {
                for (BakedQuad var13 : var11) {
                    var13.m_45106507(this.origin, this.rotation, var17);
                    var13.m_16048094(this.translation);
                }
            }

            Vector3f var19 = new Vector3f(0.5F, 0.5F, 0.5F);

            for (List var21 : var5.m_98901455()) {
                for (BakedQuad var14 : var21) {
                    var14.m_04816876(var19, var2.getRotationVector(), var17);
                }
            }
        }

        return var5;
    }

    public List getElements() {
        return this.elements;
    }

    public boolean useAmbientOcclusion() {
        return this.ambientOcclusion;
    }

    public boolean getOffsetX() {
        return this.offsetX;
    }

    public boolean getOffsetY() {
        return this.offsetY;
    }

    public boolean getOffsetZ() {
        return this.offsetZ;
    }

    public boolean isGui3d() {
        return this.gui3d;
    }
}

