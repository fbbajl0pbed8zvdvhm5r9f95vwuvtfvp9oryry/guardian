package net.minecraft.client.render.entity;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.entity.layer.EndermanCarriedBlockLayer;
import net.minecraft.client.render.entity.layer.EndermanEyesLayer;
import net.minecraft.client.render.model.entity.EndermanModel;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.mob.monster.EndermanEntity;

@Environment(EnvType.CLIENT)
public class EndermanRenderer extends MobRenderer {
    private static final Identifier ENDERMAN_LOCATION = new Identifier("textures/entity/enderman/enderman.png");
    private EndermanModel model;
    private Random random = new Random();
    private EndermanEyesLayer f_55248983 = new EndermanEyesLayer(this);
    private EndermanCarriedBlockLayer f_99235922 = new EndermanCarriedBlockLayer(this);

    public EndermanRenderer(EntityRenderDispatcher var1) {
        super(var1, new EndermanModel(0.0F), 0.5F);
        this.model = (EndermanModel)super.model;
    }

    public void render(EndermanEntity var1, double var2, double var4, double var6, float var8, float var9) {
        this.model.carryingBlock = var1.getCarriedBlock().getMaterial() != Material.AIR;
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

    protected void renderLayers(EndermanEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        super.renderLayers(var1, var2, var3, var4, var5, var6, var7, var8);
        this.f_99235922.render(var1, var2, var3, var4, var5, var6, var7, var8);
        this.f_55248983.render(var1, var2, var3, var4, var5, var6, var7, var8);
    }
}

