package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.model.AbstractZombieModel;
import net.minecraft.client.render.entity.model.BiPedModel;
import net.minecraft.client.render.entity.model.ZombieVillagerEntityModel;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.mob.ZombiePigmanEntity;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class ZombieBaseEntityRenderer extends BipedEntityRenderer {
    private static final Identifier field_6541 = new Identifier("textures/entity/zombie_pigman.png");
    private static final Identifier ZOMBIE = new Identifier("textures/entity/zombie/zombie.png");
    private static final Identifier ZOMBIE_VILLAGER = new Identifier("textures/entity/zombie/zombie_villager.png");
    private BiPedModel field_5219;
    private ZombieVillagerEntityModel field_5220;
    protected BiPedModel field_5215;
    protected BiPedModel field_5216;
    protected BiPedModel field_5217;
    protected BiPedModel field_5218;
    private int field_5221 = 1;

    public ZombieBaseEntityRenderer() {
        super(new AbstractZombieModel(), 0.5F, 1.0F);
        this.field_5219 = this.bipedModel;
        this.field_5220 = new ZombieVillagerEntityModel();
    }

    @Override
    protected void method_4330() {
        this.field_5193 = new AbstractZombieModel(1.0F, true);
        this.field_5194 = new AbstractZombieModel(0.5F, true);
        this.field_5215 = this.field_5193;
        this.field_5216 = this.field_5194;
        this.field_5217 = new ZombieVillagerEntityModel(1.0F, 0.0F, true);
        this.field_5218 = new ZombieVillagerEntityModel(0.5F, 0.0F, true);
    }

    protected int method_4360(ZombieEntity var1, int var2, float var3) {
        this.method_4356(var1);
        return super.method_1564(var1, var2, var3);
    }

    public void render(ZombieEntity var1, double var2, double var4, double var6, float var8, float var9) {
        this.method_4356(var1);
        super.render(var1, var2, var4, var6, var8, var9);
    }

    protected Identifier getTexture(ZombieEntity var1) {
        if (var1 instanceof ZombiePigmanEntity) {
            return field_6541;
        } else {
            return var1.isVillager() ? ZOMBIE_VILLAGER : ZOMBIE;
        }
    }

    protected void method_4358(ZombieEntity var1, float var2) {
        this.method_4356(var1);
        super.method_1569(var1, var2);
    }

    private void method_4356(ZombieEntity var1) {
        if (var1.isVillager()) {
            if (this.field_5221 != this.field_5220.method_4274()) {
                this.field_5220 = new ZombieVillagerEntityModel();
                this.field_5221 = this.field_5220.method_4274();
                this.field_5217 = new ZombieVillagerEntityModel(1.0F, 0.0F, true);
                this.field_5218 = new ZombieVillagerEntityModel(0.5F, 0.0F, true);
            }

            this.model = this.field_5220;
            this.field_5193 = this.field_5217;
            this.field_5194 = this.field_5218;
        } else {
            this.model = this.field_5219;
            this.field_5193 = this.field_5215;
            this.field_5194 = this.field_5216;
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

