package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.Unit;

@Environment(EnvType.CLIENT)
public class class_11912 extends Model<Unit> {
    public class_11912(ModelPart modelPart) {
        super(modelPart, RenderLayer::getEntityCutoutNoCull);
    }
}

