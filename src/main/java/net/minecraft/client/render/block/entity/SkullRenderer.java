package net.minecraft.client.render.block.entity;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.block.entity.DragonSkullModel;
import net.minecraft.client.render.model.block.entity.HumanoidSkullModel;
import net.minecraft.client.render.model.block.entity.SkullModel;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.resource.skin.DefaultSkinUtils;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class SkullRenderer extends BlockEntityRenderer<SkullBlockEntity> {
    private static final Identifier SKELETON_LOCATION = new Identifier("textures/entity/skeleton/skeleton.png");
    private static final Identifier WITHER_SKELETON_LOCATION = new Identifier("textures/entity/skeleton/wither_skeleton.png");
    private static final Identifier ZOMBIE_LOCATION = new Identifier("textures/entity/zombie/zombie.png");
    private static final Identifier CREEPER_LOCATION = new Identifier("textures/entity/creeper/creeper.png");
    private static final Identifier DRAGON_LOCATION = new Identifier("textures/entity/enderdragon/dragon.png");
    private final DragonSkullModel dragonModel = new DragonSkullModel(0.0F);
    public static SkullRenderer INSTANCE;
    private final SkullModel model = new SkullModel(0, 0, 64, 32);
    private final SkullModel humanoidModel = new HumanoidSkullModel();

    public void render(SkullBlockEntity skullBlockEntity, double d, double e, double f, float g, int i) {
        Direction direction = Direction.byId(skullBlockEntity.getBlockMetadata() & 7);
        float h = skullBlockEntity.getAnimationTicks(g);
        this.render(
            (float)d,
            (float)e,
            (float)f,
            direction,
            skullBlockEntity.getRotation() * 360 / 16.0F,
            skullBlockEntity.getType(),
            skullBlockEntity.getProfile(),
            i,
            h
        );
    }

    @Override
    public void init(BlockEntityRenderDispatcher blockEntityRenderDispatcher) {
        super.init(blockEntityRenderDispatcher);
        INSTANCE = this;
    }

    public void render(float f, float g, float h, Direction direction, float i, int j, @Nullable GameProfile gameProfile, int k, float l) {
        Model model = this.model;
        if (k >= 0) {
            this.bindTexture(MINING_PROGRESS_LOCATIONS[k]);
            GlStateManager.matrixMode(5890);
            GlStateManager.pushMatrix();
            GlStateManager.scalef(4.0F, 2.0F, 1.0F);
            GlStateManager.translatef(0.0625F, 0.0625F, 0.0625F);
            GlStateManager.matrixMode(5888);
        } else {
            switch (j) {
                case 0:
                default:
                    this.bindTexture(SKELETON_LOCATION);
                    break;
                case 1:
                    this.bindTexture(WITHER_SKELETON_LOCATION);
                    break;
                case 2:
                    this.bindTexture(ZOMBIE_LOCATION);
                    model = this.humanoidModel;
                    break;
                case 3:
                    model = this.humanoidModel;
                    Identifier identifier = DefaultSkinUtils.getDefaultSkin();
                    if (gameProfile != null) {
                        Minecraft minecraft = Minecraft.getInstance();
                        Map<Type, MinecraftProfileTexture> map = minecraft.getSkinManager().getTextures(gameProfile);
                        if (map.containsKey(Type.SKIN)) {
                            identifier = minecraft.getSkinManager().register(map.get(Type.SKIN), Type.SKIN);
                        } else {
                            UUID uUID = PlayerEntity.getUuid(gameProfile);
                            identifier = DefaultSkinUtils.getDefaultSkin(uUID);
                        }
                    }

                    this.bindTexture(identifier);
                    break;
                case 4:
                    this.bindTexture(CREEPER_LOCATION);
                    break;
                case 5:
                    this.bindTexture(DRAGON_LOCATION);
                    model = this.dragonModel;
            }
        }

        GlStateManager.pushMatrix();
        GlStateManager.disableCull();
        if (direction == Direction.UP) {
            GlStateManager.translatef(f + 0.5F, g, h + 0.5F);
        } else {
            switch (direction) {
                case NORTH:
                    GlStateManager.translatef(f + 0.5F, g + 0.25F, h + 0.74F);
                    break;
                case SOUTH:
                    GlStateManager.translatef(f + 0.5F, g + 0.25F, h + 0.26F);
                    i = 180.0F;
                    break;
                case WEST:
                    GlStateManager.translatef(f + 0.74F, g + 0.25F, h + 0.5F);
                    i = 270.0F;
                    break;
                case EAST:
                default:
                    GlStateManager.translatef(f + 0.26F, g + 0.25F, h + 0.5F);
                    i = 90.0F;
            }
        }

        float m = 0.0625F;
        GlStateManager.enableRescaleNormal();
        GlStateManager.scalef(-1.0F, -1.0F, 1.0F);
        GlStateManager.enableAlphaTest();
        if (j == 3) {
            GlStateManager.setProfile(GlStateManager.Profile.PLAYER_SKIN);
        }

        model.render(null, l, 0.0F, 0.0F, i, 0.0F, 0.0625F);
        if (j == 3) {
            GlStateManager.unsetProfile(GlStateManager.Profile.PLAYER_SKIN);
        }

        GlStateManager.popMatrix();
        if (k >= 0) {
            GlStateManager.matrixMode(5890);
            GlStateManager.popMatrix();
            GlStateManager.matrixMode(5888);
        }
    }
}

