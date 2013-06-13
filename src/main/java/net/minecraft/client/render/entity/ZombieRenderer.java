package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.entity.HumanoidModel;
import net.minecraft.client.render.model.entity.ZombieModel;
import net.minecraft.client.render.model.entity.ZombieVillagerModel;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.mob.monster.ZombieEntity;
import net.minecraft.entity.living.mob.monster.ZombiePigmanEntity;

@Environment(EnvType.CLIENT)
public class ZombieRenderer extends UndeadMobRenderer {
    private static final Identifier ZOMBIE_PIGMAN_LOCATION = new Identifier("textures/entity/zombie_pigman.png");
    private static final Identifier ZOMBIE_LOCATION = new Identifier("textures/entity/zombie/zombie.png");
    private static final Identifier ZOMBIE_VILLAGER_LOCATION = new Identifier("textures/entity/zombie/zombie_villager.png");
    private HumanoidModel zombieModel;
    private ZombieVillagerModel zombieVillagerModel;
    protected HumanoidModel zombieModel1;
    protected HumanoidModel zombieModel2;
    protected HumanoidModel zombieVillagerModel2;
    protected HumanoidModel zombieVillagerModel3;
    private int modelNumber = 1;

    public ZombieRenderer() {
        super(new ZombieModel(), 0.5F, 1.0F);
        this.zombieModel = this.model;
        this.zombieVillagerModel = new ZombieVillagerModel();
    }

    @Override
    protected void initModels() {
        this.model1 = new ZombieModel(1.0F, true);
        this.model2 = new ZombieModel(0.5F, true);
        this.zombieModel1 = this.model1;
        this.zombieModel2 = this.model2;
        this.zombieVillagerModel2 = new ZombieVillagerModel(1.0F, 0.0F, true);
        this.zombieVillagerModel3 = new ZombieVillagerModel(0.5F, 0.0F, true);
    }

    protected int bindTexture(ZombieEntity var1, int var2, float var3) {
        this.updateModels(var1);
        return super.bindTexture(var1, var2, var3);
    }

    public void render(ZombieEntity var1, double var2, double var4, double var6, float var8, float var9) {
        this.updateModels(var1);
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTextureLocation(ZombieEntity var1) {
        if (var1 instanceof ZombiePigmanEntity) {
            return ZOMBIE_PIGMAN_LOCATION;
        } else {
            return var1.isVillager() ? ZOMBIE_VILLAGER_LOCATION : ZOMBIE_LOCATION;
        }
    }

    protected void renderMore(ZombieEntity var1, float var2) {
        this.updateModels(var1);
        super.renderMore(var1, var2);
    }

    private void updateModels(ZombieEntity var1) {
        if (var1.isVillager()) {
            if (this.modelNumber != this.zombieVillagerModel.maxHands()) {
                this.zombieVillagerModel = new ZombieVillagerModel();
                this.modelNumber = this.zombieVillagerModel.maxHands();
                this.zombieVillagerModel2 = new ZombieVillagerModel(1.0F, 0.0F, true);
                this.zombieVillagerModel3 = new ZombieVillagerModel(0.5F, 0.0F, true);
            }

            this.model = this.zombieVillagerModel;
            this.model1 = this.zombieVillagerModel2;
            this.model2 = this.zombieVillagerModel3;
        } else {
            this.model = this.zombieModel;
            this.model1 = this.zombieModel1;
            this.model2 = this.zombieModel2;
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

