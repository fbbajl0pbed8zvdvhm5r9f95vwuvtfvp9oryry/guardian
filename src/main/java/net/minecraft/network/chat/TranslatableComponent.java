package net.minecraft.network.chat;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Lists;
import com.google.common.collect.Streams;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Arrays;
import java.util.IllegalFormatException;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.locale.Language;
import net.minecraft.world.entity.Entity;

public class TranslatableComponent extends BaseComponent implements ContextAwareComponent {
    private static final Language DEFAULT_LANGUAGE = new Language();
    private static final Language LANGUAGE = Language.getInstance();
    private final String key;
    private final Object[] args;
    private final Object decomposeLock = new Object();
    private long decomposedLanguageTime = -1L;
    protected final List<Component> decomposedParts = Lists.newArrayList();
    public static final Pattern FORMAT_PATTERN = Pattern.compile("%(?:(\\d+)\\$)?([A-Za-z%]|$)");

    public TranslatableComponent(String string, Object... objects) {
        this.key = string;
        this.args = objects;

        for(int i = 0; i < objects.length; ++i) {
            Object object = objects[i];
            if (object instanceof Component) {
                Component component = ((Component)object).deepCopy();
                this.args[i] = component;
                component.getStyle().inheritFrom(this.getStyle());
            } else if (object == null) {
                this.args[i] = "null";
            }
        }

    }

    @VisibleForTesting
    synchronized void decompose() {
        synchronized(this.decomposeLock) {
            long l = LANGUAGE.getLastUpdateTime();
            if (l == this.decomposedLanguageTime) {
                return;
            }

            this.decomposedLanguageTime = l;
            this.decomposedParts.clear();
        }

        try {
            this.decomposeTemplate(LANGUAGE.getElement(this.key));
        } catch (TranslatableFormatException var6) {
            this.decomposedParts.clear();

            try {
                this.decomposeTemplate(DEFAULT_LANGUAGE.getElement(this.key));
            } catch (TranslatableFormatException var5) {
                throw var6;
            }
        }

    }

    protected void decomposeTemplate(String string) {
        Matcher matcher = FORMAT_PATTERN.matcher(string);

        try {
            int i = 0;

            int j;
            int l;
            for(j = 0; matcher.find(j); j = l) {
                int k = matcher.start();
                l = matcher.end();
                if (k > j) {
                    Component component = new TextComponent(String.format(string.substring(j, k)));
                    component.getStyle().inheritFrom(this.getStyle());
                    this.decomposedParts.add(component);
                }

                String string2 = matcher.group(2);
                String string3 = string.substring(k, l);
                if ("%".equals(string2) && "%%".equals(string3)) {
                    Component component2 = new TextComponent("%");
                    component2.getStyle().inheritFrom(this.getStyle());
                    this.decomposedParts.add(component2);
                } else {
                    if (!"s".equals(string2)) {
                        throw new TranslatableFormatException(this, "Unsupported format: '" + string3 + "'");
                    }

                    String string4 = matcher.group(1);
                    int m = string4 != null ? Integer.parseInt(string4) - 1 : i++;
                    if (m < this.args.length) {
                        this.decomposedParts.add(this.getComponent(m));
                    }
                }
            }

            if (j < string.length()) {
                Component component3 = new TextComponent(String.format(string.substring(j)));
                component3.getStyle().inheritFrom(this.getStyle());
                this.decomposedParts.add(component3);
            }

        } catch (IllegalFormatException var11) {
            throw new TranslatableFormatException(this, var11);
        }
    }

    private Component getComponent(int i) {
        if (i >= this.args.length) {
            throw new TranslatableFormatException(this, i);
        } else {
            Object object = this.args[i];
            Object component2;
            if (object instanceof Component) {
                component2 = (Component)object;
            } else {
                component2 = new TextComponent(object == null ? "null" : object.toString());
                ((Component)component2).getStyle().inheritFrom(this.getStyle());
            }

            return (Component)component2;
        }
    }

    public Component setStyle(Style style) {
        super.setStyle(style);
        Object[] var2 = this.args;
        int var3 = var2.length;

        for(int var4 = 0; var4 < var3; ++var4) {
            Object object = var2[var4];
            if (object instanceof Component) {
                ((Component)object).getStyle().inheritFrom(this.getStyle());
            }
        }

        if (this.decomposedLanguageTime > -1L) {
            Iterator var6 = this.decomposedParts.iterator();

            while(var6.hasNext()) {
                Component component = (Component)var6.next();
                component.getStyle().inheritFrom(style);
            }
        }

        return this;
    }

    public Stream<Component> stream() {
        this.decompose();
        return Streams.concat(this.decomposedParts.stream(), this.siblings.stream()).flatMap(Component::stream);
    }

    public String getContents() {
        this.decompose();
        StringBuilder stringBuilder = new StringBuilder();
        Iterator var2 = this.decomposedParts.iterator();

        while(var2.hasNext()) {
            Component component = (Component)var2.next();
            stringBuilder.append(component.getContents());
        }

        return stringBuilder.toString();
    }

    public TranslatableComponent copy() {
        Object[] objects = new Object[this.args.length];

        for(int i = 0; i < this.args.length; ++i) {
            if (this.args[i] instanceof Component) {
                objects[i] = ((Component)this.args[i]).deepCopy();
            } else {
                objects[i] = this.args[i];
            }
        }

        return new TranslatableComponent(this.key, objects);
    }

    public Component resolve(@Nullable CommandSourceStack commandSourceStack, @Nullable Entity entity, int i) throws CommandSyntaxException {
        Object[] objects = new Object[this.args.length];

        for(int j = 0; j < objects.length; ++j) {
            Object object = this.args[j];
            if (object instanceof Component) {
                objects[j] = ComponentUtils.updateForEntity(commandSourceStack, (Component)object, entity, i);
            } else {
                objects[j] = object;
            }
        }

        return new TranslatableComponent(this.key, objects);
    }

    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (!(object instanceof TranslatableComponent)) {
            return false;
        } else {
            TranslatableComponent translatableComponent = (TranslatableComponent)object;
            return Arrays.equals(this.args, translatableComponent.args) && this.key.equals(translatableComponent.key) && super.equals(object);
        }
    }

    public int hashCode() {
        int i = super.hashCode();
        i = 31 * i + this.key.hashCode();
        i = 31 * i + Arrays.hashCode(this.args);
        return i;
    }

    public String toString() {
        return "TranslatableComponent{key='" + this.key + '\'' + ", args=" + Arrays.toString(this.args) + ", siblings=" + this.siblings + ", style=" + this.getStyle() + '}';
    }

    public String getKey() {
        return this.key;
    }

    public Object[] getArgs() {
        return this.args;
    }
}

