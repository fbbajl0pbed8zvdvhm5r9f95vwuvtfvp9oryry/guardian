package net.minecraft.client.render.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.client.render.DownloadedSkinParser;
import net.minecraft.client.render.entity.model.SkullEntityModel;
import net.minecraft.util.ChatUtil;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class SkullBlockEntityRenderer extends BlockEntityRenderer {
    public static SkullBlockEntityRenderer instance;
    private SkullEntityModel model = new SkullEntityModel(0, 0, 64, 32);
    private SkullEntityModel field_5226 = new SkullEntityModel(0, 0, 64, 64);

    public void render(SkullBlockEntity var1, double var2, double var4, double var6, float var8) {
        this.method_4363(
            (float)var2, (float)var4, (float)var6, var1.getDataValue() & 7, var1.getRotation() * 360 / 16.0F, var1.getSkullType(), var1.method_4214()
        );
    }

    @Override
    public void setDispatcher(BlockEntityRenderDispatcher var1) {
        super.setDispatcher(var1);
        instance = this;
    }

    public void method_4363(float var1, float var2, float var3, int var4, float var5, int var6, String var7) {
        SkullEntityModel var8 = this.model;
        switch (var6) {
            case 0:
            default:
                this.bindTexture("/mob/skeleton.png");
                break;
            case 1:
                this.bindTexture("/mob/skeleton_wither.png");
                break;
            case 2:
                this.bindTexture("/mob/zombie.png");
                var8 = this.field_5226;
                break;
            case 3:
                if (var7 != null && var7.length() > 0) {
                    String var9 = "http://skins.minecraft.net/MinecraftSkins/" + ChatUtil.stripTextFormat(var7) + ".png";
                    if (!instance.dispatcher.textureManager.method_4310(var9)) {
                        instance.dispatcher.textureManager.addPlayerSkin(var9, new DownloadedSkinParser());
                    }

                    this.method_4365(var9, "/mob/char.png");
                } else {
                    this.bindTexture("/mob/char.png");
                }
                break;
            case 4:
                this.bindTexture("/mob/creeper.png");
        }

        GL11.glPushMatrix();
        GL11.glDisable(2884);
        if (var4 != 1) {
            switch (var4) {
                case 2:
                    GL11.glTranslatef(var1 + 0.5F, var2 + 0.25F, var3 + 0.74F);
                    break;
                case 3:
                    GL11.glTranslatef(var1 + 0.5F, var2 + 0.25F, var3 + 0.26F);
                    var5 = 180.0F;
                    break;
                case 4:
                    GL11.glTranslatef(var1 + 0.74F, var2 + 0.25F, var3 + 0.5F);
                    var5 = 270.0F;
                    break;
                case 5:
                default:
                    GL11.glTranslatef(var1 + 0.26F, var2 + 0.25F, var3 + 0.5F);
                    var5 = 90.0F;
            }
        } else {
            GL11.glTranslatef(var1 + 0.5F, var2, var3 + 0.5F);
        }

        float var10 = 0.0625F;
        GL11.glEnable(32826);
        GL11.glScalef(-1.0F, -1.0F, 1.0F);
        GL11.glEnable(3008);
        var8.render(null, 0.0F, 0.0F, 0.0F, var5, 0.0F, var10);
        GL11.glPopMatrix();
    }
}

