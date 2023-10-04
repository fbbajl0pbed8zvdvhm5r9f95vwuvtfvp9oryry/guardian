package net.minecraft.world.level.storage.loot.functions;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.util.Function3;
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

public class SetNameFunction extends LootItemConditionalFunction {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final Codec<SetNameFunction> CODEC = RecordCodecBuilder.create((instance) -> {
        return commonFields(instance).and(instance.group(ExtraCodecs.strictOptionalField(ComponentSerialization.CODEC, "name").forGetter((setNameFunction) -> {
            return setNameFunction.name;
        }), ExtraCodecs.strictOptionalField(LootContext.EntityTarget.CODEC, "entity").forGetter((setNameFunction) -> {
            return setNameFunction.resolutionContext;
        }))).apply(instance, (Function3)(SetNameFunction::new));
    });
    private final Optional<Component> name;
    private final Optional<LootContext.EntityTarget> resolutionContext;

    private SetNameFunction(List<LootItemCondition> list, Optional<Component> optional, Optional<LootContext.EntityTarget> optional2) {
        super(list);
        this.name = optional;
        this.resolutionContext = optional2;
    }

    public LootItemFunctionType getType() {
        return LootItemFunctions.SET_NAME;
    }

    public Set<LootContextParam<?>> getReferencedContextParams() {
        return (Set)this.resolutionContext.map((entityTarget) -> {
            return Set.of(entityTarget.getParam());
        }).orElse(Set.of());
    }

    public static UnaryOperator<Component> createResolver(LootContext lootContext, @Nullable LootContext.EntityTarget entityTarget) {
        if (entityTarget != null) {
            Entity entity = (Entity)lootContext.getParamOrNull(entityTarget.getParam());
            if (entity != null) {
                CommandSourceStack commandSourceStack = entity.createCommandSourceStack().withPermission(2);
                return (component) -> {
                    try {
                        return ComponentUtils.updateForEntity(commandSourceStack, (Component)component, entity, 0);
                    } catch (CommandSyntaxException var4) {
                        LOGGER.warn((String)"Failed to resolve text component", (Throwable)var4);
                        return component;
                    }
                };
            }
        }

        return (component) -> {
            return component;
        };
    }

    public ItemStack run(ItemStack itemStack, LootContext lootContext) {
        this.name.ifPresent((component) -> {
            itemStack.setHoverName((Component)createResolver(lootContext, (LootContext.EntityTarget)this.resolutionContext.orElse((Object)null)).apply(component));
        });
        return itemStack;
    }

    public static LootItemConditionalFunction.Builder<?> setName(Component component) {
        return simpleBuilder((list) -> {
            return new SetNameFunction(list, Optional.of(component), Optional.empty());
        });
    }

    public static LootItemConditionalFunction.Builder<?> setName(Component component, LootContext.EntityTarget entityTarget) {
        return simpleBuilder((list) -> {
            return new SetNameFunction(list, Optional.of(component), Optional.of(entityTarget));
        });
    }
}

