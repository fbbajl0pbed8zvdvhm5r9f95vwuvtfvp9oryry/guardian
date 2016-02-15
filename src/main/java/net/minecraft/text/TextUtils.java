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
        Text text2 = null;
        if (text instanceof ScoreText) {
            ScoreText scoreText = (ScoreText)text;
            String string = scoreText.getOwner();
            if (TargetSelector.isValid(string)) {
                List<Entity> list = TargetSelector.select(commandSource, string, Entity.class);
                if (list.size() != 1) {
                    throw new EntityNotFoundException();
                }

                Entity entity2 = list.get(0);
                if (entity2 instanceof PlayerEntity) {
                    string = entity2.getName();
                } else {
                    string = entity2.getUuid().toString();
                }
            }

            text2 = entity != null && string.equals("*")
                ? new ScoreText(entity.getName(), scoreText.getObjective())
                : new ScoreText(string, scoreText.getObjective());
            ((ScoreText)text2).resolve(commandSource);
        } else if (text instanceof SelectorText) {
            String string2 = ((SelectorText)text).getPattern();
            text2 = TargetSelector.getSelectionAsText(commandSource, string2);
            if (text2 == null) {
                text2 = new LiteralText("");
            }
        } else if (text instanceof LiteralText) {
            text2 = new LiteralText(((LiteralText)text).getRawString());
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

        for (Text text3 : text.getSiblings()) {
            text2.append(updateForEntity(commandSource, text3, entity));
        }

        return text2;
    }
}

