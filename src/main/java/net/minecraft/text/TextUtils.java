package net.minecraft.text;

import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.Message;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.command.argument.EntityArgument;
import net.minecraft.entity.Entity;
import net.minecraft.server.command.source.CommandSourceStack;

public class TextUtils {
    public static Text mergeStyles(Text text, Style style) {
        if (style.isEmpty()) {
            return text;
        } else {
            return text.getStyle().isEmpty() ? text.setStyle(style.deepCopy()) : new LiteralText("").append(text).setStyle(style.deepCopy());
        }
    }

    public static Text updateForEntity(@Nullable CommandSourceStack commandSourceStack, Text text, @Nullable Entity entity) throws CommandSyntaxException {
        Text text2;
        if (text instanceof ScoreText && commandSourceStack != null) {
            ScoreText scoreText = (ScoreText)text;
            String string;
            if (scoreText.getSelector() != null) {
                List<? extends Entity> list = scoreText.getSelector().findEntities(commandSourceStack);
                if (list.isEmpty()) {
                    string = scoreText.getOwner();
                } else {
                    if (list.size() != 1) {
                        throw EntityArgument.TOO_MANY_ENTITIES_EXCEPTION.create();
                    }

                    string = list.get(0).getScoreboardName();
                }
            } else {
                string = scoreText.getOwner();
            }

            String string5 = entity != null && string.equals("*") ? entity.getScoreboardName() : string;
            text2 = new ScoreText(string5, scoreText.getObjective());
            ((ScoreText)text2).setValue(scoreText.getContent());
            ((ScoreText)text2).resolve(commandSourceStack);
        } else if (text instanceof SelectorText && commandSourceStack != null) {
            text2 = ((SelectorText)text).resolve(commandSourceStack);
        } else if (text instanceof LiteralText) {
            text2 = new LiteralText(((LiteralText)text).getRawString());
        } else if (text instanceof KeyBindingText) {
            text2 = new KeyBindingText(((KeyBindingText)text).getName());
        } else {
            if (!(text instanceof TranslatableText)) {
                return text;
            }

            Object[] objects = ((TranslatableText)text).getArgs();

            for (int i = 0; i < objects.length; i++) {
                Object object = objects[i];
                if (object instanceof Text) {
                    objects[i] = updateForEntity(commandSourceStack, (Text)object, entity);
                }
            }

            text2 = new TranslatableText(((TranslatableText)text).getKey(), objects);
        }

        for (Text text8 : text.getSiblings()) {
            text2.append(updateForEntity(commandSourceStack, text8, entity));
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
        return formatList(collection, string -> {
            LiteralText literalText = new LiteralText(string);
            literalText.getStyle().setColor(Formatting.GREEN);
            return literalText;
        });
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
                Text text2 = new LiteralText(", ");
                text2.getStyle().setColor(Formatting.GRAY);
                text.append(text2);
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

