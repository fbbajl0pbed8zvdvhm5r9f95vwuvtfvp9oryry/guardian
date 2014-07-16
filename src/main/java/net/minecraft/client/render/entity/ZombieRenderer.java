package net.minecraft.client.render.entity;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.layer.EntityRenderLayer;
import net.minecraft.client.render.entity.layer.ItemInHandLayer;
import net.minecraft.client.render.entity.layer.WornSkullLayer;
import net.minecraft.client.render.entity.layer.ZombieVillagerArmorLayer;
import net.minecraft.client.render.model.entity.HumanoidModel;
import net.minecraft.client.render.model.entity.ZombieModel;
import net.minecraft.client.render.model.entity.ZombieVillagerModel;
import net.minecraft.entity.living.mob.monster.ZombieEntity;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class ZombieRenderer extends UndeadMobRenderer {
    private static final Identifier ZOMBIE_LOCATION = new Identifier("textures/entity/zombie/zombie.png");
    private static final Identifier ZOMBIE_VILLAGER_LOCATION = new Identifier("textures/entity/zombie/zombie_villager.png");
    private final HumanoidModel zombieModel;
    private final ZombieVillagerModel zombieVillagerModel;
    private final List zombieVillagerModel2;
    private final List zombieVillagerModel3;

    public ZombieRenderer(EntityRenderDispatcher var1) {
        super(var1, new ZombieModel(), 0.5F, 1.0F);
        EntityRenderLayer var2 = (EntityRenderLayer)this.layers.get(0);
        this.zombieModel = this.model;
        this.zombieVillagerModel = new ZombieVillagerModel();
        this.addLayer(new ItemInHandLayer(this));
        ZombieRenderer__89382189 var3 = new ZombieRenderer__89382189(this, this);
        this.addLayer(var3);
        this.zombieVillagerModel3 = Lists.newArrayList(this.layers);
        if (var2 instanceof WornSkullLayer) {
            this.removeLayer(var2);
            this.addLayer(new WornSkullLayer(this.zombieVillagerModel.head));
        }

        this.removeLayer(var3);
        this.addLayer(new ZombieVillagerArmorLayer(this));
        this.zombieVillagerModel2 = Lists.newArrayList(this.layers);
    }

    public void render(ZombieEntity var1, double var2, double var4, double var6, float var8, float var9) {
        this.updateModels(var1);
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTextureLocation(ZombieEntity var1) {
        return var1.isVillager() ? ZOMBIE_VILLAGER_LOCATION : ZOMBIE_LOCATION;
    }

    private void updateModels(ZombieEntity var1) {
        if (var1.isVillager()) {
            this.model = this.zombieVillagerModel;
            this.layers = this.zombieVillagerModel2;
        } else {
            this.model = this.zombieModel;
            this.layers = this.zombieVillagerModel3;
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

