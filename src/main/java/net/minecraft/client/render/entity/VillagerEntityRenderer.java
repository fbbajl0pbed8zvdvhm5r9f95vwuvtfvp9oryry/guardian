package net.minecraft.client.render.entity;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.feature.HeadFeatureRenderer;
import net.minecraft.client.render.entity.model.VillagerEntityModel;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class VillagerEntityRenderer extends MobEntityRenderer {
    private static final Identifier UNEMPLOYED = new Identifier("textures/entity/villager/villager.png");
    private static final Identifier FARMER = new Identifier("textures/entity/villager/farmer.png");
    private static final Identifier LIBRARIAN = new Identifier("textures/entity/villager/librarian.png");
    private static final Identifier PRIEST = new Identifier("textures/entity/villager/priest.png");
    private static final Identifier BLACKSMITH = new Identifier("textures/entity/villager/smith.png");
    private static final Identifier BUTCHER = new Identifier("textures/entity/villager/butcher.png");

    public VillagerEntityRenderer(EntityRenderDispatcher var1) {
        super(var1, new VillagerEntityModel(0.0F), 0.5F);
        this.addFeature(new HeadFeatureRenderer(this.getModel().field_1557));
    }

    public VillagerEntityModel getModel() {
        return (VillagerEntityModel)super.getModel();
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

    protected void scale(VillagerEntity var1, float var2) {
        float var3 = 0.9375F;
        if (var1.age() < 0) {
            var3 = (float)(var3 * 0.5);
            this.shadowSize = 0.25F;
        } else {
            this.shadowSize = 0.5F;
        }

        GlStateManager.scale(var3, var3, var3);
    }
}

