package net.minecraft.client.render.model.block.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.Entity;

@Environment(EnvType.CLIENT)
public class DragonSkullModel extends Model {
    private final ModelPart head;
    private final ModelPart jaw;

    public DragonSkullModel(float f) {
        this.textureWidth = 256;
        this.textureHeight = 256;
        this.setTexturePos("body.body", 0, 0);
        this.setTexturePos("wing.skin", -56, 88);
        this.setTexturePos("wingtip.skin", -56, 144);
        this.setTexturePos("rearleg.main", 0, 0);
        this.setTexturePos("rearfoot.main", 112, 0);
        this.setTexturePos("rearlegtip.main", 196, 0);
        this.setTexturePos("head.upperhead", 112, 30);
        this.setTexturePos("wing.bone", 112, 88);
        this.setTexturePos("head.upperlip", 176, 44);
        this.setTexturePos("jaw.jaw", 176, 65);
        this.setTexturePos("frontleg.main", 112, 104);
        this.setTexturePos("wingtip.bone", 112, 136);
        this.setTexturePos("frontfoot.main", 144, 104);
        this.setTexturePos("neck.box", 192, 104);
        this.setTexturePos("frontlegtip.main", 226, 138);
        this.setTexturePos("body.scale", 220, 53);
        this.setTexturePos("head.scale", 0, 0);
        this.setTexturePos("neck.scale", 48, 0);
        this.setTexturePos("head.nostril", 112, 0);
        float g = -16.0F;
        this.head = new ModelPart(this, "head");
        this.head.m_04063686("upperlip", -6.0F, -1.0F, -24.0F, 12, 5, 16);
        this.head.m_04063686("upperhead", -8.0F, -8.0F, -10.0F, 16, 16, 16);
        this.head.flipped = true;
        this.head.m_04063686("scale", -5.0F, -12.0F, -4.0F, 2, 4, 6);
        this.head.m_04063686("nostril", -5.0F, -3.0F, -22.0F, 2, 2, 4);
        this.head.flipped = false;
        this.head.m_04063686("scale", 3.0F, -12.0F, -4.0F, 2, 4, 6);
        this.head.m_04063686("nostril", 3.0F, -3.0F, -22.0F, 2, 2, 4);
        this.jaw = new ModelPart(this, "jaw");
        this.jaw.setPos(0.0F, 4.0F, -8.0F);
        this.jaw.m_04063686("jaw", -6.0F, 0.0F, -16.0F, 12, 4, 16);
        this.head.addChild(this.jaw);
    }

    @Override
    public void render(Entity entity, float f, float g, float h, float i, float j, float k) {
        this.jaw.rotationX = (float)(Math.sin(f * (float) Math.PI * 0.2F) + 1.0) * 0.2F;
        this.head.rotationY = i * (float) (Math.PI / 180.0);
        this.head.rotationX = j * (float) (Math.PI / 180.0);
        GlStateManager.translate(0.0F, -0.374375F, 0.0F);
        GlStateManager.scale(0.75F, 0.75F, 0.75F);
        this.head.render(k);
    }
}

