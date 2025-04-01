package net.minecraft.client.renderer.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.CatModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.layers.CatCollarLayer;
import net.minecraft.client.renderer.entity.state.CatRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.pets.PetCat;

@Environment(EnvType.CLIENT)
public class PetCatRenderer extends AgeableMobRenderer<PetCat, CatRenderState, CatModel> {
    public PetCatRenderer(EntityRendererProvider.Context context) {
        super(context, new CatModel(context.bakeLayer(ModelLayers.CAT)), new CatModel(context.bakeLayer(ModelLayers.CAT_BABY)), 0.4F);
        this.addLayer(new CatCollarLayer(this, context.getModelSet()));
    }

    public ResourceLocation getTextureLocation(CatRenderState catRenderState) {
        return catRenderState.texture;
    }

    public CatRenderState createRenderState() {
        return new CatRenderState();
    }

    public void extractRenderState(PetCat petCat, CatRenderState catRenderState, float f) {
        super.extractRenderState(petCat, catRenderState, f);
        catRenderState.texture = petCat.getVariant().value().assetInfo().texturePath();
        catRenderState.collarColor = petCat.isTame() ? petCat.getCollarColor() : null;
    }
}

