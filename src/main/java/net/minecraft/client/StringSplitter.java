package net.minecraft.client;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.FormattedCharSink;
import net.minecraft.util.StringDecomposer;
import org.apache.commons.lang3.mutable.MutableFloat;
import org.apache.commons.lang3.mutable.MutableInt;
import org.apache.commons.lang3.mutable.MutableObject;

@Environment(EnvType.CLIENT)
public class StringSplitter {
    final WidthProvider widthProvider;

    public StringSplitter(WidthProvider widthProvider) {
        this.widthProvider = widthProvider;
    }

    public float stringWidth(@Nullable String string) {
        if (string == null) {
            return 0.0F;
        } else {
            MutableFloat mutableFloat = new MutableFloat();
            StringDecomposer.iterateFormatted(string, Style.EMPTY, (i, style, j) -> {
                mutableFloat.add(this.widthProvider.getWidth(j, style));
                return true;
            });
            return mutableFloat.floatValue();
        }
    }

    public float stringWidth(FormattedText formattedText) {
        MutableFloat mutableFloat = new MutableFloat();
        StringDecomposer.iterateFormatted(formattedText, Style.EMPTY, (i, style, j) -> {
            mutableFloat.add(this.widthProvider.getWidth(j, style));
            return true;
        });
        return mutableFloat.floatValue();
    }

    public float stringWidth(FormattedCharSequence formattedCharSequence) {
        MutableFloat mutableFloat = new MutableFloat();
        formattedCharSequence.accept((i, style, j) -> {
            mutableFloat.add(this.widthProvider.getWidth(j, style));
            return true;
        });
        return mutableFloat.floatValue();
    }

    public int plainIndexAtWidth(String string, int i, Style style) {
        WidthLimitedCharSink widthLimitedCharSink = new WidthLimitedCharSink((float)i);
        StringDecomposer.iterate(string, style, widthLimitedCharSink);
        return widthLimitedCharSink.getPosition();
    }

    public String plainHeadByWidth(String string, int i, Style style) {
        return string.substring(0, this.plainIndexAtWidth(string, i, style));
    }

    public String plainTailByWidth(String string, int i, Style style) {
        MutableFloat mutableFloat = new MutableFloat();
        MutableInt mutableInt = new MutableInt(string.length());
        StringDecomposer.iterateBackwards(string, style, (j, stylex, k) -> {
            float f = mutableFloat.addAndGet(this.widthProvider.getWidth(k, stylex));
            if (f > (float)i) {
                return false;
            } else {
                mutableInt.setValue(j);
                return true;
            }
        });
        return string.substring(mutableInt.intValue());
    }

    public int formattedIndexByWidth(String string, int i, Style style) {
        WidthLimitedCharSink widthLimitedCharSink = new WidthLimitedCharSink((float)i);
        StringDecomposer.iterateFormatted((String)string, style, widthLimitedCharSink);
        return widthLimitedCharSink.getPosition();
    }

    @Nullable
    public Style componentStyleAtWidth(FormattedText formattedText, int i) {
        WidthLimitedCharSink widthLimitedCharSink = new WidthLimitedCharSink((float)i);
        return (Style)formattedText.visit((style, string) -> {
            return StringDecomposer.iterateFormatted((String)string, style, widthLimitedCharSink) ? Optional.empty() : Optional.of(style);
        }, Style.EMPTY).orElse((Object)null);
    }

    @Nullable
    public Style componentStyleAtWidth(FormattedCharSequence formattedCharSequence, int i) {
        WidthLimitedCharSink widthLimitedCharSink = new WidthLimitedCharSink((float)i);
        MutableObject<Style> mutableObject = new MutableObject();
        formattedCharSequence.accept((ix, style, j) -> {
            if (!widthLimitedCharSink.accept(ix, style, j)) {
                mutableObject.setValue(style);
                return false;
            } else {
                return true;
            }
        });
        return (Style)mutableObject.getValue();
    }

    public String formattedHeadByWidth(String string, int i, Style style) {
        return string.substring(0, this.formattedIndexByWidth(string, i, style));
    }

