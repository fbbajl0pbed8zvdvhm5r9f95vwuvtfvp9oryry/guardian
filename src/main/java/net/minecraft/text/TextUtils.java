package net.minecraft.text;

import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.command.TargetSelector;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.EntityNotFoundException;
import net.minecraft.server.command.source.CommandSource;

public class TextUtils {
    public static Text updateForEntity(CommandSource commandSource, Text text, Entity entity) throws CommandException {
        Text text2;
        if (text instanceof ScoreText) {
            ScoreText scoreText = (ScoreText)text;
            String string = scoreText.getOwner();
            if (TargetSelector.isValid(string)) {
                List<Entity> list = TargetSelector.select(commandSource, string, Entity.class);
                if (list.size() != 1) {
                    throw new EntityNotFoundException("commands.generic.selector.notFound", string);
                }

                Entity entity2 = list.get(0);
                if (entity2 instanceof PlayerEntity) {
                    string = entity2.getName();
                } else {
                    string = entity2.getUuidString();
                }
            }

            String string2 = entity != null && string.equals("*") ? entity.getName() : string;
            text2 = new ScoreText(string2, scoreText.getObjective());
            ((ScoreText)text2).setValue(scoreText.getContent());
            ((ScoreText)text2).resolve(commandSource);
        } else if (text instanceof SelectorText) {
            String string3 = ((SelectorText)text).getPattern();
            text2 = TargetSelector.getSelectionAsText(commandSource, string3);
            if (text2 == null) {
                text2 = new LiteralText("");
            }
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
                    objects[i] = updateForEntity(commandSource, (Text)object, entity);
                }
            }

            text2 = new TranslatableText(((TranslatableText)text).getKey(), objects);
        }

        Style style = text.getStyle();
        if (style != null) {
            text2.setStyle(style.deepCopy());
        }

        for (Text text8 : text.getSiblings()) {
            text2.append(updateForEntity(commandSource, text8, entity));
        }

        return text2;
    }
}

