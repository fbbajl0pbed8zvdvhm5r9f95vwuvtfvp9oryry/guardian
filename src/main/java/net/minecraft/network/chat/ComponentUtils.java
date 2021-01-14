package net.minecraft.network.chat;

import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.Message;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.world.entity.Entity;

public class ComponentUtils {
    /**
     * Merge the component's styles with the given Style.
     */
    public static MutableComponent mergeStyles(MutableComponent component, Style style) {
        if (style.isEmpty()) {
            return component;
        } else {
            Style style2 = component.getStyle();
            if (style2.isEmpty()) {
                return component.setStyle(style);
            } else {
                return style2.equals(style) ? component : component.setStyle(style2.applyTo(style));
            }
        }
    }

    public static MutableComponent updateForEntity(
        @Nullable CommandSourceStack commandSourceStack, Component component, @Nullable Entity entity, int recursionDepth
    ) throws CommandSyntaxException {
        if (recursionDepth > 100) {
            return component.copy();
        }

        MutableComponent mutableComponent = component instanceof ContextAwareComponent
            ? ((ContextAwareComponent)component).resolve(commandSourceStack, entity, recursionDepth + 1)
            : component.plainCopy();

        for (Component component2 : component.getSiblings()) {
            mutableComponent.append(updateForEntity(commandSourceStack, component2, entity, recursionDepth + 1));
        }

        return mutableComponent.withStyle(resolveStyle(commandSourceStack, component.getStyle(), entity, recursionDepth));
    }

    private static Style resolveStyle(@Nullable CommandSourceStack commandSourceStack, Style style, @Nullable Entity entity, int recursionDepth) throws CommandSyntaxException {
        HoverEvent hoverEvent = style.getHoverEvent();
        if (hoverEvent != null) {
            Component component = hoverEvent.getValue(HoverEvent.Action.SHOW_TEXT);
            if (component != null) {
                HoverEvent hoverEvent2 = new HoverEvent(HoverEvent.Action.SHOW_TEXT, updateForEntity(commandSourceStack, component, entity, recursionDepth + 1));
                return style.withHoverEvent(hoverEvent2);
            }
        }

        return style;
    }

    public static Component getDisplayName(GameProfile profile) {
        if (profile.getName() != null) {
            return new TextComponent(profile.getName());
        } else {
            return profile.getId() != null ? new TextComponent(profile.getId().toString()) : new TextComponent("(unknown)");
        }
    }

    public static Component formatList(Collection<String> elements) {
        return formatAndSortList(elements, string -> new TextComponent(string).withStyle(ChatFormatting.GREEN));
    }

    public static <T extends Comparable<T>> Component formatAndSortList(Collection<T> elements, Function<T, Component> componentExtractor) {
        if (elements.isEmpty()) {
            return TextComponent.EMPTY;
        }

        if (elements.size() == 1) {
            return componentExtractor.apply(elements.iterator().next());
        }

        List<T> list = Lists.newArrayList(elements);
        list.sort(Comparable::compareTo);
        return formatList(list, componentExtractor);
    }

    public static <T> MutableComponent formatList(Collection<T> collection, Function<T, Component> function) {
        if (collection.isEmpty()) {
            return new TextComponent("");
        }

        if (collection.size() == 1) {
            return function.apply(collection.iterator().next()).copy();
        }

        MutableComponent mutableComponent = new TextComponent("");
        boolean bl = true;

        for (T object : collection) {
            if (!bl) {
                mutableComponent.append(new TextComponent(", ").withStyle(ChatFormatting.GRAY));
            }

            mutableComponent.append(function.apply(object));
            bl = false;
        }

        return mutableComponent;
    }

    /**
     * Wraps the text with square brackets.
     */
    public static MutableComponent wrapInSquareBrackets(Component toWrap) {
        return new TranslatableComponent("chat.square_brackets", toWrap);
    }

    public static Component fromMessage(Message message) {
        return message instanceof Component ? (Component)message : new TextComponent(message.getString());
    }
}