    public FormattedText headByWidth(FormattedText formattedText, int i, Style style) {
        final WidthLimitedCharSink widthLimitedCharSink = new WidthLimitedCharSink((float)i);
        return (FormattedText)formattedText.visit(new FormattedText.StyledContentConsumer<FormattedText>() {
            private final ComponentCollector collector = new ComponentCollector();

            public Optional<FormattedText> accept(Style style, String string) {
                widthLimitedCharSink.resetPosition();
                if (!StringDecomposer.iterateFormatted((String)string, style, widthLimitedCharSink)) {
                    String string2 = string.substring(0, widthLimitedCharSink.getPosition());
                    if (!string2.isEmpty()) {
                        this.collector.append(FormattedText.of(string2, style));
                    }

                    return Optional.of(this.collector.getResultOrEmpty());
                } else {
                    if (!string.isEmpty()) {
                        this.collector.append(FormattedText.of(string, style));
                    }

                    return Optional.empty();
                }
            }
        }, style).orElse(formattedText);
    }

    public List<Span> findSpans(FormattedCharSequence formattedCharSequence, Predicate<Style> predicate) {
        SpanBuilder spanBuilder = new SpanBuilder(predicate);
        formattedCharSequence.accept(spanBuilder);
        return spanBuilder.build();
    }

    public int findLineBreak(String string, int i, Style style) {
        LineBreakFinder lineBreakFinder = new LineBreakFinder((float)i);
        StringDecomposer.iterateFormatted((String)string, style, lineBreakFinder);
        return lineBreakFinder.getSplitPosition();
    }

    public static int getWordPosition(String string, int i, int j, boolean bl) {
        int k = j;
        boolean bl2 = i < 0;
        int l = Math.abs(i);

        for(int m = 0; m < l; ++m) {
            if (bl2) {
                while(bl && k > 0 && (string.charAt(k - 1) == ' ' || string.charAt(k - 1) == '\n')) {
                    --k;
                }

                while(k > 0 && string.charAt(k - 1) != ' ' && string.charAt(k - 1) != '\n') {
                    --k;
                }
            } else {
                int n = string.length();
                int o = string.indexOf(32, k);
                int p = string.indexOf(10, k);
                if (o == -1 && p == -1) {
                    k = -1;
                } else if (o != -1 && p != -1) {
                    k = Math.min(o, p);
                } else if (o != -1) {
                    k = o;
                } else {
                    k = p;
                }

                if (k == -1) {
                    k = n;
                } else {
                    while(bl && k < n && (string.charAt(k) == ' ' || string.charAt(k) == '\n')) {
                        ++k;
                    }
                }
            }
        }

        return k;
    }

    public void splitLines(String string, int i, Style style, boolean bl, LinePosConsumer linePosConsumer) {
        int j = 0;
        int k = string.length();

        LineBreakFinder lineBreakFinder;
        for(Style style2 = style; j < k; style2 = lineBreakFinder.getSplitStyle()) {
            lineBreakFinder = new LineBreakFinder((float)i);
            boolean bl2 = StringDecomposer.iterateFormatted(string, j, style2, style, lineBreakFinder);
            if (bl2) {
                linePosConsumer.accept(style2, j, k);
                break;
            }

            int l = lineBreakFinder.getSplitPosition();
            char c = string.charAt(l);
            int m = c != '\n' && c != ' ' ? l : l + 1;
            linePosConsumer.accept(style2, j, bl ? m : l);
            j = m;
        }

    }

    public List<FormattedText> splitLines(String string, int i, Style style) {
        List<FormattedText> list = Lists.newArrayList();
        this.splitLines(string, i, style, false, (stylex, ix, j) -> {
            list.add(FormattedText.of(string.substring(ix, j), stylex));
        });
        return list;
    }

    public List<FormattedText> splitLines(FormattedText formattedText, int i, Style style) {
        List<FormattedText> list = Lists.newArrayList();
        this.splitLines(formattedText, i, style, (formattedTextx, boolean_) -> {
            list.add(formattedTextx);
        });
        return list;
    }

    public List<FormattedText> splitLines(FormattedText formattedText, int i, Style style, FormattedText formattedText2) {
        List<FormattedText> list = Lists.newArrayList();
        this.splitLines(formattedText, i, style, (formattedText2x, boolean_) -> {
            list.add(boolean_ ? FormattedText.composite(formattedText2, formattedText2x) : formattedText2x);
        });
        return list;
    }

