package net.minecraft.client.render.entity;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.entity.layer.EndermanCarriedBlockLayer;
import net.minecraft.client.render.entity.layer.EndermanEyesLayer;
import net.minecraft.client.render.model.entity.EndermanModel;
import net.minecraft.entity.living.mob.monster.EndermanEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class EndermanRenderer extends MobRenderer {
    private static final Identifier ENDERMAN_LOCATION = new Identifier("textures/entity/enderman/enderman.png");
    private EndermanModel model;
    private Random random = new Random();

    public EndermanRenderer(EntityRenderDispatcher var1) {
        super(var1, new EndermanModel(0.0F), 0.5F);
        this.model = (EndermanModel)super.model;
        this.addLayer(new EndermanEyesLayer(this));
        this.addLayer(new EndermanCarriedBlockLayer(this));
    }

    public void render(EndermanEntity var1, double var2, double var4, double var6, float var8, float var9) {
        this.model.carryingBlock = var1.getCarriedBlock().getBlock().getMaterial() != Material.AIR;
        this.model.angry = var1.isAngry();
        if (var1.isAngry()) {
            double var10 = 0.02;
            var2 += this.random.nextGaussian() * var10;
            var6 += this.random.nextGaussian() * var10;
        }

        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTextureLocation(EndermanEntity var1) {
        return ENDERMAN_LOCATION;
    }
}

