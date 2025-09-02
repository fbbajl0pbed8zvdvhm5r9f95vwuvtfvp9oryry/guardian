package net.minecraft.client.render.block.entity;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11972;
import net.minecraft.class_5598$class_11652;
import net.minecraft.block.AbstractSkullBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.SkullBlock;
import net.minecraft.block.WallSkullBlock;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.model.DragonHeadEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.LoadedEntityModels;
import net.minecraft.client.render.entity.model.PiglinHeadEntityModel;
import net.minecraft.client.render.entity.model.SkullEntityModel;
import net.minecraft.client.texture.PlayerSkinCache;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.component.type.ProfileComponent;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationPropertyHelper;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class SkullBlockEntityRenderer implements BlockEntityRenderer<SkullBlockEntity, class_11972> {
    private final Function<SkullBlock.SkullType, SkullBlockEntityModel> models;
    private static final Map<SkullBlock.SkullType, Identifier> TEXTURES = Util.make(Maps.newHashMap(), map -> {
        map.put(SkullBlock.Type.SKELETON, Identifier.ofVanilla("textures/entity/skeleton/skeleton.png"));
        map.put(SkullBlock.Type.WITHER_SKELETON, Identifier.ofVanilla("textures/entity/skeleton/wither_skeleton.png"));
        map.put(SkullBlock.Type.ZOMBIE, Identifier.ofVanilla("textures/entity/zombie/zombie.png"));
        map.put(SkullBlock.Type.CREEPER, Identifier.ofVanilla("textures/entity/creeper/creeper.png"));
        map.put(SkullBlock.Type.DRAGON, Identifier.ofVanilla("textures/entity/enderdragon/dragon.png"));
        map.put(SkullBlock.Type.PIGLIN, Identifier.ofVanilla("textures/entity/piglin/piglin.png"));
        map.put(SkullBlock.Type.PLAYER, DefaultSkinHelper.getTexture());
    });
    private final PlayerSkinCache skinCache;

    @Nullable
    public static SkullBlockEntityModel getModels(LoadedEntityModels models, SkullBlock.SkullType type) {
        if (type instanceof SkullBlock.Type type2) {
            return switch (type2) {
                case SKELETON -> new SkullEntityModel(models.getModelPart(EntityModelLayers.SKELETON_SKULL));
                case WITHER_SKELETON -> new SkullEntityModel(models.getModelPart(EntityModelLayers.WITHER_SKELETON_SKULL));
                case PLAYER -> new SkullEntityModel(models.getModelPart(EntityModelLayers.PLAYER_HEAD));
                case ZOMBIE -> new SkullEntityModel(models.getModelPart(EntityModelLayers.ZOMBIE_HEAD));
                case CREEPER -> new SkullEntityModel(models.getModelPart(EntityModelLayers.CREEPER_HEAD));
                case DRAGON -> new DragonHeadEntityModel(models.getModelPart(EntityModelLayers.DRAGON_SKULL));
                case PIGLIN -> new PiglinHeadEntityModel(models.getModelPart(EntityModelLayers.PIGLIN_HEAD));
            };
        } else {
            return null;
        }
    }

    public SkullBlockEntityRenderer(BlockEntityRendererFactory.Context context) {
        LoadedEntityModels loadedEntityModels = context.loadedEntityModels();
        this.skinCache = context.playerSkinRenderCache();
        this.models = Util.memoize(type -> getModels(loadedEntityModels, type));
    }

    public class_11972 method_74335() {
        return new class_11972();
    }

    public void method_74331(
        SkullBlockEntity skullBlockEntity,
        class_11972 lvt2,
        float f,
        Vec3d vec3d,
        @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlayCommand
    ) {
        BlockEntityRenderer.super.method_74331(skullBlockEntity, lvt2, f, vec3d, crumblingOverlayCommand);
        lvt2.field_62745 = skullBlockEntity.getPoweredTicks(f);
        BlockState blockState = skullBlockEntity.getCachedState();
        boolean bl = blockState.getBlock() instanceof WallSkullBlock;
        lvt2.field_62746 = bl ? blockState.get(WallSkullBlock.FACING) : null;
        int i = bl ? RotationPropertyHelper.fromDirection(lvt2.field_62746.getOpposite()) : blockState.get(SkullBlock.ROTATION);
        lvt2.field_62747 = RotationPropertyHelper.toDegrees(i);
        lvt2.field_62748 = ((AbstractSkullBlock)blockState.getBlock()).getSkullType();
        lvt2.field_62749 = this.renderSkull(lvt2.field_62748, skullBlockEntity);
    }

    public void render(class_11972 lvt1, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue) {
        SkullBlockEntityModel skullBlockEntityModel = this.models.apply(lvt1.field_62748);
        method_72958(
            lvt1.field_62746,
            lvt1.field_62747,
            lvt1.field_62745,
            matrixStack,
            orderedRenderCommandQueue,
            lvt1.field_62676,
            skullBlockEntityModel,
            lvt1.field_62749,
            0,
            lvt1.field_62677
        );
    }

    public static void method_72958(
        @Nullable Direction direction,
        float f,
        float g,
        MatrixStack matrices,
        OrderedRenderCommandQueue queue,
        int i,
        SkullBlockEntityModel skullBlockEntityModel,
        RenderLayer renderLayer,
        int j,
        @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlayCommand
    ) {
        matrices.push();
        if (direction == null) {
            matrices.translate(0.5F, 0.0F, 0.5F);
        } else {
            float h = 0.25F;
            matrices.translate(0.5F - direction.getOffsetX() * 0.25F, 0.25F, 0.5F - direction.getOffsetZ() * 0.25F);
        }

        matrices.scale(-1.0F, -1.0F, 1.0F);
        class_5598$class_11652 lvt10 = new class_5598$class_11652();
        lvt10.field_61681 = g;
        lvt10.field_61682 = f;
        queue.submitModel(skullBlockEntityModel, lvt10, matrices, renderLayer, i, OverlayTexture.DEFAULT_UV, j, crumblingOverlayCommand);
        matrices.pop();
    }

    private RenderLayer renderSkull(SkullBlock.SkullType skullType, SkullBlockEntity skullBlockEntity) {
        if (skullType == SkullBlock.Type.PLAYER) {
            ProfileComponent profileComponent = skullBlockEntity.getOwner();
            if (profileComponent != null) {
                return this.skinCache.get(profileComponent).getRenderLayer();
            }
        }

        return getCutoutRenderLayer(skullType, null);
    }

    public static RenderLayer getCutoutRenderLayer(SkullBlock.SkullType type, @Nullable Identifier texture) {
        return RenderLayer.getEntityCutoutNoCullZOffset(texture != null ? texture : TEXTURES.get(type));
    }

    public static RenderLayer getTranslucentRenderLayer(Identifier texture) {
        return RenderLayer.getEntityTranslucent(texture);
    }
}

