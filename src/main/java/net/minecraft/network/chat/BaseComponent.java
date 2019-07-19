package net.minecraft.network.chat;

import com.google.common.collect.Lists;
import com.google.common.collect.Streams;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

public abstract class BaseComponent implements Component {
    protected final List<Component> siblings = Lists.newArrayList();
    private Style style;

    public Component append(Component component) {
        component.getStyle().inheritFrom(this.getStyle());
        this.siblings.add(component);
        return this;
    }

    public List<Component> getSiblings() {
        return this.siblings;
    }

    public Component setStyle(Style style) {
        this.style = style;
        Iterator var2 = this.siblings.iterator();

        while(var2.hasNext()) {
            Component component = (Component)var2.next();
            component.getStyle().inheritFrom(this.getStyle());
        }

        return this;
    }

    public Style getStyle() {
        if (this.style == null) {
            this.style = new Style();
            Iterator var1 = this.siblings.iterator();

            while(var1.hasNext()) {
                Component component = (Component)var1.next();
                component.getStyle().inheritFrom(this.style);
            }
        }

        return this.style;
    }

    public Stream<Component> stream() {
        return Streams.concat(Stream.of(this), this.siblings.stream().flatMap(Component::stream));
    }

    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (!(object instanceof BaseComponent)) {
            return false;
        } else {
            BaseComponent baseComponent = (BaseComponent)object;
            return this.siblings.equals(baseComponent.siblings) && this.getStyle().equals(baseComponent.getStyle());
        }
    }

    public int hashCode() {
        return Objects.hash(new Object[]{this.getStyle(), this.siblings});
    }

    public String toString() {
        return "BaseComponent{style=" + this.style + ", siblings=" + this.siblings + '}';
    }
}

