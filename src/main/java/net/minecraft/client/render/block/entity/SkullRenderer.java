package net.minecraft.client.render.block.entity;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.model.block.entity.HumanoidSkullModel;
import net.minecraft.client.render.model.block.entity.SkullModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.resource.skin.DefaultSkinUtils;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class SkullRenderer extends BlockEntityRenderer {
    private static final Identifier SKELETON_LOCATION = new Identifier("textures/entity/skeleton/skeleton.png");
    private static final Identifier WITHER_SKELETON_LOCATION = new Identifier("textures/entity/skeleton/wither_skeleton.png");
    private static final Identifier ZOMBIE_LOCATION = new Identifier("textures/entity/zombie/zombie.png");
    private static final Identifier CREEPER_LOCATION = new Identifier("textures/entity/creeper/creeper.png");
    public static SkullRenderer INSTANCE;
    private final SkullModel model = new SkullModel(0, 0, 64, 32);
    private final SkullModel humanoidModel = new HumanoidSkullModel();

    public void render(SkullBlockEntity var1, double var2, double var4, double var6, float var8, int var9) {
        Direction var10 = Direction.byId(var1.getBlockMetadata() & 7);
        this.render((float)var2, (float)var4, (float)var6, var10, var1.getRotation() * 360 / 16.0F, var1.getType(), var1.getProfile(), var9);
    }

    @Override
    public void init(BlockEntityRenderDispatcher var1) {
        super.init(var1);
        INSTANCE = this;
    }

    public void render(float var1, float var2, float var3, Direction var4, float var5, int var6, GameProfile var7, int var8) {
        SkullModel var9 = this.model;
        if (var8 >= 0) {
            this.bindTexture(MINING_PROGRESS_LOCATIONS[var8]);
            GlStateManager.matrixMode(5890);
            GlStateManager.pushMatrix();
            GlStateManager.scalef(4.0F, 2.0F, 1.0F);
            GlStateManager.translatef(0.0625F, 0.0625F, 0.0625F);
            GlStateManager.matrixMode(5888);
        } else {
            switch (var6) {
                case 0:
                default:
                    this.bindTexture(SKELETON_LOCATION);
                    break;
                case 1:
                    this.bindTexture(WITHER_SKELETON_LOCATION);
                    break;
                case 2:
                    this.bindTexture(ZOMBIE_LOCATION);
                    var9 = this.humanoidModel;
                    break;
                case 3:
                    var9 = this.humanoidModel;
                    Identifier var10 = DefaultSkinUtils.getDefaultSkin();
                    if (var7 != null) {
                        Minecraft var11 = Minecraft.getInstance();
                        Map var12 = var11.getSkinManager().getTextures(var7);
                        if (var12.containsKey(Type.SKIN)) {
                            var10 = var11.getSkinManager().register((MinecraftProfileTexture)var12.get(Type.SKIN), Type.SKIN);
                        } else {
                            UUID var13 = PlayerEntity.getUuid(var7);
                            var10 = DefaultSkinUtils.getDefaultSkin(var13);
                        }
                    }

                    this.bindTexture(var10);
                    break;
                case 4:
                    this.bindTexture(CREEPER_LOCATION);
            }
        }

        GlStateManager.pushMatrix();
        GlStateManager.disableCull();
        if (var4 != Direction.UP) {
            switch (var4) {
                case NORTH:
                    GlStateManager.translatef(var1 + 0.5F, var2 + 0.25F, var3 + 0.74F);
                    break;
                case SOUTH:
                    GlStateManager.translatef(var1 + 0.5F, var2 + 0.25F, var3 + 0.26F);
                    var5 = 180.0F;
                    break;
                case WEST:
                    GlStateManager.translatef(var1 + 0.74F, var2 + 0.25F, var3 + 0.5F);
                    var5 = 270.0F;
                    break;
                case EAST:
                default:
                    GlStateManager.translatef(var1 + 0.26F, var2 + 0.25F, var3 + 0.5F);
                    var5 = 90.0F;
            }
        } else {
            GlStateManager.translatef(var1 + 0.5F, var2, var3 + 0.5F);
        }

        float var14 = 0.0625F;
        GlStateManager.enableRescaleNormal();
        GlStateManager.scalef(-1.0F, -1.0F, 1.0F);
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

