package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.entity.mob.player.ClientPlayerEntity;
import net.minecraft.client.render.block.BlockRenderer;
import net.minecraft.client.render.model.entity.HumanoidModel;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class UndeadMobRenderer extends MobRenderer {
    protected HumanoidModel model;
    protected float size;
    protected HumanoidModel model1;
    protected HumanoidModel model2;
    private static final String[] MATERIALS = new String[]{"cloth", "chain", "iron", "diamond", "gold"};

    public UndeadMobRenderer(HumanoidModel var1, float var2) {
        this(var1, var2, 1.0F);
    }

    public UndeadMobRenderer(HumanoidModel var1, float var2, float var3) {
        super(var1, var2);
        this.model = var1;
        this.size = var3;
        this.initModels();
    }

    protected void initModels() {
        this.model1 = new HumanoidModel(1.0F);
        this.model2 = new HumanoidModel(0.5F);
    }

    @Override
    protected int bindTexture(MobEntity var1, int var2, float var3) {
        ItemStack var4 = var1.getArmor(3 - var2);
        if (var4 != null) {
            Item var5 = var4.getItem();
            if (var5 instanceof ArmorItem) {
                ArmorItem var6 = (ArmorItem)var5;
                this.bindTexture("/armor/" + MATERIALS[var6.material] + "_" + (var2 == 2 ? 2 : 1) + ".png");
                HumanoidModel var7 = var2 == 2 ? this.model2 : this.model1;
                var7.head.visible = var2 == 0;
                var7.hat.visible = var2 == 0;
                var7.body.visible = var2 == 1 || var2 == 2;
                var7.rightArm.visible = var2 == 1;
                var7.leftArm.visible = var2 == 1;
                var7.rightLeg.visible = var2 == 2 || var2 == 3;
                var7.leftLeg.visible = var2 == 2 || var2 == 3;
                this.setDecorationModel(var7);
                if (var7 != null) {
                    var7.attackAnimationProgress = this.model.attackAnimationProgress;
                }

                if (var7 != null) {
                    var7.riding = this.model.riding;
                }

                if (var7 != null) {
                    var7.isBaby = this.model.isBaby;
                }

                if (var4.hasEnchantments()) {
                    return 15;
                }

                return 1;
            }
        }

        return -1;
    }

    @Override
    public void render(MobEntity var1, double var2, double var4, double var6, float var8, float var9) {
        ItemStack var10 = var1.getDisplayItemInHand();
        this.model1.itemInRightHand = this.model2.itemInRightHand = this.model.itemInRightHand = var10 != null ? 1 : 0;
        this.model1.sneaking = this.model2.sneaking = this.model.sneaking = var1.isSneaking();
        double var11 = var4 - var1.eyeHeight;
        if (var1.isSneaking() && !(var1 instanceof ClientPlayerEntity)) {
            var11 -= 0.125;
        }

        super.render(var1, var2, var11, var6, var8, var9);
        this.model1.aimingBow = this.model2.aimingBow = this.model.aimingBow = false;
        this.model1.sneaking = this.model2.sneaking = this.model.sneaking = false;
        this.model1.itemInRightHand = this.model2.itemInRightHand = this.model.itemInRightHand = 0;
    }

    @Override
    protected void renderMore(MobEntity var1, float var2) {
        super.renderMore(var1, var2);
        ItemStack var3 = var1.getDisplayItemInHand();
        ItemStack var4 = var1.getArmor(3);
        if (var4 != null && var4.getItem().id < 256) {
            GL11.glPushMatrix();
            this.model.head.transform(0.0625F);
            if (BlockRenderer.isItem3d(Block.BY_ID[var4.id].getRenderType())) {
                float var5 = 0.625F;
                GL11.glTranslatef(0.0F, -0.25F, 0.0F);
                GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
                GL11.glScalef(var5, -var5, -var5);
            }

            this.dispatcher.itemInHandRenderer.render(var1, var4, 0);
            GL11.glPopMatrix();
        }

        if (var3 != null) {
            GL11.glPushMatrix();
            if (this.model.isBaby) {
                float var6 = 0.5F;
                GL11.glTranslatef(0.0F, 0.625F, 0.0F);
                GL11.glRotatef(-20.0F, -1.0F, 0.0F, 0.0F);
                GL11.glScalef(var6, var6, var6);
            }

            this.model.rightArm.transform(0.0625F);
            GL11.glTranslatef(-0.0625F, 0.4375F, 0.0625F);
            if (var3.id < 256 && BlockRenderer.isItem3d(Block.BY_ID[var3.id].getRenderType())) {
                float var10 = 0.5F;
                GL11.glTranslatef(0.0F, 0.1875F, -0.3125F);
                var10 *= 0.75F;
                GL11.glRotatef(20.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
                GL11.glScalef(var10, -var10, var10);
            } else if (var3.id == Item.BOW.id) {
                float var7 = 0.625F;
                GL11.glTranslatef(0.0F, 0.125F, 0.3125F);
                GL11.glRotatef(-20.0F, 0.0F, 1.0F, 0.0F);
                GL11.glScalef(var7, -var7, var7);
                GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            } else if (Item.BY_ID[var3.id].isHandheld()) {
                float var8 = 0.625F;
                if (Item.BY_ID[var3.id].shouldRotate()) {
                    GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
                    GL11.glTranslatef(0.0F, -0.125F, 0.0F);
                }

                GL11.glTranslatef(0.0F, 0.1875F, 0.0F);
                GL11.glScalef(var8, -var8, var8);
                GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            } else {
                float var9 = 0.375F;
                GL11.glTranslatef(0.25F, 0.1875F, -0.1875F);
                GL11.glScalef(var9, var9, var9);
                GL11.glRotatef(60.0F, 0.0F, 0.0F, 1.0F);
                GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(20.0F, 0.0F, 0.0F, 1.0F);
            }

            this.dispatcher.itemInHandRenderer.render(var1, var3, 0);
            if (var3.getItem().isLayered()) {
                this.dispatcher.itemInHandRenderer.render(var1, var3, 1);
            }

            GL11.glPopMatrix();
        }
    }
}

