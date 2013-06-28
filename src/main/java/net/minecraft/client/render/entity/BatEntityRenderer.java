package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.model.BatEntityModel;
import net.minecraft.entity.passive.BatEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class BatEntityRenderer extends MobEntityRenderer {
    private static final Identifier TEXTURE = new Identifier("textures/entity/bat.png");
    private int field_5191 = ((BatEntityModel)this.model).method_4267();

    public BatEntityRenderer() {
        super(new BatEntityModel(), 0.25F);
    }

    public void render(BatEntity var1, double var2, double var4, double var6, float var8, float var9) {
        int var10 = ((BatEntityModel)this.model).method_4267();
        if (var10 != this.field_5191) {
            this.field_5191 = var10;
            this.model = new BatEntityModel();
        }

        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTexture(BatEntity var1) {
        return TEXTURE;
    }

    protected void scale(BatEntity var1, float var2) {
        GL11.glScalef(0.35F, 0.35F, 0.35F);
    }

    protected void method_4324(BatEntity var1, double var2, double var4, double var6) {
        super.method_5772(var1, var2, var4, var6);
    }

    protected void method_5777(BatEntity var1, float var2, float var3, float var4) {
        if (!var1.isRoosting()) {
            GL11.glTranslatef(0.0F, MathHelper.cos(var2 * 0.3F) * 0.1F, 0.0F);
        } else {
            GL11.glTranslatef(0.0F, -0.1F, 0.0F);
        }

        super.method_5777(var1, var2, var3, var4);
    }
}

