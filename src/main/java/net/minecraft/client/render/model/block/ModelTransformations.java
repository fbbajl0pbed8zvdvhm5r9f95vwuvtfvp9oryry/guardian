package net.minecraft.client.render.model.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ModelTransformations {
    public static final ModelTransformations NONE = new ModelTransformations(
        ModelTransformation.NONE, ModelTransformation.NONE, ModelTransformation.NONE, ModelTransformation.NONE
    );
    public final ModelTransformation thirdPerson;
    public final ModelTransformation firstPerson;
    public final ModelTransformation head;
    public final ModelTransformation gui;

    public ModelTransformations(ModelTransformation var1, ModelTransformation var2, ModelTransformation var3, ModelTransformation var4) {
        this.thirdPerson = var1;
        this.firstPerson = var2;
        this.head = var3;
        this.gui = var4;
    }
}

