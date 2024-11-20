package net.minecraft.client.renderer.special;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.SkullModelBase;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.level.block.SkullBlock;

@Environment(EnvType.CLIENT)
public class SkullSpecialRenderer implements SpecialModelRenderer<ResolvableProfile> {
    private final SkullBlock.Type skullType;
    private final SkullModelBase model;
    @Nullable
    private final ResourceLocation textureOverride;
    private final float animation;

    public SkullSpecialRenderer(SkullBlock.Type type, SkullModelBase skullModelBase, @Nullable ResourceLocation resourceLocation, float f) {
        this.skullType = type;
        this.model = skullModelBase;
        this.textureOverride = resourceLocation;
        this.animation = f;
    }

    @Nullable
    public ResolvableProfile extractArgument(ItemStack itemStack) {
        return itemStack.get(DataComponents.PROFILE);
    }

    public void render(
        @Nullable ResolvableProfile resolvableProfile,
        ItemDisplayContext itemDisplayContext,
        PoseStack poseStack,
        MultiBufferSource multiBufferSource,
        int i,
        int j,
        boolean bl
    ) {
        RenderType renderType = SkullBlockRenderer.getRenderType(this.skullType, resolvableProfile, this.textureOverride);
        SkullBlockRenderer.renderSkull(null, 180.0F, this.animation, poseStack, multiBufferSource, i, this.model, renderType);
    }

    @Environment(EnvType.CLIENT)
    public record Unbaked(SkullBlock.Type kind, Optional<ResourceLocation> textureOverride, float animation) implements SpecialModelRenderer.Unbaked {
        public static final MapCodec<SkullSpecialRenderer.Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(
            instance -> instance.group(
                    SkullBlock.Type.CODEC.fieldOf("kind").forGetter(SkullSpecialRenderer.Unbaked::kind),
                    ResourceLocation.CODEC.optionalFieldOf("texture").forGetter(SkullSpecialRenderer.Unbaked::textureOverride),
                    Codec.FLOAT.optionalFieldOf("animation", 0.0F).forGetter(SkullSpecialRenderer.Unbaked::animation)
                )
                .apply(instance, SkullSpecialRenderer.Unbaked::new)
        );

        public Unbaked(SkullBlock.Type type) {
            this(type, Optional.empty(), 0.0F);
        }

        @Override
        public MapCodec<SkullSpecialRenderer.Unbaked> type() {
            return MAP_CODEC;
        }

        @Nullable
        @Override
        public SpecialModelRenderer<?> bake(EntityModelSet entityModelSet) {
            SkullModelBase skullModelBase = SkullBlockRenderer.createModel(entityModelSet, this.kind);
            ResourceLocation resourceLocation = this.textureOverride
                .<ResourceLocation>map(resourceLocationx -> resourceLocationx.withPath(string -> "textures/entity/" + string + ".png"))
                .orElse(null);
            return skullModelBase != null ? new SkullSpecialRenderer(this.kind, skullModelBase, resourceLocation, this.animation) : null;
        }
    }
}

