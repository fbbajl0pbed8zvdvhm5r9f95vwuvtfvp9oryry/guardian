package net.minecraft.world.level.storage.loot.functions;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.UnaryOperator;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.slf4j.Logger;

/**
 * LootItemFunction that sets a stack's name.
 * The Component for the name is optionally resolved relative to a given {@link LootContext.EntityTarget} for entity-sensitive component data such as scoreboard scores.
 */
public class SetNameFunction extends LootItemConditionalFunction {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final Codec<SetNameFunction> CODEC = RecordCodecBuilder.create(
        instance -> commonFields(instance)
            .and(
                instance.group(
                    ExtraCodecs.strictOptionalField(ComponentSerialization.CODEC, "name").forGetter(setNameFunction -> setNameFunction.name),
                    ExtraCodecs.strictOptionalField(LootContext.EntityTarget.CODEC, "entity").forGetter(setNameFunction -> setNameFunction.resolutionContext)
                )
            )
            .apply(instance, SetNameFunction::new)
    );
    private final Optional<Component> name;
    private final Optional<LootContext.EntityTarget> resolutionContext;

    private SetNameFunction(List<LootItemCondition> conditions, Optional<Component> name, Optional<LootContext.EntityTarget> resolutionContext) {
        super(conditions);
        this.name = name;
        this.resolutionContext = resolutionContext;
    }

    @Override
    public LootItemFunctionType getType() {
        return LootItemFunctions.SET_NAME;
    }

    /**
     * Get the parameters used by this object.
     */
    @Override
    public Set<LootContextParam<?>> getReferencedContextParams() {
        return this.resolutionContext.<Set<LootContextParam<?>>>map(entityTarget -> Set.of(entityTarget.getParam())).orElse(Set.of());
    }

    /**
     * Create a UnaryOperator that resolves Components based on the given LootContext and EntityTarget.
     * This will replace for example score components.
     */
    public static UnaryOperator<Component> createResolver(LootContext lootContext, @Nullable LootContext.EntityTarget resolutionContext) {
        if (resolutionContext != null) {
            Entity entity = lootContext.getParamOrNull(resolutionContext.getParam());
            if (entity != null) {
                CommandSourceStack commandSourceStack = entity.createCommandSourceStack().withPermission(2);
                return component -> {
                    try {
                        return ComponentUtils.updateForEntity(commandSourceStack, component, entity, 0);
                    } catch (CommandSyntaxException commandSyntaxException) {
                        LOGGER.warn("Failed to resolve text component", commandSyntaxException);
                        return component;
                    }
                };
            }
        }

        return component -> component;
    }

    /**
     * Called to perform the actual action of this function, after conditions have been checked.
     */
    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        this.name.ifPresent(component -> stack.setHoverName(createResolver(context, this.resolutionContext.orElse(null)).apply(component)));
        return stack;
    }

    public static LootItemConditionalFunction.Builder<?> setName(Component name) {
        return simpleBuilder(list -> new SetNameFunction(list, Optional.of(name), Optional.empty()));
    }

    public static LootItemConditionalFunction.Builder<?> setName(Component name, LootContext.EntityTarget resolutionContext) {
        return simpleBuilder(list -> new SetNameFunction(list, Optional.of(name), Optional.of(resolutionContext)));
    }
}

