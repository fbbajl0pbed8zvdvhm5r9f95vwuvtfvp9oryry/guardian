package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.block.entity.EnderCrystalModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.EnderCrystalEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class EnderCrystalRenderer extends EntityRenderer {
    private static final Identifier ENDER_CRYSTAL_LOCATION = new Identifier("textures/entity/endercrystal/endercrystal.png");
    private Model model = new EnderCrystalModel(0.0F, true);

    public EnderCrystalRenderer(EntityRenderDispatcher var1) {
        super(var1);
        this.shadowSize = 0.5F;
    }

    public void render(EnderCrystalEntity var1, double var2, double var4, double var6, float var8, float var9) {
        float var10 = var1.renderTicks + var9;
        GlStateManager.pushMatrix();
        GlStateManager.translatef((float)var2, (float)var4, (float)var6);
        this.bindTexture(ENDER_CRYSTAL_LOCATION);
        float var11 = MathHelper.sin(var10 * 0.2F) / 2.0F + 0.5F;
        var11 = var11 * var11 + var11;
        this.model.render(var1, 0.0F, var10 * 3.0F, var11 * 0.2F, 0.0F, 0.0F, 0.0625F);
        GlStateManager.popMatrix();
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTextureLocation(EnderCrystalEntity var1) {
        return ENDER_CRYSTAL_LOCATION;
    }
}