    public void splitLines(FormattedText formattedText, int i, Style style, BiConsumer<FormattedText, Boolean> biConsumer) {
        List<LineComponent> list = Lists.newArrayList();
        formattedText.visit((stylex, string) -> {
            if (!string.isEmpty()) {
                list.add(new LineComponent(string, stylex));
            }

            return Optional.empty();
        }, style);
        FlatComponents flatComponents = new FlatComponents(list);
        boolean bl = true;
        boolean bl2 = false;
        boolean bl3 = false;

        while(true) {
            while(bl) {
                bl = false;
                LineBreakFinder lineBreakFinder = new LineBreakFinder((float)i);
                Iterator var11 = flatComponents.parts.iterator();

                while(var11.hasNext()) {
                    LineComponent lineComponent = (LineComponent)var11.next();
                    boolean bl4 = StringDecomposer.iterateFormatted(lineComponent.contents, 0, lineComponent.style, style, lineBreakFinder);
                    if (!bl4) {
                        int j = lineBreakFinder.getSplitPosition();
                        Style style2 = lineBreakFinder.getSplitStyle();
                        char c = flatComponents.charAt(j);
                        boolean bl5 = c == '\n';
                        boolean bl6 = bl5 || c == ' ';
                        bl2 = bl5;
                        FormattedText formattedText2 = flatComponents.splitAt(j, bl6 ? 1 : 0, style2);
                        biConsumer.accept(formattedText2, bl3);
                        bl3 = !bl5;
                        bl = true;
                        break;
                    }

                    lineBreakFinder.addToOffset(lineComponent.contents.length());
                }
            }

            FormattedText formattedText3 = flatComponents.getRemainder();
            if (formattedText3 != null) {
                biConsumer.accept(formattedText3, bl3);
            } else if (bl2) {
                biConsumer.accept(FormattedText.EMPTY, false);
            }

            return;
        }
    }

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    public interface WidthProvider {
        float getWidth(int var1, Style var2);
    }

    @Environment(EnvType.CLIENT)
    private class WidthLimitedCharSink implements FormattedCharSink {
        private float maxWidth;
        private int position;

        public WidthLimitedCharSink(float f) {
            this.maxWidth = f;
        }

        public boolean accept(int i, Style style, int j) {
            this.maxWidth -= StringSplitter.this.widthProvider.getWidth(j, style);
            if (this.maxWidth >= 0.0F) {
                this.position = i + Character.charCount(j);
                return true;
            } else {
                return false;
            }
        }

        public int getPosition() {
            return this.position;
        }

        public void resetPosition() {
            this.position = 0;
        }
    }

    @Environment(EnvType.CLIENT)
    class SpanBuilder implements FormattedCharSink {
        private final Predicate<Style> predicate;
        private float cursor;
        private final ImmutableList.Builder<Span> spans = ImmutableList.builder();
        private float spanStart;
        private boolean buildingSpan;

        SpanBuilder(Predicate<Style> predicate) {
            this.predicate = predicate;
        }

        public boolean accept(int i, Style style, int j) {
            boolean bl = this.predicate.test(style);
            if (this.buildingSpan != bl) {
                if (bl) {
                    this.startSpan();
                } else {
                    this.endSpan();
                }
            }

            this.cursor += StringSplitter.this.widthProvider.getWidth(j, style);
            return true;
        }

        private void startSpan() {
            this.buildingSpan = true;
            this.spanStart = this.cursor;
        }

        private void endSpan() {
            float f = this.cursor;
            this.spans.add((Object)(new Span(this.spanStart, f)));
            this.buildingSpan = false;
        }

        public List<Span> build() {
            if (this.buildingSpan) {
                this.endSpan();
            }

            return this.spans.build();
        }
    }

    @Environment(EnvType.CLIENT)
    class LineBreakFinder implements FormattedCharSink {
        private final float maxWidth;
        private int lineBreak = -1;
        private Style lineBreakStyle;
        private boolean hadNonZeroWidthChar;
        private float width;
        private int lastSpace;
        private Style lastSpaceStyle;
        private int nextChar;
        private int offset;

        public LineBreakFinder(float f) {
            this.lineBreakStyle = Style.EMPTY;
            this.lastSpace = -1;
            this.lastSpaceStyle = Style.EMPTY;
            this.maxWidth = Math.max(f, 1.0F);
        }

