package net.minecraft.text;

import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.Message;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.unmapped.C_38850284;

public class TextUtils {
    public static Text mergeStyles(Text text, Style style) {
        if (style.isEmpty()) {
            return text;
        } else {
            return text.getStyle().isEmpty() ? text.setStyle(style.deepCopy()) : new LiteralText("").append(text).setStyle(style.deepCopy());
        }
    }

    public static Text m_58513138(@Nullable CommandSourceStack commandSourceStack, Text text, @Nullable Entity entity, int i) throws CommandSyntaxException {
        if (i > 100) {
            return text;
        }

        i++;
        Text text2 = text instanceof C_38850284 ? ((C_38850284)text).m_26995187(commandSourceStack, entity, i) : text.copy();

        for (Text text3 : text.getSiblings()) {
            text2.append(m_58513138(commandSourceStack, text3, entity, i));
        }

        return mergeStyles(text2, text.getStyle());
    }

    public static Text getDisplayName(GameProfile gameProfile) {
        if (gameProfile.getName() != null) {
            return new LiteralText(gameProfile.getName());
        } else {
            return gameProfile.getId() != null ? new LiteralText(gameProfile.getId().toString()) : new LiteralText("(unknown)");
        }
    }

    public static Text formatList(Collection<String> collection) {
        return formatList(collection, string -> new LiteralText(string).setFormatting(Formatting.GREEN));
    }

    public static <T extends Comparable<T>> Text formatList(Collection<T> collection, Function<T, Text> function) {
        if (collection.isEmpty()) {
            return new LiteralText("");
        }

        if (collection.size() == 1) {
            return function.apply(collection.iterator().next());
        }

        List<T> list = Lists.newArrayList(collection);
        list.sort(Comparable::compareTo);
        return join(collection, function);
    }

    public static <T> Text join(Collection<T> collection, Function<T, Text> function) {
        if (collection.isEmpty()) {
            return new LiteralText("");
        }

        if (collection.size() == 1) {
            return function.apply(collection.iterator().next());
        }

        Text text = new LiteralText("");
        boolean bl = true;

        for (T object : collection) {
            if (!bl) {
                text.append(new LiteralText(", ").setFormatting(Formatting.GRAY));
            }

            text.append(function.apply(object));
            bl = false;
        }

        return text;
    }

    public static Text wrapInSquareBrackets(Text text) {
        return new LiteralText("[").append(text).append("]");
    }

    public static Text fromMessage(Message message) {
        return message instanceof Text ? (Text)message : new LiteralText(message.getString());
    }
}

