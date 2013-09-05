package net.minecraft.client.render.entity;

import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.render.block.BlockRenderer;
import net.minecraft.client.render.block.entity.SkullRenderer;
import net.minecraft.client.render.model.entity.HumanoidModel;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorItem__Tier;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class UndeadMobRenderer extends MobRenderer {
    protected HumanoidModel model;
    protected float size;
    protected HumanoidModel model1;
    protected HumanoidModel model2;
    private static final Map TEXTURE_LOCATIONS = Maps.newHashMap();
    private static final String[] MATERIALS = new String[]{"leather", "chainmail", "iron", "diamond", "gold"};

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

    public static Identifier getTextureLocation(ArmorItem var0, int var1) {
        return getTextureLocation(var0, var1, null);
    }

    public static Identifier getTextureLocation(ArmorItem var0, int var1, String var2) {
        String var3 = String.format(
            "textures/models/armor/%s_layer_%d%s.png", MATERIALS[var0.material], var1 == 2 ? 2 : 1, var2 == null ? "" : String.format("_%s", var2)
        );
        Identifier var4 = (Identifier)TEXTURE_LOCATIONS.get(var3);
        if (var4 == null) {
            var4 = new Identifier(var3);
            TEXTURE_LOCATIONS.put(var3, var4);
        }

        return var4;
    }

    protected int bindTexture(MobEntity var1, int var2, float var3) {
        ItemStack var4 = var1.getArmor(3 - var2);
        if (var4 != null) {
            Item var5 = var4.getItem();
            if (var5 instanceof ArmorItem) {
                ArmorItem var6 = (ArmorItem)var5;
                this.bindTexture(getTextureLocation(var6, var2));
                HumanoidModel var7 = var2 == 2 ? this.model2 : this.model1;
                var7.head.visible = var2 == 0;
                var7.hat.visible = var2 == 0;
                var7.body.visible = var2 == 1 || var2 == 2;
                var7.rightArm.visible = var2 == 1;
                var7.leftArm.visible = var2 == 1;
                var7.rightLeg.visible = var2 == 2 || var2 == 3;
                var7.leftLeg.visible = var2 == 2 || var2 == 3;
                this.setDecorationModel(var7);
                var7.attackAnimationProgress = this.model.attackAnimationProgress;
                var7.riding = this.model.riding;
                var7.isBaby = this.model.isBaby;
                float var8 = 1.0F;
                if (var6.getTier() == ArmorItem__Tier.CLOTH) {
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

    protected void renderArmorPiece(MobEntity var1, int var2, float var3) {
        ItemStack var4 = var1.getArmor(3 - var2);
        if (var4 != null) {
            Item var5 = var4.getItem();
            if (var5 instanceof ArmorItem) {
                this.bindTexture(getTextureLocation((ArmorItem)var5, var2, "overlay"));
                float var6 = 1.0F;
                GL11.glColor3f(var6, var6, var6);
            }
        }
    }

    @Override
    public void render(MobEntity var1, double var2, double var4, double var6, float var8, float var9) {
        float var10 = 1.0F;
        GL11.glColor3f(var10, var10, var10);
        ItemStack var11 = var1.getDisplayItemInHand();
        this.setupAnimation(var1, var11);
        double var12 = var4 - var1.eyeHeight;
        if (var1.isSneaking()) {
            var12 -= 0.125;
        }

        super.render(var1, var2, var12, var6, var8, var9);
        this.model1.aimingBow = this.model2.aimingBow = this.model.aimingBow = false;
        this.model1.sneaking = this.model2.sneaking = this.model.sneaking = false;
        this.model1.itemInRightHand = this.model2.itemInRightHand = this.model.itemInRightHand = 0;
    }

    protected Identifier getTextureLocation(MobEntity var1) {
        return null;
    }

    protected void setupAnimation(MobEntity var1, ItemStack var2) {
        this.model1.itemInRightHand = this.model2.itemInRightHand = this.model.itemInRightHand = var2 != null ? 1 : 0;
        this.model1.sneaking = this.model2.sneaking = this.model.sneaking = var1.isSneaking();
    }

    protected void renderMore(MobEntity var1, float var2) {
        float var3 = 1.0F;
        GL11.glColor3f(var3, var3, var3);
        super.renderMore(var1, var2);
        ItemStack var4 = var1.getDisplayItemInHand();
        ItemStack var5 = var1.getArmor(3);
        if (var5 != null) {
            GL11.glPushMatrix();
            this.model.head.transform(0.0625F);
            Item var6 = var5.getItem();
            if (var6 instanceof BlockItem) {
                if (BlockRenderer.isItem3d(Block.byItem(var6).getRenderType())) {
                    float var7 = 0.625F;
                    GL11.glTranslatef(0.0F, -0.25F, 0.0F);
                    GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
                    GL11.glScalef(var7, -var7, -var7);
                }

                this.dispatcher.itemInHandRenderer.render(var1, var5, 0);
            } else if (var6 == Items.SKULL) {
                float var10 = 1.0625F;
                GL11.glScalef(var10, -var10, -var10);
                String var8 = "";
                if (var5.hasNbt() && var5.getNbt().contains("SkullOwner", 8)) {
                    var8 = var5.getNbt().getString("SkullOwner");
                }

                SkullRenderer.INSTANCE.render(-0.5F, 0.0F, -0.5F, 1, 180.0F, var5.getMetadata(), var8);
            }

            GL11.glPopMatrix();
        }

        if (var4 != null && var4.getItem() != null) {
            Item var9 = var4.getItem();
            GL11.glPushMatrix();
            if (this.model.isBaby) {
                float var11 = 0.5F;
                GL11.glTranslatef(0.0F, 0.625F, 0.0F);
                GL11.glRotatef(-20.0F, -1.0F, 0.0F, 0.0F);
                GL11.glScalef(var11, var11, var11);
            }

            this.model.rightArm.transform(0.0625F);
            GL11.glTranslatef(-0.0625F, 0.4375F, 0.0625F);
            if (var9 instanceof BlockItem && BlockRenderer.isItem3d(Block.byItem(var9).getRenderType())) {
                float var15 = 0.5F;
                GL11.glTranslatef(0.0F, 0.1875F, -0.3125F);
                var15 *= 0.75F;
                GL11.glRotatef(20.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
                GL11.glScalef(-var15, -var15, var15);
            } else if (var9 == Items.BOW) {
                float var12 = 0.625F;
                GL11.glTranslatef(0.0F, 0.125F, 0.3125F);
                GL11.glRotatef(-20.0F, 0.0F, 1.0F, 0.0F);
                GL11.glScalef(var12, -var12, var12);
                GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            } else if (var9.isHandheld()) {
                float var13 = 0.625F;
                if (var9.shouldRotate()) {
                    GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
                    GL11.glTranslatef(0.0F, -0.125F, 0.0F);
                }

                this.glTranslate();
                GL11.glScalef(var13, -var13, var13);
                GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            } else {
                float var14 = 0.375F;
                GL11.glTranslatef(0.25F, 0.1875F, -0.1875F);
                GL11.glScalef(var14, var14, var14);
                GL11.glRotatef(60.0F, 0.0F, 0.0F, 1.0F);
                GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
                GL11.glRotatef(20.0F, 0.0F, 0.0F, 1.0F);
            }

            this.dispatcher.itemInHandRenderer.render(var1, var4, 0);
            if (var9.isLayered()) {
                this.dispatcher.itemInHandRenderer.render(var1, var4, 1);
            }

            GL11.glPopMatrix();
        }
    }

    protected void glTranslate() {
        GL11.glTranslatef(0.0F, 0.1875F, 0.0F);
    }
}

