package net.minecraft.world.level.storage.loot.functions;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import com.google.common.collect.Streams;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import java.util.List;
import java.util.Set;
import java.util.function.UnaryOperator;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/**
 * LootItemFunction that sets a stack's lore tag, optionally replacing any previously present lore.
 * The Components for the lore tag are optionally resolved relative to a given {@link LootContext.EntityTarget} for entity-sensitive component data such as scoreboard scores.
 */
public class SetLoreFunction extends LootItemConditionalFunction {
    final boolean replace;
    final List<Component> lore;
    @Nullable
    final LootContext.EntityTarget resolutionContext;

    public SetLoreFunction(LootItemCondition[] conditions, boolean replace, List<Component> lore, @Nullable LootContext.EntityTarget resolutionContext) {
        super(conditions);
        this.replace = replace;
        this.lore = ImmutableList.copyOf(lore);
        this.resolutionContext = resolutionContext;
    }

    @Override
    public LootItemFunctionType getType() {
        return LootItemFunctions.SET_LORE;
    }

    /**
     * Get the parameters used by this object.
     */
    @Override
    public Set<LootContextParam<?>> getReferencedContextParams() {
        return this.resolutionContext != null ? ImmutableSet.of(this.resolutionContext.getParam()) : ImmutableSet.of();
    }

    /**
     * Called to perform the actual action of this function, after conditions have been checked.
     */
    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        ListTag listTag = this.getLoreTag(stack, !this.lore.isEmpty());
        if (listTag != null) {
            if (this.replace) {
                listTag.clear();
            }

            UnaryOperator<Component> unaryOperator = SetNameFunction.createResolver(context, this.resolutionContext);
            this.lore.stream().map(unaryOperator).map(Component.Serializer::toJson).map(StringTag::valueOf).forEach(listTag::add);
        }

        return stack;
    }

    @Nullable
    private ListTag getLoreTag(ItemStack stack, boolean createIfMissing) {
        CompoundTag compoundTag;
        if (stack.hasTag()) {
            compoundTag = stack.getTag();
        } else {
            if (!createIfMissing) {
                return null;
            }

            compoundTag = new CompoundTag();
            stack.setTag(compoundTag);
        }

        CompoundTag compoundTag4;
        if (compoundTag.contains("display", 10)) {
            compoundTag4 = compoundTag.getCompound("display");
        } else {
            if (!createIfMissing) {
                return null;
            }

            compoundTag4 = new CompoundTag();
            compoundTag.put("display", compoundTag4);
        }

        if (compoundTag4.contains("Lore", 9)) {
            return compoundTag4.getList("Lore", 8);
        } else if (createIfMissing) {
            ListTag listTag = new ListTag();
            compoundTag4.put("Lore", listTag);
            return listTag;
        } else {
            return null;
        }
    }

    public static SetLoreFunction.Builder setLore() {
        return new SetLoreFunction.Builder();
    }

    public static class Builder extends LootItemConditionalFunction.Builder<SetLoreFunction.Builder> {
        private boolean replace;
        private LootContext.EntityTarget resolutionContext;
        private final List<Component> lore = Lists.newArrayList();

        public SetLoreFunction.Builder setReplace(boolean replace) {
            this.replace = replace;
            return this;
        }

        public SetLoreFunction.Builder setResolutionContext(LootContext.EntityTarget resolutionContext) {
            this.resolutionContext = resolutionContext;
            return this;
        }

        public SetLoreFunction.Builder addLine(Component line) {
            this.lore.add(line);
            return this;
        }

        protected SetLoreFunction.Builder getThis() {
            return this;
        }

        @Override
        public LootItemFunction build() {
            return new SetLoreFunction(this.getConditions(), this.replace, this.lore, this.resolutionContext);
        }
    }

    public static class Serializer extends LootItemConditionalFunction.Serializer<SetLoreFunction> {
        /**
         * Serialize the {@link SetLoreFunction} by putting its data into the JsonObject.
         */
        public void serialize(JsonObject json, SetLoreFunction setLoreFunction, JsonSerializationContext serializationContext) {
            super.serialize(json, setLoreFunction, serializationContext);
            json.addProperty("replace", setLoreFunction.replace);
            JsonArray jsonArray = new JsonArray();

            for (Component component : setLoreFunction.lore) {
                jsonArray.add(Component.Serializer.toJsonTree(component));
            }

            json.add("lore", jsonArray);
            if (setLoreFunction.resolutionContext != null) {
                json.add("entity", serializationContext.serialize(setLoreFunction.resolutionContext));
            }
        }

        public SetLoreFunction deserialize(JsonObject object, JsonDeserializationContext deserializationContext, LootItemCondition[] conditions) {
            boolean bl = GsonHelper.getAsBoolean(object, "replace", false);
            List<Component> list = Streams.stream(GsonHelper.getAsJsonArray(object, "lore"))
                .map(Component.Serializer::fromJson)
                .collect(ImmutableList.toImmutableList());
            LootContext.EntityTarget entityTarget = GsonHelper.getAsObject(object, "entity", null, deserializationContext, LootContext.EntityTarget.class);
            return new SetLoreFunction(conditions, bl, list, entityTarget);
        }
    }
}

