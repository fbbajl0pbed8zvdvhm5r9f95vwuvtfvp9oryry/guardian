package net.minecraft.text;

import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import com.google.common.collect.Streams;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

public abstract class BaseText implements Text {
    protected List<Text> siblings = Lists.newArrayList();
    private Style style;

    @Override
    public Text append(Text text) {
        text.getStyle().setParent(this.getStyle());
        this.siblings.add(text);
        return this;
    }

    @Override
    public List<Text> getSiblings() {
        return this.siblings;
    }

    @Override
    public Text append(String string) {
        return this.append(new LiteralText(string));
    }

    @Override
    public Text setStyle(Style style) {
        this.style = style;

        for (Text text : this.siblings) {
            text.getStyle().setParent(this.getStyle());
        }

        return this;
    }

    @Override
    public Style getStyle() {
        if (this.style == null) {
            this.style = new Style();

            for (Text text : this.siblings) {
                text.getStyle().setParent(this.style);
            }
        }

        return this.style;
    }

    @Override
    public Iterator<Text> iterator() {
        return Iterators.concat(Iterators.forArray(this), concatenate(this.siblings));
    }

    @Override
    public final String getString() {
        StringBuilder stringBuilder = new StringBuilder();

        for (Text text : this) {
            stringBuilder.append(text.getContent());
        }

        return stringBuilder.toString();
    }

    @Override
    public final String getFormattedString() {
        StringBuilder stringBuilder = new StringBuilder();

        for (Text text : this) {
            String string = text.getContent();
            if (!string.isEmpty()) {
                stringBuilder.append(text.getStyle().asString());
                stringBuilder.append(string);
                stringBuilder.append(Formatting.RESET);
            }
        }

        return stringBuilder.toString();
    }

    public static Iterator<Text> concatenate(Iterable<Text> iterable) {
        return Streams.stream(iterable).flatMap(Streams::stream).map(text -> {
            Text text2 = text.copy();
            text2.setStyle(text.getStyle().copy());
            return text2;
        }).iterator();
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof BaseText)) {
            return false;
        }

        BaseText baseText = (BaseText)object;
        return this.siblings.equals(baseText.siblings) && this.getStyle().equals(baseText.getStyle());
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.getStyle(), this.siblings);
    }

    @Override
    public String toString() {
        return "BaseComponent{style=" + this.style + ", siblings=" + this.siblings + '}';
    }
}

