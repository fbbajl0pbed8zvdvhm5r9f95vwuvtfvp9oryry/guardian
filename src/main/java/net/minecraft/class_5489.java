package net.minecraft;

import com.google.common.collect.ImmutableList;
import java.util.Arrays;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.StringRenderable;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public interface class_5489 {
    class_5489 field_26528 = new class_5489() {
        @Override
        public int method_30888(MatrixStack matrixStack, int i, int j) {
            return j;
        }

        @Override
        public int method_30889(MatrixStack matrixStack, int i, int j, int k, int l) {
            return j;
        }

        @Override
        public int method_30893(MatrixStack matrixStack, int i, int j, int k, int l) {
            return j;
        }

        @Override
        public int method_30896(MatrixStack matrixStack, int i, int j, int k, int l) {
            return j;
        }

        @Override
        public int method_30887() {
            return 0;
        }
    };

    static class_5489 method_30890(TextRenderer textRenderer, StringRenderable stringRenderable, int i) {
        return method_30895(
            textRenderer,
            textRenderer.wrapLines(stringRenderable, i)
                .stream()
                .map(lvt1 -> new class_5489.class_5490(lvt1, textRenderer.method_30880(lvt1)))
                .collect(ImmutableList.toImmutableList())
        );
    }

    static class_5489 method_30891(TextRenderer textRenderer, StringRenderable stringRenderable, int i, int j) {
        return method_30895(
            textRenderer,
            textRenderer.wrapLines(stringRenderable, i)
                .stream()
                .limit(j)
                .map(lvt1 -> new class_5489.class_5490(lvt1, textRenderer.method_30880(lvt1)))
                .collect(ImmutableList.toImmutableList())
        );
    }

    static class_5489 method_30892(TextRenderer textRenderer, Text... texts) {
        return method_30895(
            textRenderer,
            Arrays.stream(texts)
                .map(Text::method_30937)
                .map(lvt1 -> new class_5489.class_5490(lvt1, textRenderer.method_30880(lvt1)))
                .collect(ImmutableList.toImmutableList())
        );
    }

    static class_5489 method_30895(final TextRenderer textRenderer, final List<class_5489.class_5490> list) {
        return list.isEmpty() ? field_26528 : new class_5489() {
            @Override
            public int method_30888(MatrixStack matrixStack, int i, int j) {
                return this.method_30889(matrixStack, i, j, 9, 16777215);
            }

            @Override
            public int method_30889(MatrixStack matrixStack, int i, int j, int k, int l) {
                int m = j;

                for (class_5489.class_5490 lvt8 : list) {
                    textRenderer.drawWithShadow(matrixStack, lvt8.field_26531, i - lvt8.field_26532 / 2, m, l);
                    m += k;
                }

                return m;
            }

            @Override
            public int method_30893(MatrixStack matrixStack, int i, int j, int k, int l) {
                int m = j;

                for (class_5489.class_5490 lvt8 : list) {
                    textRenderer.drawWithShadow(matrixStack, lvt8.field_26531, i, m, l);
                    m += k;
                }

                return m;
            }

            @Override
            public int method_30896(MatrixStack matrixStack, int i, int j, int k, int l) {
                int m = j;

                for (class_5489.class_5490 lvt8 : list) {
                    textRenderer.draw(matrixStack, lvt8.field_26531, i, m, l);
                    m += k;
                }

                return m;
            }

            @Override
            public int method_30887() {
                return list.size();
            }
        };
    }

    int method_30888(MatrixStack matrixStack, int i, int j);

    int method_30889(MatrixStack matrixStack, int i, int j, int k, int l);

    int method_30893(MatrixStack matrixStack, int i, int j, int k, int l);

    int method_30896(MatrixStack matrixStack, int i, int j, int k, int l);

    int method_30887();

    @Environment(EnvType.CLIENT)
    class class_5490 {
        private final class_5481 field_26531;
        private final int field_26532;

        private class_5490(class_5481 lvt1, int i) {
            this.field_26531 = lvt1;
            this.field_26532 = i;
        }
    }
}

