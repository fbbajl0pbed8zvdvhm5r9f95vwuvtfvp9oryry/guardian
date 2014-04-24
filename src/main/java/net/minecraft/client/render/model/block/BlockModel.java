package net.minecraft.client.render.model.block;

import java.util.List;
import javax.vecmath.Vector3d;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.model.BakedModel;
import net.minecraft.client.resource.model.ModelRotation;

@Environment(EnvType.CLIENT)
public class BlockModel {
    private final List elements;
    private final boolean ambientOcclusion;
    private final boolean offsetX;
    private final boolean offsetY;
    private final boolean offsetZ;
    private final boolean gui3d;
    private final boolean rotateVariants;

    public BlockModel(boolean var1, boolean var2, boolean var3, boolean var4, boolean var5, boolean var6, List var7) {
        this.ambientOcclusion = var1;
        this.offsetX = var2;
        this.offsetY = var3;
        this.offsetZ = var4;
        this.gui3d = var5;
        this.rotateVariants = var6;
        this.elements = var7;
    }

    public BakedModel bake(BlockModelDefinition__Variant var1) {
        ModelRotation var2 = var1.getRotation();
        String var3 = var1.getParent();
        String var4 = var1.getName();
        BakedModel var5 = new BakedModel(var3 + "_" + var4, this.ambientOcclusion, this.offsetX, this.offsetY, this.offsetZ, this.gui3d);

        for (BlockElement var7 : this.elements) {
            var7.bake(var5, var2);
        }

        if (var2 != ModelRotation.X0_Y0) {
            var5.bakeFaces(new Vector3d(0.5, 0.5, 0.5), var2.getRotationVector(), !this.rotateVariants);
        } else if (!this.rotateVariants) {
            var5.calculateTextureCoords();
        }

        return var5;
    }
}

