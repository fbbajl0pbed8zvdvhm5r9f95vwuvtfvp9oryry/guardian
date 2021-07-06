package net.minecraft.network.chat;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Optional;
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
    protected final Optional<Component> separator;

    public SelectorComponent(String pattern, Optional<Component> separator) {
        this.pattern = pattern;
        this.separator = separator;
        EntitySelector entitySelector = null;

        try {
            EntitySelectorParser entitySelectorParser = new EntitySelectorParser(new StringReader(pattern));
            entitySelector = entitySelectorParser.parse();
        } catch (CommandSyntaxException commandSyntaxException) {
            LOGGER.warn("Invalid selector component: {}: {}", pattern, commandSyntaxException.getMessage());
        }

        this.selector = entitySelector;
    }

    /**
     * Gets the selector of this component, in plain text.
     */
    public String getPattern() {
        return this.pattern;
    }

    @Nullable
    public EntitySelector getSelector() {
        return this.selector;
    }

    public Optional<Component> getSeparator() {
        return this.separator;
    }

    @Override
    public MutableComponent resolve(@Nullable CommandSourceStack commandSourceStack, @Nullable Entity entity, int recursionDepth) throws CommandSyntaxException {
        if (commandSourceStack != null && this.selector != null) {
            Optional<? extends Component> optional = ComponentUtils.updateForEntity(commandSourceStack, this.separator, entity, recursionDepth);
            return ComponentUtils.formatList(this.selector.findEntities(commandSourceStack), optional, Entity::getDisplayName);
        } else {
            return new TextComponent("");
        }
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
        return new SelectorComponent(this.pattern, this.separator);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else {
            return !(object instanceof SelectorComponent selectorComponent) ? false : this.pattern.equals(selectorComponent.pattern) && super.equals(object);
        }
    }

    @Override
    public String toString() {
        return "SelectorComponent{pattern='" + this.pattern + "', siblings=" + this.siblings + ", style=" + this.getStyle() + "}";
    }
}

