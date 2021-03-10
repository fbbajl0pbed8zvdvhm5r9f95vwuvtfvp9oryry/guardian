package net.minecraft;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Optional;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderPhase;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.util.Identifier;
import org.apache.commons.lang3.tuple.Triple;

@Environment(EnvType.CLIENT)
public class class_4668$class_5940 extends RenderPhase.class_5939 {
    private final Optional<Identifier> field_29453;

    private class_4668$class_5940(ImmutableList<Triple<Identifier, Boolean, Boolean>> immutableList) {
        super(() -> {
            int i = 0;

            for (Triple<Identifier, Boolean, Boolean> triple : immutableList) {
                TextureManager textureManager = MinecraftClient.getInstance().getTextureManager();
                textureManager.getTexture(triple.getLeft()).setFilter(triple.getMiddle(), triple.getRight());
                RenderSystem.setShaderTexture(i++, triple.getLeft());
            }
        }, () -> {});
        this.field_29453 = immutableList.stream().findFirst().map(Triple::getLeft);
    }

    @Override
    protected Optional<Identifier> getId() {
        return this.field_29453;
    }

    public static class_4668$class_5940.class_5941 method_34560() {
        return new class_4668$class_5940.class_5941();
    }

    @Environment(EnvType.CLIENT)
    public static final class class_5941 {
        private final Builder<Triple<Identifier, Boolean, Boolean>> field_29454 = new Builder<>();

        public class_4668$class_5940.class_5941 method_34563(Identifier identifier, boolean bl, boolean bl2) {
            this.field_29454.add(Triple.of(identifier, bl, bl2));
            return this;
        }

        public class_4668$class_5940 method_34562() {
            return new class_4668$class_5940(this.field_29454.build());
        }
    }
}

