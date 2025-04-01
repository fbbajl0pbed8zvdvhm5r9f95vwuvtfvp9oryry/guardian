package net.minecraft.client.renderer.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.TurtleModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.state.TurtleRenderState;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.pets.PetTurtle;

@Environment(EnvType.CLIENT)
public class PetTurtleRenderer extends MobRenderer<PetTurtle, TurtleRenderState, TurtleModel> {
    private static final ResourceLocation TURTLE_LOCATION = ResourceLocation.withDefaultNamespace("textures/entity/turtle/big_sea_turtle.png");

    public PetTurtleRenderer(EntityRendererProvider.Context context) {
        super(context, new TurtleModel(context.bakeLayer(ModelLayers.TURTLE)), 0.7F);
    }

    public TurtleRenderState createRenderState() {
        return new TurtleRenderState();
    }

    public void extractRenderState(PetTurtle petTurtle, TurtleRenderState turtleRenderState, float f) {
        super.extractRenderState(petTurtle, turtleRenderState, f);
        turtleRenderState.isOnLand = !petTurtle.isInWater() && petTurtle.onGround();
    }

    public ResourceLocation getTextureLocation(TurtleRenderState turtleRenderState) {
        return TURTLE_LOCATION;
    }
}

