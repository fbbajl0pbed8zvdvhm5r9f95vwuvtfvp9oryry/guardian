package net.minecraft.client.render.model.entity;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class GhastModel extends Model {
    private final ModelPart body;
    private final ModelPart[] tentacles = new ModelPart[9];

    public GhastModel() {
        int i = -16;
        this.body = new ModelPart(this, 0, 0);
        this.body.addBox(-8.0F, -8.0F, -8.0F, 16, 16, 16);
        this.body.y += 8.0F;
        Random random = new Random(1660L);

        for (int j = 0; j < this.tentacles.length; j++) {
            this.tentacles[j] = new ModelPart(this, 0, 0);
            float f = ((j % 3 - j / 3 % 2 * 0.5F + 0.25F) / 2.0F * 2.0F - 1.0F) * 5.0F;
            float g = (j / 3 / 2.0F * 2.0F - 1.0F) * 5.0F;
            int k = random.nextInt(7) + 8;
            this.tentacles[j].addBox(-1.0F, 0.0F, -1.0F, 2, k, 2);
            this.tentacles[j].x = f;
            this.tentacles[j].z = g;
            this.tentacles[j].y = 15.0F;
        }
    }

    @Override
    public void setupAnimation(float f, float g, float h, float i, float j, float k, Entity entity) {
        for (int l = 0; l < this.tentacles.length; l++) {
            this.tentacles[l].rotationX = 0.2F * MathHelper.sin(h * 0.3F + l) + 0.4F;
        }
    }

    @Override
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        this.setupAnimation(f, g, h, i, j, k, entity);
        GlStateManager.m_55305366();
        GlStateManager.m_36201038(0.0F, 0.6F, 0.0F);
        this.body.render(k);

        for (ModelPart modelPart : this.tentacles) {
            modelPart.render(k);
        }

        GlStateManager.m_23590488();
    }
}

