package net.minecraft.client.render.entity;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.entity.feature.EndermanEyesFeatureRenderer;
import net.minecraft.client.render.entity.feature.EndermanHeldBlockFeatureRenderer;
import net.minecraft.client.render.entity.model.EndermanEntityModel;
import net.minecraft.entity.mob.EndermanEntity;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class EndermanEntityRenderer extends MobEntityRenderer {
    private static final Identifier TEXTURE = new Identifier("textures/entity/enderman/enderman.png");
    private EndermanEntityModel endermanModel;
    private Random random = new Random();

    public EndermanEntityRenderer(EntityRenderDispatcher var1) {
        super(var1, new EndermanEntityModel(0.0F), 0.5F);
        this.endermanModel = (EndermanEntityModel)super.model;
        this.addFeature(new EndermanEyesFeatureRenderer(this));
        this.addFeature(new EndermanHeldBlockFeatureRenderer(this));
    }

    public void render(EndermanEntity var1, double var2, double var4, double var6, float var8, float var9) {
        this.endermanModel.carryingBlock = var1.getCarriedBlock().getBlock().getMaterial() != Material.AIR;
        this.endermanModel.angry = var1.isAngry();
        if (var1.isAngry()) {
            double var10 = 0.02;
            var2 += this.random.nextGaussian() * var10;
            var6 += this.random.nextGaussian() * var10;
        }

        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTexture(EndermanEntity var1) {
        return TEXTURE;
    }
}

