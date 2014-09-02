package net.minecraft.client.render.entity;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4827;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.HeadFeatureRenderer;
import net.minecraft.client.render.entity.feature.HeldItemRenderer;
import net.minecraft.client.render.entity.feature.ZombieVillagerArmorRenderer;
import net.minecraft.client.render.entity.model.AbstractZombieModel;
import net.minecraft.client.render.entity.model.BiPedModel;
import net.minecraft.client.render.entity.model.ZombieVillagerEntityModel;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class ZombieBaseEntityRenderer extends BipedEntityRenderer {
    private static final Identifier ZOMBIE = new Identifier("textures/entity/zombie/zombie.png");
    private static final Identifier ZOMBIE_VILLAGER = new Identifier("textures/entity/zombie/zombie_villager.png");
    private final BiPedModel field_5219;
    private final ZombieVillagerEntityModel field_5220;
    private final List field_11139;
    private final List field_11140;

    public ZombieBaseEntityRenderer(EntityRenderDispatcher var1) {
        super(var1, new AbstractZombieModel(), 0.5F, 1.0F);
        FeatureRenderer var2 = (FeatureRenderer)this.features.get(0);
        this.field_5219 = this.bipedModel;
        this.field_5220 = new ZombieVillagerEntityModel();
        this.addFeature(new HeldItemRenderer(this));
        class_4827 var3 = new class_4827(this, this);
        this.addFeature(var3);
        this.field_11140 = Lists.newArrayList(this.features);
        if (var2 instanceof HeadFeatureRenderer) {
            this.removeFeature(var2);
            this.addFeature(new HeadFeatureRenderer(this.field_5220.head));
        }

        this.removeFeature(var3);
        this.addFeature(new ZombieVillagerArmorRenderer(this));
        this.field_11139 = Lists.newArrayList(this.features);
    }

    public void render(ZombieEntity var1, double var2, double var4, double var6, float var8, float var9) {
        this.method_4356(var1);
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTexture(ZombieEntity var1) {
        return var1.isVillager() ? ZOMBIE_VILLAGER : ZOMBIE;
    }

    private void method_4356(ZombieEntity var1) {
        if (var1.isVillager()) {
            this.model = this.field_5220;
            this.features = this.field_11139;
        } else {
            this.model = this.field_5219;
            this.features = this.field_11140;
        }

        this.bipedModel = (BiPedModel)this.model;
    }

    protected void method_5777(ZombieEntity var1, float var2, float var3, float var4) {
        if (var1.getConversionType()) {
            var3 += (float)(Math.cos(var1.ticksAlive * 3.25) * Math.PI * 0.25);
        }

        super.method_5777(var1, var2, var3, var4);
    }
}

