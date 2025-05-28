package net.minecraft.client.render.item.model.special;

import com.mojang.serialization.MapCodec;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.SkullBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.SkullBlockEntityModel;
import net.minecraft.client.render.block.entity.SkullBlockEntityRenderer;
import net.minecraft.client.render.entity.model.LoadedEntityModels;
import net.minecraft.client.texture.PlayerSkinProvider;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ProfileComponent;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public class PlayerHeadModelRenderer implements SpecialModelRenderer<PlayerHeadModelRenderer.Data> {
    private final Map<ProfileComponent, PlayerHeadModelRenderer.Data> profileCache = new HashMap<>();
    private final PlayerSkinProvider playerSkinProvider;
    private final SkullBlockEntityModel model;
    private final PlayerHeadModelRenderer.Data data;

    PlayerHeadModelRenderer(PlayerSkinProvider playerSkinProvider, SkullBlockEntityModel model, PlayerHeadModelRenderer.Data data) {
        this.playerSkinProvider = playerSkinProvider;
        this.model = model;
        this.data = data;
    }

    public void render(
        @Nullable PlayerHeadModelRenderer.Data data,
        ItemDisplayContext itemDisplayContext,
        MatrixStack matrixStack,
        VertexConsumerProvider vertexConsumerProvider,
        int i,
        int j,
        boolean bl
    ) {
        PlayerHeadModelRenderer.Data data2 = Objects.requireNonNullElse(data, this.data);
        RenderLayer renderLayer = data2.layer();
        SkullBlockEntityRenderer.renderSkull(null, 180.0F, 0.0F, matrixStack, vertexConsumerProvider, i, this.model, renderLayer);
    }

    @Override
    public void collectVertices(Set<Vector3f> vertices) {
        MatrixStack matrixStack = new MatrixStack();
        matrixStack.translate(0.5F, 0.0F, 0.5F);
        matrixStack.scale(-1.0F, -1.0F, 1.0F);
        this.model.getRootPart().collectVertices(matrixStack, vertices);
    }

    @Nullable
    public PlayerHeadModelRenderer.Data getData(ItemStack itemStack) {
        ProfileComponent profileComponent = itemStack.get(DataComponentTypes.PROFILE);
        if (profileComponent == null) {
            return null;
        }

        PlayerHeadModelRenderer.Data data = this.profileCache.get(profileComponent);
        if (data != null) {
            return data;
        }

        ProfileComponent profileComponent2 = profileComponent.resolve();
        return profileComponent2 != null ? this.createData(profileComponent2) : null;
    }

    @Nullable
    private PlayerHeadModelRenderer.Data createData(ProfileComponent profileComponent) {
        SkinTextures skinTextures = this.playerSkinProvider.getSkinTextures(profileComponent.gameProfile(), null);
        if (skinTextures != null) {
            PlayerHeadModelRenderer.Data data = PlayerHeadModelRenderer.Data.of(skinTextures);
            this.profileCache.put(profileComponent, data);
            return data;
        } else {
            return null;
        }
    }

    @Environment(EnvType.CLIENT)
    public record Data(RenderLayer layer) {
        static PlayerHeadModelRenderer.Data of(SkinTextures textures) {
            return new PlayerHeadModelRenderer.Data(SkullBlockEntityRenderer.getTranslucentRenderLayer(textures.texture()));
        }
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
        public SpecialModelRenderer<?> bake(LoadedEntityModels entityModels) {
            SkullBlockEntityModel skullBlockEntityModel = SkullBlockEntityRenderer.getModels(entityModels, SkullBlock.Type.PLAYER);
            return skullBlockEntityModel == null
                ? null
                : new PlayerHeadModelRenderer(
                    MinecraftClient.getInstance().getSkinProvider(), skullBlockEntityModel, PlayerHeadModelRenderer.Data.of(DefaultSkinHelper.getSteve())
                );
        }
    }
}

