package net.minecraft.text;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import javax.annotation.Nullable;
import net.minecraft.command.argument.EntitySelector;
import net.minecraft.command.argument.EntitySelectorParser;
import net.minecraft.entity.Entity;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.unmapped.C_38850284;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SelectorText extends BaseText implements C_38850284 {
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

    @Override
    public Text m_26995187(@Nullable CommandSourceStack commandSourceStack, @Nullable Entity entity, int i) throws CommandSyntaxException {
        return commandSourceStack != null && this.selector != null
            ? EntitySelector.joinNames(this.selector.findEntities(commandSourceStack))
            : new LiteralText("");
    }

    @Override
    public String getContent() {
        return this.pattern;
    }

    public SelectorText copy() {
        return new SelectorText(this.pattern);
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

