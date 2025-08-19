package net.minecraft.client.render.item.model.special;

import com.mojang.serialization.MapCodec;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11786;
import net.minecraft.block.SkullBlock;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.block.entity.SkullBlockEntityModel;
import net.minecraft.client.render.block.entity.SkullBlockEntityRenderer;
import net.minecraft.client.render.entity.command.EntityRenderCommandQueue;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ProfileComponent;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class PlayerHeadModelRenderer implements SpecialModelRenderer<class_11786.class_11787> {
    private final class_11786 field_62262;
    private final SkullBlockEntityModel model;

    PlayerHeadModelRenderer(class_11786 lvt1, SkullBlockEntityModel model) {
        this.field_62262 = lvt1;
        this.model = model;
    }

    public void render(
        @Nullable class_11786.class_11787 lvt1,
        ItemDisplayContext itemDisplayContext,
        MatrixStack matrixStack,
        EntityRenderCommandQueue entityRenderCommandQueue,
        int i,
        int j,
        boolean bl
    ) {
        RenderLayer renderLayer = lvt1 != null ? lvt1.method_73504() : class_11786.field_62215;
        SkullBlockEntityRenderer.method_72958(null, 180.0F, 0.0F, matrixStack, entityRenderCommandQueue, i, this.model, renderLayer, 0);
    }

    @Override
    public void collectVertices(Set<Vector3f> vertices) {
        MatrixStack matrixStack = new MatrixStack();
        matrixStack.translate(0.5F, 0.0F, 0.5F);
        matrixStack.scale(-1.0F, -1.0F, 1.0F);
        this.model.getRootPart().collectVertices(matrixStack, vertices);
    }

    @Nullable
    public class_11786.class_11787 getData(ItemStack itemStack) {
        ProfileComponent profileComponent = itemStack.get(DataComponentTypes.PROFILE);
        return profileComponent == null ? null : this.field_62262.method_73495(profileComponent);
    }

    @Environment(EnvType.CLIENT)
    public record Unbaked() implements SpecialModelRenderer.Unbaked {
        public static final MapCodec<PlayerHeadModelRenderer.Unbaked> CODEC = MapCodec.unit(PlayerHeadModelRenderer.Unbaked::new);

        @Override
        public MapCodec<PlayerHeadModelRenderer.Unbaked> getCodec() {
            return CODEC;
        }

        @Nullable
        @Override
        public SpecialModelRenderer<?> bake(SpecialModelRenderer.BakeContext context) {
            SkullBlockEntityModel skullBlockEntityModel = SkullBlockEntityRenderer.getModels(context.entityModelSet(), SkullBlock.Type.PLAYER);
            return skullBlockEntityModel == null ? null : new PlayerHeadModelRenderer(context.playerSkinRenderCache(), skullBlockEntityModel);
        }
    }
}

