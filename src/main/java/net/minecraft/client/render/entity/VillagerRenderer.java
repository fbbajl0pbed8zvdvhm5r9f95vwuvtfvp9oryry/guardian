package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.VillagerModel;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class VillagerRenderer extends MobRenderer {
    private static final Identifier VILLAGER_LOCATION = new Identifier("textures/entity/villager/villager.png");
    private static final Identifier FARMER_LOCATION = new Identifier("textures/entity/villager/farmer.png");
    private static final Identifier LIBRARIAN_LOCATION = new Identifier("textures/entity/villager/librarian.png");
    private static final Identifier PRIEST_LOCATION = new Identifier("textures/entity/villager/priest.png");
    private static final Identifier BLACKSMITH_LOCATION = new Identifier("textures/entity/villager/smith.png");
    private static final Identifier BUTCHER_LOCATION = new Identifier("textures/entity/villager/butcher.png");
    protected VillagerModel model = (VillagerModel)this.model;

    public VillagerRenderer() {
        super(new VillagerModel(0.0F), 0.5F);
    }

    protected int bindTexture(VillagerEntity var1, int var2, float var3) {
        return -1;
    }

    public void render(VillagerEntity var1, double var2, double var4, double var6, float var8, float var9) {
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTextureLocation(VillagerEntity var1) {
        switch (var1.getProfession()) {
            case 0:
                return FARMER_LOCATION;
            case 1:
                return LIBRARIAN_LOCATION;
            case 2:
                return PRIEST_LOCATION;
            case 3:
                return BLACKSMITH_LOCATION;
            case 4:
                return BUTCHER_LOCATION;
            default:
                return VILLAGER_LOCATION;
        }
    }

    protected void renderMore(VillagerEntity var1, float var2) {
        super.renderMore(var1, var2);
    }

    protected void applyScale(VillagerEntity var1, float var2) {
        float var3 = 0.9375F;
        if (var1.getBreedingAge() < 0) {
            var3 = (float)(var3 * 0.5);
            this.shadowSize = 0.25F;
        } else {
            this.shadowSize = 0.5F;
        }

        GL11.glScalef(var3, var3, var3);
    }
}