        public boolean accept(int i, Style style, int j) {
            int k = i + this.offset;
            switch (j) {
                case 10:
                    return this.finishIteration(k, style);
                case 32:
                    this.lastSpace = k;
                    this.lastSpaceStyle = style;
                default:
                    float f = StringSplitter.this.widthProvider.getWidth(j, style);
                    this.width += f;
                    if (this.hadNonZeroWidthChar && this.width > this.maxWidth) {
                        return this.lastSpace != -1 ? this.finishIteration(this.lastSpace, this.lastSpaceStyle) : this.finishIteration(k, style);
                    } else {
                        this.hadNonZeroWidthChar |= f != 0.0F;
                        this.nextChar = k + Character.charCount(j);
                        return true;
                    }
            }
        }

        private boolean finishIteration(int i, Style style) {
            this.lineBreak = i;
            this.lineBreakStyle = style;
            return false;
        }

        private boolean lineBreakFound() {
            return this.lineBreak != -1;
        }

        public int getSplitPosition() {
            return this.lineBreakFound() ? this.lineBreak : this.nextChar;
        }

        public Style getSplitStyle() {
            return this.lineBreakStyle;
        }

        public void addToOffset(int i) {
            this.offset += i;
        }
    }

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    public interface LinePosConsumer {
        void accept(Style var1, int var2, int var3);
    }

    @Environment(EnvType.CLIENT)
    private static class FlatComponents {
        final List<LineComponent> parts;
        private String flatParts;

        public FlatComponents(List<LineComponent> list) {
            this.parts = list;
            this.flatParts = (String)list.stream().map((lineComponent) -> {
                return lineComponent.contents;
            }).collect(Collectors.joining());
        }

        public char charAt(int i) {
            return this.flatParts.charAt(i);
        }

        public FormattedText splitAt(int i, int j, Style style) {
            ComponentCollector componentCollector = new ComponentCollector();
            ListIterator<LineComponent> listIterator = this.parts.listIterator();
            int k = i;
            boolean bl = false;

            while(listIterator.hasNext()) {
                LineComponent lineComponent = (LineComponent)listIterator.next();
                String string = lineComponent.contents;
                int l = string.length();
                String string3;
                if (!bl) {
                    if (k > l) {
                        componentCollector.append(lineComponent);
                        listIterator.remove();
                        k -= l;
                    } else {
                        string3 = string.substring(0, k);
                        if (!string3.isEmpty()) {
                            componentCollector.append(FormattedText.of(string3, lineComponent.style));
                        }

                        k += j;
                        bl = true;
                    }
                }

                if (bl) {
                    if (k <= l) {
                        string3 = string.substring(k);
                        if (string3.isEmpty()) {
                            listIterator.remove();
                        } else {
                            listIterator.set(new LineComponent(string3, style));
                        }
                        break;
                    }

                    listIterator.remove();
                    k -= l;
                }
            }

            this.flatParts = this.flatParts.substring(i + j);
            return componentCollector.getResultOrEmpty();
        }

        @Nullable
        public FormattedText getRemainder() {
            ComponentCollector componentCollector = new ComponentCollector();
            List var10000 = this.parts;
            Objects.requireNonNull(componentCollector);
            var10000.forEach(componentCollector::append);
            this.parts.clear();
            return componentCollector.getResult();
        }
    }

    @Environment(EnvType.CLIENT)
    static class LineComponent implements FormattedText {
        final String contents;
        final Style style;

        public LineComponent(String string, Style style) {
            this.contents = string;
            this.style = style;
        }

        public <T> Optional<T> visit(FormattedText.ContentConsumer<T> contentConsumer) {
            return contentConsumer.accept(this.contents);
        }

        public <T> Optional<T> visit(FormattedText.StyledContentConsumer<T> styledContentConsumer, Style style) {
            return styledContentConsumer.accept(this.style.applyTo(style), this.contents);
        }
    }

    @Environment(EnvType.CLIENT)
    public static record Span(float left, float right) {
        public Span(float f, float g) {
            this.left = f;
            this.right = g;
        }

        public float left() {
            return this.left;
        }

        public float right() {
            return this.right;
        }
    }
}

