package net.minecraft.network.chat;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.commands.arguments.selector.EntitySelectorParser;
import net.minecraft.world.entity.Entity;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * A component which shows the display names of entities selected by an {@link EntitySelector}.
 */
public class SelectorComponent extends BaseComponent implements ContextAwareComponent {
    private static final Logger LOGGER = LogManager.getLogger();
    /**
     * The selector used to find the matching entities of this text component
     */
    private final String pattern;
    @Nullable
    private final EntitySelector selector;

    public SelectorComponent(String string) {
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

    /**
     * Gets the selector of this component, in plain text.
     */
    public String getPattern() {
        return this.pattern;
    }

    @Override
    public MutableComponent resolve(@Nullable CommandSourceStack commandSourceStack, @Nullable Entity entity, int recursionDepth) throws CommandSyntaxException {
        return commandSourceStack != null && this.selector != null
            ? EntitySelector.joinNames(this.selector.findEntities(commandSourceStack))
            : new TextComponent("");
    }

    /**
     * Gets the raw content of this component (but not its sibling components), without any formatting codes. For example, this is the raw text in a {@link TextComponentString}, but it's the translated text for a {@link TextComponentTranslation} and it's the score value for a {@link TextComponentScore}.
     */
    @Override
    public String getContents() {
        return this.pattern;
    }

    /**
     * Creates a copy of this component, losing any style or siblings.
     */
    public SelectorComponent plainCopy() {
        return new SelectorComponent(this.pattern);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof SelectorComponent)) {
            return false;
        }

        SelectorComponent selectorComponent = (SelectorComponent)object;
        return this.pattern.equals(selectorComponent.pattern) && super.equals(object);
    }

    @Override
    public String toString() {
        return "SelectorComponent{pattern='" + this.pattern + '\'' + ", siblings=" + this.siblings + ", style=" + this.getStyle() + '}';
    }
}

