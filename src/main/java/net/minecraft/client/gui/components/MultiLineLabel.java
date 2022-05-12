package net.minecraft.client.gui.components;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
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
        public int renderCentered(PoseStack poseStack, int i, int j) {
            return j;
        }

        public int renderCentered(PoseStack poseStack, int i, int j, int k, int l) {
            return j;
        }

        public int renderLeftAligned(PoseStack poseStack, int i, int j, int k, int l) {
            return j;
        }

        public int renderLeftAlignedNoShadow(PoseStack poseStack, int i, int j, int k, int l) {
            return j;
        }

        public void renderBackgroundCentered(PoseStack poseStack, int i, int j, int k, int l, int m) {
        }

        public int getLineCount() {
            return 0;
        }

        public int getWidth() {
            return 0;
        }
    };

    static MultiLineLabel create(Font font, FormattedText formattedText, int i) {
        return createFixed(font, (List)font.split(formattedText, i).stream().map((formattedCharSequence) -> {
            return new TextWithWidth(formattedCharSequence, font.width(formattedCharSequence));
        }).collect(ImmutableList.toImmutableList()));
    }

    static MultiLineLabel create(Font font, FormattedText formattedText, int i, int j) {
        return createFixed(font, (List)font.split(formattedText, i).stream().limit((long)j).map((formattedCharSequence) -> {
            return new TextWithWidth(formattedCharSequence, font.width(formattedCharSequence));
        }).collect(ImmutableList.toImmutableList()));
    }

    static MultiLineLabel create(Font font, Component... components) {
        return createFixed(font, (List)Arrays.stream(components).map(Component::getVisualOrderText).map((formattedCharSequence) -> {
            return new TextWithWidth(formattedCharSequence, font.width(formattedCharSequence));
        }).collect(ImmutableList.toImmutableList()));
    }

    static MultiLineLabel create(Font font, List<Component> list) {
        return createFixed(font, (List)list.stream().map(Component::getVisualOrderText).map((formattedCharSequence) -> {
            return new TextWithWidth(formattedCharSequence, font.width(formattedCharSequence));
        }).collect(ImmutableList.toImmutableList()));
    }

    static MultiLineLabel createFixed(final Font font, final List<TextWithWidth> list) {
        return list.isEmpty() ? EMPTY : new MultiLineLabel() {
            private final int width = list.stream().mapToInt((textWithWidth) -> {
                return textWithWidth.width;
            }).max().orElse(0);

            public int renderCentered(PoseStack poseStack, int i, int j) {
                Objects.requireNonNull(font);
                return this.renderCentered(poseStack, i, j, 9, 16777215);
            }

            public int renderCentered(PoseStack poseStack, int i, int j, int k, int l) {
                int m = j;

                for(Iterator var7 = list.iterator(); var7.hasNext(); m += k) {
                    TextWithWidth textWithWidth = (TextWithWidth)var7.next();
                    font.drawShadow(poseStack, textWithWidth.text, (float)(i - textWithWidth.width / 2), (float)m, l);
                }

                return m;
            }

            public int renderLeftAligned(PoseStack poseStack, int i, int j, int k, int l) {
                int m = j;

                for(Iterator var7 = list.iterator(); var7.hasNext(); m += k) {
                    TextWithWidth textWithWidth = (TextWithWidth)var7.next();
                    font.drawShadow(poseStack, textWithWidth.text, (float)i, (float)m, l);
                }

                return m;
            }

            public int renderLeftAlignedNoShadow(PoseStack poseStack, int i, int j, int k, int l) {
                int m = j;

                for(Iterator var7 = list.iterator(); var7.hasNext(); m += k) {
                    TextWithWidth textWithWidth = (TextWithWidth)var7.next();
                    font.draw(poseStack, textWithWidth.text, (float)i, (float)m, l);
                }

                return m;
            }

            public void renderBackgroundCentered(PoseStack poseStack, int i, int j, int k, int l, int m) {
                int n = list.stream().mapToInt((textWithWidth) -> {
                    return textWithWidth.width;
                }).max().orElse(0);
                if (n > 0) {
                    GuiComponent.fill(poseStack, i - n / 2 - l, j - l, i + n / 2 + l, j + list.size() * k + l, m);
                }

            }

            public int getLineCount() {
                return list.size();
            }

            public int getWidth() {
                return this.width;
            }
        };
    }

    int renderCentered(PoseStack var1, int var2, int var3);

    int renderCentered(PoseStack var1, int var2, int var3, int var4, int var5);

    int renderLeftAligned(PoseStack var1, int var2, int var3, int var4, int var5);

    int renderLeftAlignedNoShadow(PoseStack var1, int var2, int var3, int var4, int var5);

    void renderBackgroundCentered(PoseStack var1, int var2, int var3, int var4, int var5, int var6);

    int getLineCount();

    int getWidth();

    @Environment(EnvType.CLIENT)
    public static class TextWithWidth {
        final FormattedCharSequence text;
        final int width;

        TextWithWidth(FormattedCharSequence formattedCharSequence, int i) {
            this.text = formattedCharSequence;
            this.width = i;
        }
    }
}

