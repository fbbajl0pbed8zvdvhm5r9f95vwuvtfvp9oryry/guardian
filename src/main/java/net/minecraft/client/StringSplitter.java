package net.minecraft.client;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Optional;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextComponent;
import org.apache.commons.lang3.mutable.MutableFloat;
import org.apache.commons.lang3.mutable.MutableInt;

@Environment(EnvType.CLIENT)
public class StringSplitter {
    private final WidthProvider widthProvider;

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

    public float stringWidth(Component component) {
        MutableFloat mutableFloat = new MutableFloat();
        StringDecomposer.iterateFormatted(component, Style.EMPTY, (i, style, j) -> {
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

    @Nullable
    public Component componentAtWidth(Component component, int i) {
        WidthLimitedCharSink widthLimitedCharSink = new WidthLimitedCharSink((float)i);
        return (Component)component.visit((style, string) -> {
            return !StringDecomposer.iterateFormatted((String)string, style, widthLimitedCharSink) ? Optional.of((new TextComponent(string)).setStyle(style)) : Optional.empty();
        }, Style.EMPTY).orElse((Object)null);
    }

    public MutableComponent headByWidth(Component component, int i, Style style) {
        final WidthLimitedCharSink widthLimitedCharSink = new WidthLimitedCharSink((float)i);
        Optional var10000 = component.visit(new Component.StyledContentConsumer<MutableComponent>() {
            private final ComponentCollector collector = new ComponentCollector();

            public Optional<MutableComponent> accept(Style style, String string) {
                widthLimitedCharSink.resetPosition();
                if (!StringDecomposer.iterateFormatted((String)string, style, widthLimitedCharSink)) {
                    String string2 = string.substring(0, widthLimitedCharSink.getPosition());
                    if (!string2.isEmpty()) {
                        this.collector.append((new TextComponent(string2)).withStyle(style));
                    }

                    return Optional.of(this.collector.getResultOrEmpty());
                } else {
                    if (!string.isEmpty()) {
                        this.collector.append((new TextComponent(string)).withStyle(style));
                    }

                    return Optional.empty();
                }
            }
        }, style);
        component.getClass();
        return (MutableComponent)var10000.orElseGet(component::mutableCopy);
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

    public List<Component> splitLines(String string, int i, Style style) {
        List<Component> list = Lists.newArrayList();
        this.splitLines(string, i, style, false, (stylex, ix, j) -> {
            list.add((new TextComponent(string.substring(ix, j))).setStyle(stylex));
        });
        return list;
    }

    public List<Component> splitLines(Component component, int i, Style style) {
        List<Component> list = Lists.newArrayList();
        List<LineComponent> list2 = Lists.newArrayList();
        component.visit((stylex, string) -> {
            if (!string.isEmpty()) {
                list2.add(new LineComponent(string, stylex));
            }

            return Optional.empty();
        }, style);
        FlatComponents flatComponents = new FlatComponents(list2);
        boolean bl = true;
        boolean bl2 = false;

        while(true) {
            while(bl) {
                bl = false;
                LineBreakFinder lineBreakFinder = new LineBreakFinder((float)i);
                Iterator var10 = flatComponents.parts.iterator();

                while(var10.hasNext()) {
                    LineComponent lineComponent = (LineComponent)var10.next();
                    boolean bl3 = StringDecomposer.iterateFormatted(lineComponent.contents, 0, lineComponent.style, style, lineBreakFinder);
                    if (!bl3) {
                        int j = lineBreakFinder.getSplitPosition();
                        Style style2 = lineBreakFinder.getSplitStyle();
                        char c = flatComponents.charAt(j);
                        boolean bl4 = c == '\n';
                        boolean bl5 = bl4 || c == ' ';
                        bl2 = bl4;
                        list.add(flatComponents.splitAt(j, bl5 ? 1 : 0, style2));
                        bl = true;
                        break;
                    }

                    lineBreakFinder.addToOffset(lineComponent.contents.length());
                }
            }

            Component component2 = flatComponents.getRemainder();
            if (component2 != null) {
                list.add(component2);
            } else if (bl2) {
                list.add((new TextComponent("")).withStyle(style));
            }

            return list;
        }
    }

    @Environment(EnvType.CLIENT)
    static class FlatComponents {
        private final List<LineComponent> parts;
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

        public Component splitAt(int i, int j, Style style) {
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
                        componentCollector.append(lineComponent.toComponent());
                        listIterator.remove();
                        k -= l;
                    } else {
                        string3 = string.substring(0, k);
                        if (!string3.isEmpty()) {
                            componentCollector.append((new TextComponent(string3)).setStyle(lineComponent.style));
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
        public Component getRemainder() {
            ComponentCollector componentCollector = new ComponentCollector();
            this.parts.forEach((lineComponent) -> {
                componentCollector.append(lineComponent.toComponent());
            });
            this.parts.clear();
            return componentCollector.getResult();
        }
    }

    @Environment(EnvType.CLIENT)
    static class LineComponent {
        private final String contents;
        private final Style style;

        public LineComponent(String string, Style style) {
            this.contents = string;
            this.style = style;
        }

        public MutableComponent toComponent() {
            return (new TextComponent(this.contents)).setStyle(this.style);
        }
    }

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    public interface LinePosConsumer {
        void accept(Style var1, int var2, int var3);
    }

    @Environment(EnvType.CLIENT)
    class LineBreakFinder implements StringDecomposer.Output {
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

        public boolean onChar(int i, Style style, int j) {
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

    @Environment(EnvType.CLIENT)
    class WidthLimitedCharSink implements StringDecomposer.Output {
        private float maxWidth;
        private int position;

        public WidthLimitedCharSink(float f) {
            this.maxWidth = f;
        }

        public boolean onChar(int i, Style style, int j) {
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

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    public interface WidthProvider {
        float getWidth(int var1, Style var2);
    }
}

