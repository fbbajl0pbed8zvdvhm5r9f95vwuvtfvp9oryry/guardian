package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.ItemInHandLayer;
import net.minecraft.client.render.entity.layer.WornSkullLayer;
import net.minecraft.client.render.model.entity.HumanoidModel;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.mob.MobEntity;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class UndeadMobRenderer extends MobRenderer {
    private static final Identifier STEVE_LOCATION = new Identifier("textures/entity/steve.png");
    protected HumanoidModel model;
    protected float size;

    public UndeadMobRenderer(EntityRenderDispatcher var1, HumanoidModel var2, float var3) {
        this(var1, var2, var3, 1.0F);
        this.addLayer(new ItemInHandLayer(this));
    }

    public UndeadMobRenderer(EntityRenderDispatcher var1, HumanoidModel var2, float var3, float var4) {
        super(var1, var2, var3);
        this.model = var2;
        this.size = var4;
        this.addLayer(new WornSkullLayer(this.dispatcher, var2.head));
    }

    @Override
    public void render(MobEntity var1, double var2, double var4, double var6, float var8, float var9) {
        double var10 = var4 - var1.eyeHeight;
        if (var1.isSneaking()) {
            var10 -= 0.125;
        }

        super.render(var1, var2, var10, var6, var8, var9);
    }

    protected Identifier getTextureLocation(MobEntity var1) {
        return STEVE_LOCATION;
    }

    @Override
    public void glTranslate() {
        GL11.glTranslatef(0.0F, 0.1875F, 0.0F);
    }
}

