package net.minecraft.client.render.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.ConduitBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;

@Environment(EnvType.CLIENT)
public class ConduitRenderer extends BlockEntityRenderer<ConduitBlockEntity> {
    private static final Identifier BASE_LOCATION = new Identifier("textures/entity/conduit/base.png");
    private static final Identifier CAGE_LOCATION = new Identifier("textures/entity/conduit/cage.png");
    private static final Identifier WIND_LOCATION = new Identifier("textures/entity/conduit/wind.png");
    private static final Identifier WIND_VERTICAL_LOCATION = new Identifier("textures/entity/conduit/wind_vertical.png");
    private static final Identifier OPEN_EYE_LOCATION = new Identifier("textures/entity/conduit/open_eye.png");
    private static final Identifier CLOSED_EYE_LOCATION = new Identifier("textures/entity/conduit/closed_eye.png");
    private final Model baseModel = new ConduitRenderer.BaseModel();
    private final Model cageModel = new ConduitRenderer.CageModel();
    private final ConduitRenderer.WindModel windModel = new ConduitRenderer.WindModel();
    private final ConduitRenderer.EyeModel eyeModel = new ConduitRenderer.EyeModel();

    public void render(ConduitBlockEntity conduitBlockEntity, double d, double e, double f, float g, int i) {
        float h = conduitBlockEntity.age + g;
        if (!conduitBlockEntity.isActive()) {
            float j = conduitBlockEntity.getRotation(0.0F);
            this.bindTexture(BASE_LOCATION);
            GlStateManager.pushMatrix();
            GlStateManager.translatef((float)d + 0.5F, (float)e + 0.5F, (float)f + 0.5F);
            GlStateManager.rotatef(j, 0.0F, 1.0F, 0.0F);
            this.baseModel.render(null, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F);
            GlStateManager.popMatrix();
        } else if (conduitBlockEntity.isOpen()) {
            float k = conduitBlockEntity.getRotation(g) * (180.0F / (float)Math.PI);
            float l = MathHelper.sin(h * 0.1F) / 2.0F + 0.5F;
            l = l * l + l;
            this.bindTexture(CAGE_LOCATION);
            GlStateManager.disableCull();
            GlStateManager.pushMatrix();
            GlStateManager.translatef((float)d + 0.5F, (float)e + 0.3F + l * 0.2F, (float)f + 0.5F);
            GlStateManager.rotatef(k, 0.5F, 1.0F, 0.5F);
            this.cageModel.render(null, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F);
            GlStateManager.popMatrix();
            int m = 3;
            int n = conduitBlockEntity.age / 3 % ConduitRenderer.WindModel.partCount;
            this.windModel.setCurrentPart(n);
            int o = conduitBlockEntity.age / (3 * ConduitRenderer.WindModel.partCount) % 3;
            switch (o) {
                case 0:
                    this.bindTexture(WIND_LOCATION);
                    GlStateManager.pushMatrix();
                    GlStateManager.translatef((float)d + 0.5F, (float)e + 0.5F, (float)f + 0.5F);
                    this.windModel.render(null, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F);
                    GlStateManager.popMatrix();
                    GlStateManager.pushMatrix();
                    GlStateManager.translatef((float)d + 0.5F, (float)e + 0.5F, (float)f + 0.5F);
                    GlStateManager.scalef(0.875F, 0.875F, 0.875F);
                    GlStateManager.rotatef(180.0F, 1.0F, 0.0F, 0.0F);
                    GlStateManager.rotatef(180.0F, 0.0F, 0.0F, 1.0F);
                    this.windModel.render(null, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F);
                    GlStateManager.popMatrix();
                    break;
                case 1:
                    this.bindTexture(WIND_VERTICAL_LOCATION);
                    GlStateManager.pushMatrix();
                    GlStateManager.translatef((float)d + 0.5F, (float)e + 0.5F, (float)f + 0.5F);
                    GlStateManager.rotatef(90.0F, 1.0F, 0.0F, 0.0F);
                    this.windModel.render(null, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F);
                    GlStateManager.popMatrix();
                    GlStateManager.pushMatrix();
                    GlStateManager.translatef((float)d + 0.5F, (float)e + 0.5F, (float)f + 0.5F);
                    GlStateManager.scalef(0.875F, 0.875F, 0.875F);
                    GlStateManager.rotatef(180.0F, 1.0F, 0.0F, 0.0F);
                    GlStateManager.rotatef(180.0F, 0.0F, 0.0F, 1.0F);
                    this.windModel.render(null, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F);
                    GlStateManager.popMatrix();
                    break;
                case 2:
                    this.bindTexture(WIND_LOCATION);
                    GlStateManager.pushMatrix();
                    GlStateManager.translatef((float)d + 0.5F, (float)e + 0.5F, (float)f + 0.5F);
                    GlStateManager.rotatef(90.0F, 0.0F, 0.0F, 1.0F);
                    this.windModel.render(null, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F);
                    GlStateManager.popMatrix();
                    GlStateManager.pushMatrix();
                    GlStateManager.translatef((float)d + 0.5F, (float)e + 0.5F, (float)f + 0.5F);
                    GlStateManager.scalef(0.875F, 0.875F, 0.875F);
                    GlStateManager.rotatef(180.0F, 1.0F, 0.0F, 0.0F);
                    GlStateManager.rotatef(180.0F, 0.0F, 0.0F, 1.0F);
                    this.windModel.render(null, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F);
                    GlStateManager.popMatrix();
            }

            Entity entity = Minecraft.getInstance().getCamera();
            Vec2f vec2f = Vec2f.ZERO;
            if (entity != null) {
                vec2f = entity.getRotation();
            }

            this.bindTexture(OPEN_EYE_LOCATION);
            GlStateManager.pushMatrix();
            GlStateManager.translatef((float)d + 0.5F, (float)e + 0.3F + l * 0.2F, (float)f + 0.5F);
            GlStateManager.scalef(0.5F, 0.5F, 0.5F);
            GlStateManager.rotatef(-vec2f.y, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotatef(vec2f.x, 1.0F, 0.0F, 0.0F);
            GlStateManager.rotatef(180.0F, 0.0F, 0.0F, 1.0F);
            this.eyeModel.render(null, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.083333336F);
            GlStateManager.popMatrix();
        } else {
            float p = MathHelper.sin(h * 0.1F) / 2.0F + 0.5F;
            p = p * p + p;
            this.bindTexture(CAGE_LOCATION);
            GlStateManager.disableCull();
            GlStateManager.pushMatrix();
            GlStateManager.translatef((float)d + 0.5F, (float)e + 0.3F + p * 0.2F, (float)f + 0.5F);
            this.cageModel.render(null, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F);
            GlStateManager.popMatrix();
            Entity entity2 = Minecraft.getInstance().getCamera();
            Vec2f vec2f2 = Vec2f.ZERO;
            if (entity2 != null) {
                vec2f2 = entity2.getRotation();
            }

            this.bindTexture(CLOSED_EYE_LOCATION);
            GlStateManager.pushMatrix();
            GlStateManager.translatef((float)d + 0.5F, (float)e + 0.3F + p * 0.2F, (float)f + 0.5F);
            GlStateManager.scalef(0.5F, 0.5F, 0.5F);
            GlStateManager.rotatef(-vec2f2.y, 0.0F, 1.0F, 0.0F);
            GlStateManager.rotatef(vec2f2.x, 1.0F, 0.0F, 0.0F);
            GlStateManager.rotatef(180.0F, 0.0F, 0.0F, 1.0F);
            this.eyeModel.render(null, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.083333336F);
            GlStateManager.popMatrix();
        }

        super.render(conduitBlockEntity, d, e, f, g, i);
    }

    @Environment(EnvType.CLIENT)
    static class BaseModel extends Model {
        private final ModelPart part;

        public BaseModel() {
            this.textureWidth = 32;
            this.textureHeight = 16;
            this.part = new ModelPart(this, 0, 0);
            this.part.addBox(-3.0F, -3.0F, -3.0F, 6, 6, 6);
        }

        @Override
        public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
            this.part.render(k);
        }
    }

