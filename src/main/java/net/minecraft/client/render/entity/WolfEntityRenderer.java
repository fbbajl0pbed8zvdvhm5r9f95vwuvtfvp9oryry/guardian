package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class WolfEntityRenderer extends MobEntityRenderer {
    private static final Identifier WOLF_TEX = new Identifier("textures/entity/wolf/wolf.png");
    private static final Identifier WOLF_TAME = new Identifier("textures/entity/wolf/wolf_tame.png");
    private static final Identifier WOLF_ANGRY = new Identifier("textures/entity/wolf/wolf_angry.png");
    private static final Identifier field_6540 = new Identifier("textures/entity/wolf/wolf_collar.png");

    public WolfEntityRenderer(EntityModel var1, EntityModel var2, float var3) {
        super(var1, var3);
        this.method_5770(var2);
    }

    protected float method_5783(WolfEntity var1, float var2) {
        return var1.method_2882();
    }

    protected int method_4355(WolfEntity var1, int var2, float var3) {
        if (var2 == 0 && var1.method_2881()) {
            float var6 = var1.getBrightnessAtEyes(var3) * var1.method_2879(var3);
            this.bindTexture(WOLF_TEX);
            GL11.glColor3f(var6, var6, var6);
            return 1;
        } else if (var2 == 1 && var1.isTamed()) {
            this.bindTexture(field_6540);
            float var4 = 1.0F;
            int var5 = var1.method_4528();
            GL11.glColor3f(var4 * SheepEntity.field_3706[var5][0], var4 * SheepEntity.field_3706[var5][1], var4 * SheepEntity.field_3706[var5][2]);
            return 1;
        } else {
            return -1;
        }
    }

    protected Identifier getTexture(WolfEntity var1) {
        if (var1.isTamed()) {
            return WOLF_TAME;
        } else {
            return var1.isAngry() ? WOLF_ANGRY : WOLF_TEX;
        }
    }
}

