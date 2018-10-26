package net.minecraft.client.render.block.entity;

import com.google.common.collect.Maps;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BannerBlock;
import net.minecraft.block.FloorSkullBlock;
import net.minecraft.block.WallSkullBlock;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.block.entity.DragonSkullModel;
import net.minecraft.client.render.model.block.entity.HumanoidSkullModel;
import net.minecraft.client.render.model.block.entity.SkullModel;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.client.resource.skin.DefaultSkinUtils;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.util.Utils;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class SkullRenderer extends BlockEntityRenderer<SkullBlockEntity> {
    public static SkullRenderer INSTANCE;
    private static final Map<FloorSkullBlock.Type, Model> MODELS = Utils.make(Maps.newHashMap(), hashMap -> {
        SkullModel skullModel = new SkullModel(0, 0, 64, 32);
        SkullModel skullModel2 = new HumanoidSkullModel();
        DragonSkullModel dragonSkullModel = new DragonSkullModel(0.0F);
        hashMap.put(FloorSkullBlock.Types.SKELETON, skullModel);
        hashMap.put(FloorSkullBlock.Types.WITHER_SKELETON, skullModel);
        hashMap.put(FloorSkullBlock.Types.PLAYER, skullModel2);
        hashMap.put(FloorSkullBlock.Types.ZOMBIE, skullModel2);
        hashMap.put(FloorSkullBlock.Types.CREEPER, skullModel);
        hashMap.put(FloorSkullBlock.Types.DRAGON, dragonSkullModel);
    });
    private static final Map<FloorSkullBlock.Type, Identifier> TEXTURES = Utils.make(Maps.newHashMap(), hashMap -> {
        hashMap.put(FloorSkullBlock.Types.SKELETON, new Identifier("textures/entity/skeleton/skeleton.png"));
        hashMap.put(FloorSkullBlock.Types.WITHER_SKELETON, new Identifier("textures/entity/skeleton/wither_skeleton.png"));
        hashMap.put(FloorSkullBlock.Types.ZOMBIE, new Identifier("textures/entity/zombie/zombie.png"));
        hashMap.put(FloorSkullBlock.Types.CREEPER, new Identifier("textures/entity/creeper/creeper.png"));
        hashMap.put(FloorSkullBlock.Types.DRAGON, new Identifier("textures/entity/enderdragon/dragon.png"));
        hashMap.put(FloorSkullBlock.Types.PLAYER, DefaultSkinUtils.getDefaultSkin());
    });

    public void render(SkullBlockEntity skullBlockEntity, double d, double e, double f, float g, int i) {
        float h = skullBlockEntity.getAnimationProgress(g);
        BlockState blockState = skullBlockEntity.getBlockState();
        boolean bl = blockState.getBlock() instanceof WallSkullBlock;
        Direction direction = bl ? blockState.get(WallSkullBlock.FACING) : null;
        float j = 22.5F * (bl ? (2 + direction.getIdHorizontal()) * 4 : blockState.get(FloorSkullBlock.ROTATION));
        this.render((float)d, (float)e, (float)f, direction, j, ((BannerBlock)blockState.getBlock()).m_40805337(), skullBlockEntity.getProfile(), i, h);
    }

    @Override
    public void init(BlockEntityRenderDispatcher blockEntityRenderDispatcher) {
        super.init(blockEntityRenderDispatcher);
        INSTANCE = this;
    }

    public void render(
        float f, float g, float h, @Nullable Direction direction, float i, FloorSkullBlock.Type type, @Nullable GameProfile gameProfile, int j, float k
    ) {
        Model model = MODELS.get(type);
        if (j >= 0) {
            this.bindTexture(MINING_PROGRESS_LOCATIONS[j]);
            GlStateManager.m_76931806(5890);
            GlStateManager.m_55305366();
            GlStateManager.m_77345436(4.0F, 2.0F, 1.0F);
            GlStateManager.m_36201038(0.0625F, 0.0625F, 0.0625F);
            GlStateManager.m_76931806(5888);
        } else {
            this.bindTexture(this.getTexture(type, gameProfile));
        }

        GlStateManager.m_55305366();
        GlStateManager.disableCull();
        if (direction == null) {
            GlStateManager.m_36201038(f + 0.5F, g, h + 0.5F);
        } else {
            switch (direction) {
                case NORTH:
                    GlStateManager.m_36201038(f + 0.5F, g + 0.25F, h + 0.74F);
                    break;
                case SOUTH:
                    GlStateManager.m_36201038(f + 0.5F, g + 0.25F, h + 0.26F);
                    break;
                case WEST:
                    GlStateManager.m_36201038(f + 0.74F, g + 0.25F, h + 0.5F);
                    break;
                case EAST:
                default:
                    GlStateManager.m_36201038(f + 0.26F, g + 0.25F, h + 0.5F);
            }
        }

        GlStateManager.enableRescaleNormal();
        GlStateManager.m_77345436(-1.0F, -1.0F, 1.0F);
        GlStateManager.enableAlphaTest();
        if (type == FloorSkullBlock.Types.PLAYER) {
            GlStateManager.m_85985826(GlStateManager.Profile.PLAYER_SKIN);
        }

        model.render(null, k, 0.0F, 0.0F, i, 0.0F, 0.0625F);
        GlStateManager.m_23590488();
        if (j >= 0) {
            GlStateManager.m_76931806(5890);
            GlStateManager.m_23590488();
            GlStateManager.m_76931806(5888);
        }
    }

    private Identifier getTexture(FloorSkullBlock.Type type, @Nullable GameProfile gameProfile) {
        Identifier identifier = TEXTURES.get(type);
        if (type == FloorSkullBlock.Types.PLAYER && gameProfile != null) {
            Minecraft minecraft = Minecraft.getInstance();
            Map<Type, MinecraftProfileTexture> map = minecraft.getSkinManager().getTextures(gameProfile);
            if (map.containsKey(Type.SKIN)) {
                identifier = minecraft.getSkinManager().register(map.get(Type.SKIN), Type.SKIN);
            } else {
                identifier = DefaultSkinUtils.getDefaultSkin(PlayerEntity.getUuid(gameProfile));
            }
        }

        return identifier;
    }
}

