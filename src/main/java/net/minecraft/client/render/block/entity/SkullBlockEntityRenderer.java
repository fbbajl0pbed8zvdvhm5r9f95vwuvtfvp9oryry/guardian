package net.minecraft.client.render.block.entity;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import com.mojang.blaze3d.platform.GlStateManager;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.model.SkullEntityModel;
import net.minecraft.client.render.entity.model.SkullOverlayEntityModel;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class SkullBlockEntityRenderer extends BlockEntityRenderer {
    private static final Identifier SKELETON_TEXTURE = new Identifier("textures/entity/skeleton/skeleton.png");
    private static final Identifier WITHER_SKELETON_TEXTURE = new Identifier("textures/entity/skeleton/wither_skeleton.png");
    private static final Identifier ZOMBIE_TEXTURE = new Identifier("textures/entity/zombie/zombie.png");
    private static final Identifier CREEPER_TEXTURE = new Identifier("textures/entity/creeper/creeper.png");
    public static SkullBlockEntityRenderer instance;
    private final SkullEntityModel model = new SkullEntityModel(0, 0, 64, 32);
    private final SkullEntityModel overlayModel = new SkullOverlayEntityModel();

    public void render(SkullBlockEntity var1, double var2, double var4, double var6, float var8, int var9) {
        Direction var10 = Direction.getById(var1.getDataValue() & 7);
        this.render((float)var2, (float)var4, (float)var6, var10, var1.getRotation() * 360 / 16.0F, var1.getSkullType(), var1.getOwner(), var9);
    }

    @Override
    public void setDispatcher(BlockEntityRenderDispatcher var1) {
        super.setDispatcher(var1);
        instance = this;
    }

    public void render(float var1, float var2, float var3, Direction var4, float var5, int var6, GameProfile var7, int var8) {
        SkullEntityModel var9 = this.model;
        if (var8 >= 0) {
            this.bindTexture(DESTROY_STAGE_TEXTURE[var8]);
            GlStateManager.matrixMode(5890);
            GlStateManager.pushMatrix();
            GlStateManager.scale(4.0F, 2.0F, 1.0F);
            GlStateManager.translate(0.0625F, 0.0625F, 0.0625F);
            GlStateManager.matrixMode(5888);
        } else {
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
                    var9 = this.overlayModel;
                    break;
                case 3:
                    var9 = this.overlayModel;
                    Identifier var10 = DefaultSkinHelper.getTexture();
                    if (var7 != null) {
                        MinecraftClient var11 = MinecraftClient.getInstance();
                        Map var12 = var11.getSkinProvider().getTextures(var7);
                        if (var12.containsKey(Type.SKIN)) {
                            var10 = var11.getSkinProvider().loadSkin((MinecraftProfileTexture)var12.get(Type.SKIN), Type.SKIN);
                        } else {
                            UUID var13 = PlayerEntity.getUuidFromProfile(var7);
                            var10 = DefaultSkinHelper.getTexture(var13);
                        }
                    }

                    this.bindTexture(var10);
                    break;
                case 4:
                    this.bindTexture(CREEPER_TEXTURE);
            }
        }

        GlStateManager.pushMatrix();
        GlStateManager.disableCull();
        if (var4 != Direction.UP) {
            switch (var4) {
                case NORTH:
                    GlStateManager.translate(var1 + 0.5F, var2 + 0.25F, var3 + 0.74F);
                    break;
                case SOUTH:
                    GlStateManager.translate(var1 + 0.5F, var2 + 0.25F, var3 + 0.26F);
                    var5 = 180.0F;
                    break;
                case WEST:
                    GlStateManager.translate(var1 + 0.74F, var2 + 0.25F, var3 + 0.5F);
                    var5 = 270.0F;
                    break;
                case EAST:
                default:
                    GlStateManager.translate(var1 + 0.26F, var2 + 0.25F, var3 + 0.5F);
                    var5 = 90.0F;
            }
        } else {
            GlStateManager.translate(var1 + 0.5F, var2, var3 + 0.5F);
        }

        float var14 = 0.0625F;
        GlStateManager.enableRescaleNormal();
        GlStateManager.scale(-1.0F, -1.0F, 1.0F);
        GlStateManager.enableAlphaTest();
        var9.render(null, 0.0F, 0.0F, 0.0F, var5, 0.0F, var14);
        GlStateManager.popMatrix();
        if (var8 >= 0) {
            GlStateManager.matrixMode(5890);
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(5888);
        }
    }
}

