package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4587;
import net.minecraft.class_4597;
import net.minecraft.block.BlockRenderLayer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.BakedModelManager;
import net.minecraft.client.render.model.json.ModelTransformation;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.util.ModelIdentifier;
import net.minecraft.client.util.math.Vector3f;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.map.MapState;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.CLIENT)
public class ItemFrameEntityRenderer extends EntityRenderer<ItemFrameEntity> {
    private static final Identifier MAP_BACKGROUND_TEX = new Identifier("textures/map/map_background.png");
    private static final ModelIdentifier NORMAL_FRAME = new ModelIdentifier("item_frame", "map=false");
    private static final ModelIdentifier MAP_FRAME = new ModelIdentifier("item_frame", "map=true");
    private final MinecraftClient client = MinecraftClient.getInstance();
    private final ItemRenderer itemRenderer;

    public ItemFrameEntityRenderer(EntityRenderDispatcher entityRenderDispatcher, ItemRenderer itemRenderer) {
        super(entityRenderDispatcher);
        this.itemRenderer = itemRenderer;
    }

    public void method_3994(ItemFrameEntity itemFrameEntity, double d, double e, double f, float g, float h, class_4587 lvt10, class_4597 lvt11) {
        super.render(itemFrameEntity, d, e, f, g, h, lvt10, lvt11);
        lvt10.method_22903();
        Direction direction = itemFrameEntity.getHorizontalFacing();
        Vec3d vec3d = this.method_23174(itemFrameEntity, d, e, f, h);
        lvt10.method_22904(-vec3d.getX(), -vec3d.getY(), -vec3d.getZ());
        double i = 0.46875;
        lvt10.method_22904(direction.getOffsetX() * 0.46875, direction.getOffsetY() * 0.46875, direction.getOffsetZ() * 0.46875);
        lvt10.method_22907(Vector3f.field_20703.method_23214(itemFrameEntity.pitch, true));
        lvt10.method_22907(Vector3f.field_20705.method_23214(180.0F - itemFrameEntity.yaw, true));
        BlockRenderManager blockRenderManager = this.client.getBlockRenderManager();
        BakedModelManager bakedModelManager = blockRenderManager.getModels().getModelManager();
        ModelIdentifier modelIdentifier = itemFrameEntity.getHeldItemStack().getItem() == Items.FILLED_MAP ? MAP_FRAME : NORMAL_FRAME;
        lvt10.method_22903();
        lvt10.method_22904(-0.5, -0.5, -0.5);
        int j = itemFrameEntity.getLightmapCoordinates();
        blockRenderManager.getModelRenderer()
            .render(lvt10.method_22910(), lvt11.getBuffer(BlockRenderLayer.SOLID), null, bakedModelManager.getModel(modelIdentifier), 1.0F, 1.0F, 1.0F, j);
        lvt10.method_22909();
        ItemStack itemStack = itemFrameEntity.getHeldItemStack();
        if (!itemStack.isEmpty()) {
            boolean bl = itemStack.getItem() == Items.FILLED_MAP;
            lvt10.method_22904(0.0, 0.0, 0.4375);
            int k = bl ? itemFrameEntity.getRotation() % 4 * 2 : itemFrameEntity.getRotation();
            lvt10.method_22907(Vector3f.field_20707.method_23214(k * 360.0F / 8.0F, true));
            if (bl) {
                this.renderManager.textureManager.bindTexture(MAP_BACKGROUND_TEX);
                lvt10.method_22907(Vector3f.field_20707.method_23214(180.0F, true));
                float l = 0.0078125F;
                lvt10.method_22905(0.0078125F, 0.0078125F, 0.0078125F);
                lvt10.method_22904(-64.0, -64.0, 0.0);
                MapState mapState = FilledMapItem.getOrCreateMapState(itemStack, itemFrameEntity.world);
                lvt10.method_22904(0.0, 0.0, -1.0);
                if (mapState != null) {
                    this.client.gameRenderer.getMapRenderer().draw(lvt10, lvt11, mapState, true);
                }
            } else {
                lvt10.method_22905(0.5F, 0.5F, 0.5F);
                this.itemRenderer.method_23178(itemStack, ModelTransformation.Type.FIXED, j, lvt10, lvt11);
            }
        }

        lvt10.method_22909();
    }

    public Vec3d method_23174(ItemFrameEntity itemFrameEntity, double d, double e, double f, float g) {
        return new Vec3d(itemFrameEntity.getHorizontalFacing().getOffsetX() * 0.3F, -0.25, itemFrameEntity.getHorizontalFacing().getOffsetZ() * 0.3F);
    }

    public Identifier method_3993(ItemFrameEntity itemFrameEntity) {
        return SpriteAtlasTexture.BLOCK_ATLAS_TEX;
    }

    protected boolean method_23176(ItemFrameEntity itemFrameEntity) {
        if (MinecraftClient.isHudEnabled()
            && !itemFrameEntity.getHeldItemStack().isEmpty()
            && itemFrameEntity.getHeldItemStack().hasCustomName()
            && this.renderManager.targetedEntity == itemFrameEntity) {
            double d = this.renderManager.method_23168(itemFrameEntity);
            float f = itemFrameEntity.method_21751() ? 32.0F : 64.0F;
            return d < f * f;
        } else {
            return false;
        }
    }

    protected void method_23175(ItemFrameEntity itemFrameEntity, String string, class_4587 lvt3, class_4597 lvt4) {
        super.renderLabelIfPresent(itemFrameEntity, itemFrameEntity.getHeldItemStack().getName().asFormattedString(), lvt3, lvt4);
    }
}

