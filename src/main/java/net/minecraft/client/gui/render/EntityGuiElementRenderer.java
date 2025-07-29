package net.minecraft.client.gui.render;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.render.state.special.EntityGuiElementRenderState;
import net.minecraft.client.render.DiffuseLighting;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderManager;
import net.minecraft.client.render.entity.command.EntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Quaternionf;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class EntityGuiElementRenderer extends SpecialGuiElementRenderer<EntityGuiElementRenderState> {
    private final EntityRenderManager entityRenderDispatcher;
    private final EntityRenderDispatcher renderCommandRenderer;

    public EntityGuiElementRenderer(
        VertexConsumerProvider.Immediate vertexConsumers, EntityRenderManager entityRenderDispatcher, EntityRenderDispatcher renderCommandRenderer
    ) {
        super(vertexConsumers);
        this.entityRenderDispatcher = entityRenderDispatcher;
        this.renderCommandRenderer = renderCommandRenderer;
    }

    @Override
    public Class<EntityGuiElementRenderState> getElementClass() {
        return EntityGuiElementRenderState.class;
    }

    protected void render(EntityGuiElementRenderState entityGuiElementRenderState, MatrixStack matrixStack) {
        MinecraftClient.getInstance().gameRenderer.getDiffuseLighting().setShaderLights(DiffuseLighting.Type.ENTITY_IN_UI);
        Vector3f vector3f = entityGuiElementRenderState.translation();
        matrixStack.translate(vector3f.x, vector3f.y, vector3f.z);
        matrixStack.multiply(entityGuiElementRenderState.rotation());
        Quaternionf quaternionf = entityGuiElementRenderState.overrideCameraAngle();
        if (quaternionf != null) {
            this.entityRenderDispatcher.setRotation(quaternionf.conjugate(new Quaternionf()).rotateY((float) Math.PI));
        }

        this.entityRenderDispatcher.render(entityGuiElementRenderState.renderState(), 0.0, 0.0, 0.0, matrixStack, this.renderCommandRenderer.getQueue());
        this.renderCommandRenderer.render();
    }

    @Override
    protected float getYOffset(int height, int windowScaleFactor) {
        return height / 2.0F;
    }

    @Override
    protected String getName() {
        return "entity";
    }
}

