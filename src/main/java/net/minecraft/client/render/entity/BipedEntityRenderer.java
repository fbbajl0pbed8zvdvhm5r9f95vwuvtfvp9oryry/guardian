package net.minecraft.client.render.entity;

import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.BlockRenderer;
import net.minecraft.client.render.block.entity.SkullBlockEntityRenderer;
import net.minecraft.client.render.entity.model.BiPedModel;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class BipedEntityRenderer extends MobEntityRenderer {
    protected BiPedModel bipedModel;
    protected float field_2122;
    protected BiPedModel field_5193;
    protected BiPedModel field_5194;
    private static final Map field_6496 = Maps.newHashMap();
    private static final String[] field_5195 = new String[]{"leather", "chainmail", "iron", "diamond", "gold"};

    public BipedEntityRenderer(BiPedModel var1, float var2) {
        this(var1, var2, 1.0F);
    }

    public BipedEntityRenderer(BiPedModel var1, float var2, float var3) {
        super(var1, var2);
        this.bipedModel = var1;
        this.field_2122 = var3;
        this.method_4330();
    }

    protected void method_4330() {
        this.field_5193 = new BiPedModel(1.0F);
        this.field_5194 = new BiPedModel(0.5F);
    }

    public static Identifier method_5758(ArmorItem var0, int var1) {
        return method_5759(var0, var1, null);
    }

    public static Identifier method_5759(ArmorItem var0, int var1, String var2) {
        String var3 = String.format(
            "textures/models/armor/%s_layer_%d%s.png", field_5195[var0.materialId], var1 == 2 ? 2 : 1, var2 == null ? "" : String.format("_%s", var2)
        );
        Identifier var4 = (Identifier)field_6496.get(var3);
        if (var4 == null) {
            var4 = new Identifier(var3);
            field_6496.put(var3, var4);
        }

        return var4;
    }

    protected int method_1564(MobEntity var1, int var2, float var3) {
        ItemStack var4 = var1.method_6166(3 - var2);
        if (var4 != null) {
            Item var5 = var4.getItem();
            if (var5 instanceof ArmorItem) {
                ArmorItem var6 = (ArmorItem)var5;
                this.bindTexture(method_5758(var6, var2));
                BiPedModel var7 = var2 == 2 ? this.field_5194 : this.field_5193;
                var7.head.visible = var2 == 0;
                var7.hat.visible = var2 == 0;
                var7.body.visible = var2 == 1 || var2 == 2;
                var7.field_1476.visible = var2 == 1;
                var7.field_1477.visible = var2 == 1;
                var7.field_1478.visible = var2 == 2 || var2 == 3;
                var7.field_1479.visible = var2 == 2 || var2 == 3;
                this.method_5770(var7);
                var7.handSwingProgress = this.model.handSwingProgress;
                var7.riding = this.model.riding;
                var7.child = this.model.child;
                float var8 = 1.0F;
                if (var6.method_4602() == ArmorMaterial.CLOTH) {
                    int var9 = var6.getColor(var4);
                    float var10 = (var9 >> 16 & 0xFF) / 255.0F;
                    float var11 = (var9 >> 8 & 0xFF) / 255.0F;
                    float var12 = (var9 & 0xFF) / 255.0F;
                    GL11.glColor3f(var8 * var10, var8 * var11, var8 * var12);
                    if (var4.hasEnchantments()) {
                        return 31;
                    }

                    return 16;
                }

                GL11.glColor3f(var8, var8, var8);
                if (var4.hasEnchantments()) {
                    return 15;
                }

                return 1;
            }
        }

        return -1;
    }

    protected void method_5760(MobEntity var1, int var2, float var3) {
        ItemStack var4 = var1.method_6166(3 - var2);
        if (var4 != null) {
            Item var5 = var4.getItem();
            if (var5 instanceof ArmorItem) {
                this.bindTexture(method_5759((ArmorItem)var5, var2, "overlay"));
                float var6 = 1.0F;
                GL11.glColor3f(var6, var6, var6);
            }
        }
    }

    @Override
    public void render(MobEntity var1, double var2, double var4, double var6, float var8, float var9) {
        float var10 = 1.0F;
        GL11.glColor3f(var10, var10, var10);
        ItemStack var11 = var1.getStackInHand();
        this.method_4329(var1, var11);
        double var12 = var4 - var1.heightOffset;
        if (var1.isSneaking()) {
            var12 -= 0.125;
        }

        super.render(var1, var2, var12, var6, var8, var9);
        this.field_5193.aiming = this.field_5194.aiming = this.bipedModel.aiming = false;
        this.field_5193.sneaking = this.field_5194.sneaking = this.bipedModel.sneaking = false;
        this.field_5193.rightArmPose = this.field_5194.rightArmPose = this.bipedModel.rightArmPose = 0;
    }

    protected Identifier getTexture(MobEntity var1) {
        return null;
    }

    protected void method_4329(MobEntity var1, ItemStack var2) {
        this.field_5193.rightArmPose = this.field_5194.rightArmPose = this.bipedModel.rightArmPose = var2 != null ? 1 : 0;
        this.field_5193.sneaking = this.field_5194.sneaking = this.bipedModel.sneaking = var1.isSneaking();
    }

    protected void method_1569(MobEntity var1, float var2) {
        float var3 = 1.0F;
        GL11.glColor3f(var3, var3, var3);
        super.method_5785(var1, var2);
        ItemStack var4 = var1.getStackInHand();
        ItemStack var5 = var1.method_6166(3);
        if (var5 != null) {
            GL11.glPushMatrix();
            this.bipedModel.head.preRender(0.0625F);
            if (var5.getItem().id < 256) {
                if (BlockRenderer.method_1455(Block.BLOCKS[var5.id].getBlockType())) {
                    float var6 = 0.625F;
                    GL11.glTranslatef(0.0F, -0.25F, 0.0F);
                    GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
                    GL11.glScalef(var6, -var6, -var6);
                }

                this.dispatcher.heldItemRenderer.method_5731(var1, var5, 0);
            } else if (var5.getItem().id == Item.SKULL.id) {
                float var8 = 1.0625F;
                GL11.glScalef(var8, -var8, -var8);
                String var7 = "";
                if (var5.hasNbt() && var5.getNbt().contains("SkullOwner")) {
                    var7 = var5.getNbt().getString("SkullOwner");
                }

                SkullBlockEntityRenderer.instance.method_4363(-0.5F, 0.0F, -0.5F, 1, 180.0F, var5.getData(), var7);
            }

            GL11.glPopMatrix();
        }

        if (var4 != null) {
            GL11.glPushMatrix();
            if (this.model.child) {
                float var9 = 0.5F;
                GL11.glTranslatef(0.0F, 0.625F, 0.0F);
                GL11.glRotatef(-20.0F, -1.0F, 0.0F, 0.0F);
                GL11.glScalef(var9, var9, var9);
            }

            this.bipedModel.field_1476.preRender(0.0625F);
            GL11.glTranslatef(-0.0625F, 0.4375F, 0.0625F);
            if (var4.id < 256 && BlockRenderer.method_1455(Block.BLOCKS[var4.id].getBlockType())) {
                float var13 = 0.5F;
                GL11.glTranslatef(0.0F, 0.1875F, -0.3125F);
                var13 *= 0.75F;
                GL11.glRotatef(20.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
                GL11.glScalef(-var13, -var13, var13);
            } else if (var4.id == Item.BOW.id) {
                float var10 = 0.625F;
                GL11.glTranslatef(0.0F, 0.125F, 0.3125F);
                GL11.glRotatef(-20.0F, 0.0F, 1.0F, 0.0F);
                GL11.glScalef(var10, -var10, var10);
                GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            } else if (Item.ITEMS[var4.id].isHandheld()) {
                float var11 = 0.625F;
                if (Item.ITEMS[var4.id].shouldRotate()) {
                    GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
                    GL11.glTranslatef(0.0F, -0.125F, 0.0F);
                }

                this.method_4331();
                GL11.glScalef(var11, -var11, var11);
                GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            } else {
                float var12 = 0.375F;
                GL11.glTranslatef(0.25F, 0.1875F, -0.1875F);
                GL11.glScalef(var12, var12, var12);
                GL11.glRotatef(60.0F, 0.0F, 0.0F, 1.0F);
                GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(20.0F, 0.0F, 0.0F, 1.0F);
            }

            this.dispatcher.heldItemRenderer.method_5731(var1, var4, 0);
            if (var4.getItem().method_3397()) {
                this.dispatcher.heldItemRenderer.method_5731(var1, var4, 1);
            }

            GL11.glPopMatrix();
        }
    }

    protected void method_4331() {
        GL11.glTranslatef(0.0F, 0.1875F, 0.0F);
    }
}