    @Environment(EnvType.CLIENT)
    static class CageModel extends Model {
        private final ModelPart part;

        public CageModel() {
            this.textureWidth = 32;
            this.textureHeight = 16;
            this.part = new ModelPart(this, 0, 0);
            this.part.addBox(-4.0F, -4.0F, -4.0F, 8, 8, 8);
        }

        @Override
        public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
            this.part.render(k);
        }
    }

    @Environment(EnvType.CLIENT)
    static class EyeModel extends Model {
        private final ModelPart part;

        public EyeModel() {
            this.textureWidth = 8;
            this.textureHeight = 8;
            this.part = new ModelPart(this, 0, 0);
            this.part.addBox(-4.0F, -4.0F, 0.0F, 8, 8, 0, 0.01F);
        }

        @Override
        public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
            this.part.render(k);
        }
    }

    @Environment(EnvType.CLIENT)
    static class WindModel extends Model {
        public static int partCount = 22;
        private final ModelPart[] parts = new ModelPart[partCount];
        private int currentPart;

        public WindModel() {
            this.textureWidth = 64;
            this.textureHeight = 1024;

            for (int i = 0; i < partCount; i++) {
                this.parts[i] = new ModelPart(this, 0, 32 * i);
                this.parts[i].addBox(-8.0F, -8.0F, -8.0F, 16, 16, 16);
            }
        }

        @Override
        public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
            this.parts[this.currentPart].render(k);
        }

        public void setCurrentPart(int i) {
            this.currentPart = i;
        }
    }
}

