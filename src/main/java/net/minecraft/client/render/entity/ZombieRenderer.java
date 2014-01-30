package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.ArmorLayer;
import net.minecraft.client.render.entity.layer.ZombieVillagerArmorLayer;
import net.minecraft.client.render.model.entity.HumanoidModel;
import net.minecraft.client.render.model.entity.ZombieModel;
import net.minecraft.client.render.model.entity.ZombieVillagerModel;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.mob.monster.ZombieEntity;

@Environment(EnvType.CLIENT)
public class ZombieRenderer extends UndeadMobRenderer {
    private static final Identifier ZOMBIE_LOCATION = new Identifier("textures/entity/zombie/zombie.png");
    private static final Identifier ZOMBIE_VILLAGER_LOCATION = new Identifier("textures/entity/zombie/zombie_villager.png");
    private HumanoidModel zombieModel;
    private ZombieVillagerModel zombieVillagerModel;
    protected ArmorLayer zombieArmorLayer;
    protected ZombieVillagerArmorLayer zombieVillagerArmorLayer = new ZombieVillagerArmorLayer(this);

    public ZombieRenderer(EntityRenderDispatcher var1) {
        super(var1, new ZombieModel(), 0.5F, 1.0F);
        this.zombieModel = this.model;
        this.zombieArmorLayer = this.armorLayer;
        this.zombieVillagerModel = new ZombieVillagerModel();
    }

    public void render(ZombieEntity var1, double var2, double var4, double var6, float var8, float var9) {
        this.updateModels(var1);
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTextureLocation(ZombieEntity var1) {
        return var1.isVillager() ? ZOMBIE_VILLAGER_LOCATION : ZOMBIE_LOCATION;
    }

    protected void renderLayers(ZombieEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        this.updateModels(var1);
        super.renderLayers(var1, var2, var3, var4, var5, var6, var7, var8);
    }

    private void updateModels(ZombieEntity var1) {
        if (var1.isVillager()) {
            this.model = this.zombieVillagerModel;
            this.armorLayer = this.zombieVillagerArmorLayer;
        } else {
            this.model = this.zombieModel;
            this.armorLayer = this.zombieArmorLayer;
        }

        this.model = (HumanoidModel)this.model;
    }

    protected void applyRotation(ZombieEntity var1, float var2, float var3, float var4) {
        if (var1.isConverting()) {
            var3 += (float)(Math.cos(var1.ticks * 3.25) * Math.PI * 0.25);
        }

        super.applyRotation(var1, var2, var3, var4);
    }
}

