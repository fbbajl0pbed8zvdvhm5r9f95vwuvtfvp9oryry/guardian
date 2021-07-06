package net.minecraft.world.level.storage.loot.entries;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.function.Consumer;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/**
 * Base class for loot pool entry containers that delegate to one or more children.
 * The actual functionality is provided by composing the children into one composed container (see {@link #compose}).
 */
public abstract class CompositeEntryBase extends LootPoolEntryContainer {
    protected final LootPoolEntryContainer[] children;
    private final ComposableEntryContainer composedChildren;

    protected CompositeEntryBase(LootPoolEntryContainer[] children, LootItemCondition[] conditions) {
        super(conditions);
        this.children = children;
        this.composedChildren = this.compose(children);
    }

    @Override
    public void validate(ValidationContext validationContext) {
        super.validate(validationContext);
        if (this.children.length == 0) {
            validationContext.reportProblem("Empty children list");
        }

        for (int i = 0; i < this.children.length; i++) {
            this.children[i].validate(validationContext.forChild(".entry[" + i + "]"));
        }
    }

    /**
     * Compose the given children into one container.
     */
    protected abstract ComposableEntryContainer compose(ComposableEntryContainer[] entries);

    /**
     * Expand this loot pool entry container by calling {@code entryConsumer} with any applicable entries
     * 
     * @return whether this loot pool entry container successfully expanded or not
     */
    @Override
    public final boolean expand(LootContext lootContext, Consumer<LootPoolEntry> entryConsumer) {
        return !this.canRun(lootContext) ? false : this.composedChildren.expand(lootContext, entryConsumer);
    }

    public static <T extends CompositeEntryBase> LootPoolEntryContainer.Serializer<T> createSerializer(
        final CompositeEntryBase.CompositeEntryConstructor<T> factory
    ) {
        return new LootPoolEntryContainer.Serializer<T>() {
            public void serializeCustom(JsonObject object, T context, JsonSerializationContext conditions) {
                object.add("children", conditions.serialize(context.children));
            }

            public final T deserializeCustom(JsonObject object, JsonDeserializationContext context, LootItemCondition[] conditions) {
                LootPoolEntryContainer[] lootPoolEntryContainers = GsonHelper.getAsObject(object, "children", context, LootPoolEntryContainer[].class);
                return factory.create(lootPoolEntryContainers, conditions);
            }
        };
    }

    @FunctionalInterface
    public interface CompositeEntryConstructor<T extends CompositeEntryBase> {
        T create(LootPoolEntryContainer[] lootPoolEntryContainers, LootItemCondition[] lootItemConditions);
    }
}

