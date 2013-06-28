package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.model.VillagerEntityModel;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class VillagerEntityRenderer extends MobEntityRenderer {
    private static final Identifier UNEMPLOYED = new Identifier("textures/entity/villager/villager.png");
    private static final Identifier FARMER = new Identifier("textures/entity/villager/farmer.png");
    private static final Identifier LIBRARIAN = new Identifier("textures/entity/villager/librarian.png");
    private static final Identifier PRIEST = new Identifier("textures/entity/villager/priest.png");
    private static final Identifier BLACKSMITH = new Identifier("textures/entity/villager/smith.png");
    private static final Identifier BUTCHER = new Identifier("textures/entity/villager/butcher.png");
    protected VillagerEntityModel field_2142 = (VillagerEntityModel)this.model;

    public VillagerEntityRenderer() {
        super(new VillagerEntityModel(0.0F), 0.5F);
    }

    protected int method_1609(VillagerEntity var1, int var2, float var3) {
        return -1;
    }

    public void render(VillagerEntity var1, double var2, double var4, double var6, float var8, float var9) {
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTexture(VillagerEntity var1) {
        switch (var1.profession()) {
            case 0:
                return FARMER;
            case 1:
                return LIBRARIAN;
            case 2:
                return PRIEST;
            case 3:
                return BLACKSMITH;
            case 4:
                return BUTCHER;
            default:
                return UNEMPLOYED;
        }
    }

    protected void method_1608(VillagerEntity var1, float var2) {
        super.method_5785(var1, var2);
    }

    protected void scale(VillagerEntity var1, float var2) {
        float var3 = 0.9375F;
        if (var1.age() < 0) {
            var3 = (float)(var3 * 0.5);
            this.shadowSize = 0.25F;
        } else {
            this.shadowSize = 0.5F;
        }

        GL11.glScalef(var3, var3, var3);
    }
}

