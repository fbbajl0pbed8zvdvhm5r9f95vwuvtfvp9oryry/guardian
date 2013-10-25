package net.minecraft.text;

import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1978;
import net.minecraft.class_1979;
import net.minecraft.util.Formatting;

public abstract class BaseText implements Text {
    protected List siblings = Lists.newArrayList();
    private Style style;

    @Override
    public Text append(Text var1) {
        var1.getStyle().setParent(this.getStyle());
        this.siblings.add(var1);
        return this;
    }

    @Override
    public List getSiblings() {
        return this.siblings;
    }

    @Override
    public Text append(String var1) {
        return this.append(new LiteralText(var1));
    }

    @Override
    public Text setStyle(Style var1) {
        this.style = var1;

        for (Text var3 : this.siblings) {
            var3.getStyle().setParent(this.getStyle());
        }

        return this;
    }

    @Override
    public Style getStyle() {
        if (this.style == null) {
            this.style = new Style();

            for (Text var2 : this.siblings) {
                var2.getStyle().setParent(this.style);
            }
        }

        return this.style;
    }

    @Override
    public Iterator iterator() {
        return Iterators.concat(Iterators.forArray(this), method_7458(this.siblings));
    }

    @Override
    public final String asUnformattedString() {
        StringBuilder var1 = new StringBuilder();

        for (Text var3 : this) {
            var1.append(var3.computeValue());
        }

        return var1.toString();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public final String asFormattedString() {
        StringBuilder var1 = new StringBuilder();

        for (Text var3 : this) {
            var1.append(var3.getStyle().asString());
            var1.append(var3.computeValue());
            var1.append(Formatting.RESET);
        }

        return var1.toString();
    }

    public static Iterator method_7458(Iterable var0) {
        Iterator var1 = Iterators.concat(Iterators.transform(var0.iterator(), new class_1978()));
        return Iterators.transform(var1, new class_1979());
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        }

        if (!(var1 instanceof BaseText)) {
            return false;
        }

        BaseText var2 = (BaseText)var1;
        return this.siblings.equals(var2.siblings) && this.getStyle().equals(var2.getStyle());
    }

    @Override
    public int hashCode() {
        return 31 * this.style.hashCode() + this.siblings.hashCode();
    }

    @Override
    public String toString() {
        return "BaseComponent{style=" + this.style + ", siblings=" + this.siblings + '}';
    }
}

