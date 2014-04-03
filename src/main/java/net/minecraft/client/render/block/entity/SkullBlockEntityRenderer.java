package net.minecraft.client.render.block.entity;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.model.SkullEntityModel;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class SkullBlockEntityRenderer extends BlockEntityRenderer {
    private static final Identifier SKELETON_TEXTURE = new Identifier("textures/entity/skeleton/skeleton.png");
    private static final Identifier WITHER_SKELETON_TEXTURE = new Identifier("textures/entity/skeleton/wither_skeleton.png");
    private static final Identifier ZOMBIE_TEXTURE = new Identifier("textures/entity/zombie/zombie.png");
    private static final Identifier CREEPER_TEXTURE = new Identifier("textures/entity/creeper/creeper.png");
    public static SkullBlockEntityRenderer instance;
    private SkullEntityModel model = new SkullEntityModel(0, 0, 64, 32);
    private SkullEntityModel field_5226 = new SkullEntityModel(0, 0, 64, 64);

    public void render(SkullBlockEntity var1, double var2, double var4, double var6, float var8) {
        this.method_4363((float)var2, (float)var4, (float)var6, var1.getDataValue() & 7, var1.getRotation() * 360 / 16.0F, var1.getSkullType(), var1.getOwner());
    }

    @Override
    public void setDispatcher(BlockEntityRenderDispatcher var1) {
        super.setDispatcher(var1);
        instance = this;
    }

    public void method_4363(float var1, float var2, float var3, int var4, float var5, int var6, GameProfile var7) {
        SkullEntityModel var8 = this.model;
        switch (var6) {
            case 0:
            default:
                this.bindTexture(SKELETON_TEXTURE);
                break;
            case 1:
                this.bindTexture(WITHER_SKELETON_TEXTURE);
                break;
            case 2:
                this.bindTexture(ZOMBIE_TEXTURE);
                var8 = this.field_5226;
                break;
            case 3:
                Identifier var9 = AbstractClientPlayerEntity.STEVE_TEXTURE;
                if (var7 != null) {
                    MinecraftClient var10 = MinecraftClient.getInstance();
                    Map var11 = var10.getSkinProvider().getTextures(var7);
                    if (var11.containsKey(Type.SKIN)) {
                        var9 = var10.getSkinProvider().loadSkin((MinecraftProfileTexture)var11.get(Type.SKIN), Type.SKIN);
                    }
                }

                this.bindTexture(var9);
                break;
            case 4:
                this.bindTexture(CREEPER_TEXTURE);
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

        float var12 = 0.0625F;
        GL11.glEnable(32826);
        GL11.glScalef(-1.0F, -1.0F, 1.0F);
        GL11.glEnable(3008);
        var8.render(null, 0.0F, 0.0F, 0.0F, var5, 0.0F, var12);
        GL11.glPopMatrix();
    }
}

