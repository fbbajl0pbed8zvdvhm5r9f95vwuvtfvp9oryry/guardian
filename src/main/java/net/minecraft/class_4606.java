package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BlockRenderLayer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public abstract class class_4606<T extends Entity, M extends EntityModel<T>> extends FeatureRenderer<T, M> {
    public class_4606(FeatureRendererContext<T, M> featureRendererContext) {
        super(featureRendererContext);
    }

    @Override
    public void render(class_4587 lvt1, class_4597 lvt2, int i, T entity, float f, float g, float h, float j, float k, float l, float m) {
        class_4588 lvt12 = lvt2.getBuffer(BlockRenderLayer.method_23026(this.method_23193()));
        class_4608.method_23211(lvt12);
        this.getModel().method_22957(lvt1, lvt12, 15728640);
        lvt12.method_22923();
    }

    public abstract Identifier method_23193();
}

