package net.minecraft.client.render.entity;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.entity.layer.EndermanCarriedBlockLayer;
import net.minecraft.client.render.entity.layer.EndermanEyesLayer;
import net.minecraft.client.render.model.entity.EndermanModel;
import net.minecraft.entity.living.mob.monster.EndermanEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class EndermanRenderer extends MobRenderer<EndermanEntity> {
    private static final Identifier ENDERMAN_LOCATION = new Identifier("textures/entity/enderman/enderman.png");
    private final Random random = new Random();

    public EndermanRenderer(EntityRenderDispatcher entityRenderDispatcher) {
        super(entityRenderDispatcher, new EndermanModel(0.0F), 0.5F);
        this.addLayer(new EndermanEyesLayer(this));
        this.addLayer(new EndermanCarriedBlockLayer(this));
    }

    public EndermanModel getModel() {
        return (EndermanModel)super.getModel();
    }

    public void render(EndermanEntity endermanEntity, double d, double e, double f, float g, float h) {
        BlockState blockState = endermanEntity.getCarriedBlock();
        EndermanModel endermanModel = this.getModel();
        endermanModel.carryingBlock = blockState != null;
        endermanModel.angry = endermanEntity.isAngry();
        if (endermanEntity.isAngry()) {
            double i = 0.02;
            d += this.random.nextGaussian() * 0.02;
            f += this.random.nextGaussian() * 0.02;
        }

        super.render(endermanEntity, d, e, f, g, h);
    }

    protected Identifier getTextureLocation(EndermanEntity endermanEntity) {
        return ENDERMAN_LOCATION;
    }
}

