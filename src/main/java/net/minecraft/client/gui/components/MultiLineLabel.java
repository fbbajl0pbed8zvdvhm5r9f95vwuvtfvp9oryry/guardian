package net.minecraft.client.gui.components;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Arrays;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;

@Environment(EnvType.CLIENT)
public interface MultiLineLabel {
    MultiLineLabel EMPTY = new MultiLineLabel() {
        @Override
        public int renderCentered(PoseStack poseStack, int width, int textWithWidthList) {
            return textWithWidthList;
        }

        @Override
        public int renderCentered(PoseStack poseStack, int width, int x, int y, int color) {
            return x;
        }

        @Override
        public int renderLeftAligned(PoseStack poseStack, int x, int y, int lineHeight, int color) {
            return y;
        }

        @Override
        public int renderLeftAlignedNoShadow(PoseStack poseStack, int x, int y, int lineHeight, int color) {
            return y;
        }

        @Override
        public void renderBackgroundCentered(PoseStack poseStack, int x, int y, int i, int j, int color) {
        }

        @Override
        public int getLineCount() {
            return 0;
        }

        @Override
        public int getWidth() {
            return 0;
        }
    };

    static MultiLineLabel create(Font font, FormattedText formattedText, int maxWidth) {
        return createFixed(
            font,
            font.split(formattedText, maxWidth)
                .stream()
                .map(formattedCharSequence -> new MultiLineLabel.TextWithWidth(formattedCharSequence, font.width(formattedCharSequence)))
                .collect(ImmutableList.toImmutableList())
        );
    }

    static MultiLineLabel create(Font font, FormattedText formattedText, int maxWidth, int maxLines) {
        return createFixed(
            font,
            font.split(formattedText, maxWidth)
                .stream()
                .limit(maxLines)
                .map(formattedCharSequence -> new MultiLineLabel.TextWithWidth(formattedCharSequence, font.width(formattedCharSequence)))
                .collect(ImmutableList.toImmutableList())
        );
    }

    static MultiLineLabel create(Font font, Component... components) {
        return createFixed(
            font,
            Arrays.stream(components)
                .map(Component::getVisualOrderText)
                .map(formattedCharSequence -> new MultiLineLabel.TextWithWidth(formattedCharSequence, font.width(formattedCharSequence)))
                .collect(ImmutableList.toImmutableList())
        );
    }

    static MultiLineLabel create(Font font, List<Component> list) {
        return createFixed(
            font,
            list.stream()
                .map(Component::getVisualOrderText)
                .map(formattedCharSequence -> new MultiLineLabel.TextWithWidth(formattedCharSequence, font.width(formattedCharSequence)))
                .collect(ImmutableList.toImmutableList())
        );
    }

    static MultiLineLabel createFixed(final Font font, final List<MultiLineLabel.TextWithWidth> textList) {
        return textList.isEmpty() ? EMPTY : new MultiLineLabel() {
            private final int width = textList.stream().mapToInt(textWithWidth -> textWithWidth.width).max().orElse(0);

            @Override
            public int renderCentered(PoseStack poseStack, int width, int textWithWidthList) {
                return this.renderCentered(poseStack, width, textWithWidthList, 9, 16777215);
            }

            @Override
            public int renderCentered(PoseStack poseStack, int width, int x, int y, int color) {
                int i = x;

                for (MultiLineLabel.TextWithWidth textWithWidth : textList) {
                    font.drawShadow(poseStack, textWithWidth.text, width - textWithWidth.width / 2, i, color);
                    i += y;
                }

                return i;
            }

            @Override
            public int renderLeftAligned(PoseStack poseStack, int x, int y, int lineHeight, int color) {
                int i = y;

                for (MultiLineLabel.TextWithWidth textWithWidth : textList) {
                    font.drawShadow(poseStack, textWithWidth.text, x, i, color);
                    i += lineHeight;
                }

                return i;
            }

            @Override
            public int renderLeftAlignedNoShadow(PoseStack poseStack, int x, int y, int lineHeight, int color) {
                int i = y;

                for (MultiLineLabel.TextWithWidth textWithWidth : textList) {
                    font.draw(poseStack, textWithWidth.text, x, i, color);
                    i += lineHeight;
                }

                return i;
            }

            @Override
            public void renderBackgroundCentered(PoseStack poseStack, int x, int y, int i, int j, int color) {
                int k = textList.stream().mapToInt(textWithWidth -> textWithWidth.width).max().orElse(0);
                if (k > 0) {
                    GuiComponent.fill(poseStack, x - k / 2 - j, y - j, x + k / 2 + j, y + textList.size() * i + j, color);
                }
            }

            @Override
            public int getLineCount() {
                return textList.size();
            }

            @Override
            public int getWidth() {
                return this.width;
            }
        };
    }

    int renderCentered(PoseStack poseStack, int width, int textWithWidthList);

    int renderCentered(PoseStack poseStack, int width, int x, int y, int color);

    int renderLeftAligned(PoseStack poseStack, int x, int y, int lineHeight, int color);

    int renderLeftAlignedNoShadow(PoseStack poseStack, int x, int y, int lineHeight, int color);

    void renderBackgroundCentered(PoseStack poseStack, int x, int y, int i, int j, int color);

    int getLineCount();

    int getWidth();

    @Environment(EnvType.CLIENT)
    class TextWithWidth {
        final FormattedCharSequence text;
        final int width;

        TextWithWidth(FormattedCharSequence text, int width) {
            this.text = text;
            this.width = width;
        }
    }
}

