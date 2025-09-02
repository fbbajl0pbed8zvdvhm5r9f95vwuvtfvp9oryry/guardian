package net.minecraft.client.render.block.entity;

import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11963;
import net.minecraft.block.DecoratedPotPatterns;
import net.minecraft.block.entity.DecoratedPotBlockEntity;
import net.minecraft.block.entity.Sherds;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.TexturedRenderLayers;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.EntityModelPartNames;
import net.minecraft.client.render.entity.model.LoadedEntityModels;
import net.minecraft.client.render.item.model.special.SpecialModelRenderer;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteHolder;
import net.minecraft.client.util.SpriteIdentifier;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.Item;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class DecoratedPotBlockEntityRenderer implements BlockEntityRenderer<DecoratedPotBlockEntity, class_11963> {
    private final SpriteHolder field_61787;
    private static final String NECK = "neck";
    private static final String FRONT = "front";
    private static final String BACK = "back";
    private static final String LEFT = "left";
    private static final String RIGHT = "right";
    private static final String TOP = "top";
    private static final String BOTTOM = "bottom";
    private final ModelPart neck;
    private final ModelPart front;
    private final ModelPart back;
    private final ModelPart left;
    private final ModelPart right;
    private final ModelPart top;
    private final ModelPart bottom;
    private static final float field_46728 = 0.125F;

    public DecoratedPotBlockEntityRenderer(BlockEntityRendererFactory.Context context) {
        this(context.loadedEntityModels(), context.materials());
    }

    public DecoratedPotBlockEntityRenderer(SpecialModelRenderer.BakeContext bakeContext) {
        this(bakeContext.entityModelSet(), bakeContext.materials());
    }

    public DecoratedPotBlockEntityRenderer(LoadedEntityModels loadedEntityModels, SpriteHolder spriteHolder) {
        this.field_61787 = spriteHolder;
        ModelPart modelPart = loadedEntityModels.getModelPart(EntityModelLayers.DECORATED_POT_BASE);
        this.neck = modelPart.getChild(EntityModelPartNames.NECK);
        this.top = modelPart.getChild("top");
        this.bottom = modelPart.getChild(EntityModelPartNames.BOTTOM);
        ModelPart modelPart2 = loadedEntityModels.getModelPart(EntityModelLayers.DECORATED_POT_SIDES);
        this.front = modelPart2.getChild("front");
        this.back = modelPart2.getChild("back");
        this.left = modelPart2.getChild("left");
        this.right = modelPart2.getChild("right");
    }

    public static TexturedModelData getTopBottomNeckTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData modelPartData = modelData.getRoot();
        Dilation dilation = new Dilation(0.2F);
        Dilation dilation2 = new Dilation(-0.1F);
        modelPartData.addChild(
            EntityModelPartNames.NECK,
            ModelPartBuilder.create()
                .uv(0, 0)
                .cuboid(4.0F, 17.0F, 4.0F, 8.0F, 3.0F, 8.0F, dilation2)
                .uv(0, 5)
                .cuboid(5.0F, 20.0F, 5.0F, 6.0F, 1.0F, 6.0F, dilation),
            ModelTransform.of(0.0F, 37.0F, 16.0F, (float) Math.PI, 0.0F, 0.0F)
        );
        ModelPartBuilder modelPartBuilder = ModelPartBuilder.create().uv(-14, 13).cuboid(0.0F, 0.0F, 0.0F, 14.0F, 0.0F, 14.0F);
        modelPartData.addChild("top", modelPartBuilder, ModelTransform.of(1.0F, 16.0F, 1.0F, 0.0F, 0.0F, 0.0F));
        modelPartData.addChild(EntityModelPartNames.BOTTOM, modelPartBuilder, ModelTransform.of(1.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F));
        return TexturedModelData.of(modelData, 32, 32);
    }

    public static TexturedModelData getSidesTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData modelPartData = modelData.getRoot();
        ModelPartBuilder modelPartBuilder = ModelPartBuilder.create().uv(1, 0).cuboid(0.0F, 0.0F, 0.0F, 14.0F, 16.0F, 0.0F, EnumSet.of(Direction.NORTH));
        modelPartData.addChild("back", modelPartBuilder, ModelTransform.of(15.0F, 16.0F, 1.0F, 0.0F, 0.0F, (float) Math.PI));
        modelPartData.addChild("left", modelPartBuilder, ModelTransform.of(1.0F, 16.0F, 1.0F, 0.0F, (float) (-Math.PI / 2), (float) Math.PI));
        modelPartData.addChild("right", modelPartBuilder, ModelTransform.of(15.0F, 16.0F, 15.0F, 0.0F, (float) (Math.PI / 2), (float) Math.PI));
        modelPartData.addChild("front", modelPartBuilder, ModelTransform.of(1.0F, 16.0F, 15.0F, (float) Math.PI, 0.0F, 0.0F));
        return TexturedModelData.of(modelData, 16, 16);
    }

    private static SpriteIdentifier getTextureIdFromSherd(Optional<Item> sherd) {
        if (sherd.isPresent()) {
            SpriteIdentifier spriteIdentifier = TexturedRenderLayers.getDecoratedPotPatternTextureId(DecoratedPotPatterns.fromSherd(sherd.get()));
            if (spriteIdentifier != null) {
                return spriteIdentifier;
            }
        }

        return TexturedRenderLayers.DECORATED_POT_SIDE;
    }

    public class_11963 method_74335() {
        return new class_11963();
    }

    public void method_74331(
        DecoratedPotBlockEntity decoratedPotBlockEntity,
        class_11963 lvt2,
        float f,
        Vec3d vec3d,
        @Nullable ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlayCommand
    ) {
        BlockEntityRenderer.super.method_74331(decoratedPotBlockEntity, lvt2, f, vec3d, crumblingOverlayCommand);
        lvt2.field_62716 = decoratedPotBlockEntity.getSherds();
        lvt2.field_62717 = decoratedPotBlockEntity.getHorizontalFacing();
        DecoratedPotBlockEntity.WobbleType wobbleType = decoratedPotBlockEntity.lastWobbleType;
        if (wobbleType != null && decoratedPotBlockEntity.getWorld() != null) {
            lvt2.field_62715 = ((float)(decoratedPotBlockEntity.getWorld().getTime() - decoratedPotBlockEntity.lastWobbleTime) + f) / wobbleType.lengthInTicks;
        } else {
            lvt2.field_62715 = 0.0F;
        }
    }

    public void render(class_11963 lvt1, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue) {
        matrixStack.push();
        Direction direction = lvt1.field_62717;
        matrixStack.translate(0.5, 0.0, 0.5);
        matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - direction.getPositiveHorizontalDegrees()));
        matrixStack.translate(-0.5, 0.0, -0.5);
        if (lvt1.field_62715 >= 0.0F && lvt1.field_62715 <= 1.0F) {
            if (lvt1.field_62714 == DecoratedPotBlockEntity.WobbleType.POSITIVE) {
                float f = 0.015625F;
                float g = lvt1.field_62715 * (float) (Math.PI * 2);
                float h = -1.5F * (MathHelper.cos(g) + 0.5F) * MathHelper.sin(g / 2.0F);
                matrixStack.multiply(RotationAxis.POSITIVE_X.rotation(h * 0.015625F), 0.5F, 0.0F, 0.5F);
                float i = MathHelper.sin(g);
                matrixStack.multiply(RotationAxis.POSITIVE_Z.rotation(i * 0.015625F), 0.5F, 0.0F, 0.5F);
            } else {
                float j = MathHelper.sin(-lvt1.field_62715 * 3.0F * (float) Math.PI) * 0.125F;
                float k = 1.0F - lvt1.field_62715;
                matrixStack.multiply(RotationAxis.POSITIVE_Y.rotation(j * k), 0.5F, 0.0F, 0.5F);
            }
        }

        this.render(matrixStack, orderedRenderCommandQueue, lvt1.field_62676, OverlayTexture.DEFAULT_UV, lvt1.field_62716);
        matrixStack.pop();
    }

    public void render(MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue, int light, int overlay, Sherds sherds) {
        RenderLayer renderLayer = TexturedRenderLayers.DECORATED_POT_BASE.getRenderLayer(RenderLayer::getEntitySolid);
        Sprite sprite = this.field_61787.getSprite(TexturedRenderLayers.DECORATED_POT_BASE);
        orderedRenderCommandQueue.submitModelPart(this.neck, matrixStack, renderLayer, light, overlay, sprite);
        orderedRenderCommandQueue.submitModelPart(this.top, matrixStack, renderLayer, light, overlay, sprite);
        orderedRenderCommandQueue.submitModelPart(this.bottom, matrixStack, renderLayer, light, overlay, sprite);
        SpriteIdentifier spriteIdentifier = getTextureIdFromSherd(sherds.front());
        orderedRenderCommandQueue.submitModelPart(
            this.front, matrixStack, spriteIdentifier.getRenderLayer(RenderLayer::getEntitySolid), light, overlay, this.field_61787.getSprite(spriteIdentifier)
        );
        SpriteIdentifier spriteIdentifier2 = getTextureIdFromSherd(sherds.back());
        orderedRenderCommandQueue.submitModelPart(
            this.back,
            matrixStack,
            spriteIdentifier2.getRenderLayer(RenderLayer::getEntitySolid),
            light,
            overlay,
            this.field_61787.getSprite(spriteIdentifier2)
        );
        SpriteIdentifier spriteIdentifier3 = getTextureIdFromSherd(sherds.left());
        orderedRenderCommandQueue.submitModelPart(
            this.left,
            matrixStack,
            spriteIdentifier3.getRenderLayer(RenderLayer::getEntitySolid),
            light,
            overlay,
            this.field_61787.getSprite(spriteIdentifier3)
        );
        SpriteIdentifier spriteIdentifier4 = getTextureIdFromSherd(sherds.right());
        orderedRenderCommandQueue.submitModelPart(
            this.right,
            matrixStack,
            spriteIdentifier4.getRenderLayer(RenderLayer::getEntitySolid),
            light,
            overlay,
            this.field_61787.getSprite(spriteIdentifier4)
        );
    }

    public void collectVertices(Set<Vector3f> vertices) {
        MatrixStack matrixStack = new MatrixStack();
        this.neck.collectVertices(matrixStack, vertices);
        this.top.collectVertices(matrixStack, vertices);
        this.bottom.collectVertices(matrixStack, vertices);
    }
}

