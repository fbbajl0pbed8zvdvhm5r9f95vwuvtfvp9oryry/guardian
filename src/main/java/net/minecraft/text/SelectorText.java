package net.minecraft.text;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import javax.annotation.Nullable;
import net.minecraft.command.argument.EntitySelector;
import net.minecraft.command.argument.EntitySelectorParser;
import net.minecraft.server.command.source.CommandSourceStack;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SelectorText extends BaseText {
    private static final Logger LOGGER = LogManager.getLogger();
    private final String pattern;
    @Nullable
    private final EntitySelector selector;

    public SelectorText(String string) {
        this.pattern = string;
        EntitySelector entitySelector = null;

        try {
            EntitySelectorParser entitySelectorParser = new EntitySelectorParser(new StringReader(string));
            entitySelector = entitySelectorParser.parse();
        } catch (CommandSyntaxException commandSyntaxException) {
            LOGGER.warn("Invalid selector component: {}", string, commandSyntaxException.getMessage());
        }

        this.selector = entitySelector;
    }

    public String getPattern() {
        return this.pattern;
    }

    public Text resolve(CommandSourceStack commandSourceStack) throws CommandSyntaxException {
        return this.selector == null ? new LiteralText("") : EntitySelector.joinNames(this.selector.findEntities(commandSourceStack));
    }

    @Override
    public String getContent() {
        return this.pattern;
    }

    public SelectorText copy() {
        SelectorText selectorText = new SelectorText(this.pattern);
        selectorText.setStyle(this.getStyle().deepCopy());

        for (Text text : this.getSiblings()) {
            selectorText.append(text.copy());
        }

        return selectorText;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof SelectorText)) {
            return false;
        }

        SelectorText selectorText = (SelectorText)object;
        return this.pattern.equals(selectorText.pattern) && super.equals(object);
    }

    @Override
    public String toString() {
        return "SelectorComponent{pattern='" + this.pattern + '\'' + ", siblings=" + this.siblings + ", style=" + this.getStyle() + '}';
    }
}

