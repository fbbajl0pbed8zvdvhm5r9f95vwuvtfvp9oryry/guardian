package net.minecraft.commands.arguments;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import java.util.Arrays;
import java.util.Collection;
import net.minecraft.advancements.Advancement;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.storage.loot.ItemModifierManager;
import net.minecraft.world.level.storage.loot.PredicateManager;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class ResourceLocationArgument implements ArgumentType<ResourceLocation> {
    private static final Collection<String> EXAMPLES = Arrays.asList("foo", "foo:bar", "012");
    private static final DynamicCommandExceptionType ERROR_UNKNOWN_ADVANCEMENT = new DynamicCommandExceptionType((object) -> {
        return new TranslatableComponent("advancement.advancementNotFound", new Object[]{object});
    });
    private static final DynamicCommandExceptionType ERROR_UNKNOWN_RECIPE = new DynamicCommandExceptionType((object) -> {
        return new TranslatableComponent("recipe.notFound", new Object[]{object});
    });
    private static final DynamicCommandExceptionType ERROR_UNKNOWN_PREDICATE = new DynamicCommandExceptionType((object) -> {
        return new TranslatableComponent("predicate.unknown", new Object[]{object});
    });
    private static final DynamicCommandExceptionType ERROR_UNKNOWN_ATTRIBUTE = new DynamicCommandExceptionType((object) -> {
        return new TranslatableComponent("attribute.unknown", new Object[]{object});
    });
    private static final DynamicCommandExceptionType ERROR_UNKNOWN_ITEM_MODIFIER = new DynamicCommandExceptionType((object) -> {
        return new TranslatableComponent("item_modifier.unknown", new Object[]{object});
    });
    private static final DynamicCommandExceptionType ERROR_INVALID_BIOME = new DynamicCommandExceptionType((object) -> {
        return new TranslatableComponent("commands.locatebiome.invalid", new Object[]{object});
    });
    private static final DynamicCommandExceptionType ERROR_INVALID_FEATURE = new DynamicCommandExceptionType((object) -> {
        return new TranslatableComponent("commands.placefeature.invalid", new Object[]{object});
    });
    private static final DynamicCommandExceptionType ERROR_INVALID_STRUCTURE = new DynamicCommandExceptionType((object) -> {
        return new TranslatableComponent("commands.locate.invalid", new Object[]{object});
    });

    public static ResourceLocationArgument id() {
        return new ResourceLocationArgument();
    }

    public static Advancement getAdvancement(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        ResourceLocation resourceLocation = getId(commandContext, string);
        Advancement advancement = ((CommandSourceStack)commandContext.getSource()).getServer().getAdvancements().getAdvancement(resourceLocation);
        if (advancement == null) {
            throw ERROR_UNKNOWN_ADVANCEMENT.create(resourceLocation);
        } else {
            return advancement;
        }
    }

    public static Recipe<?> getRecipe(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        RecipeManager recipeManager = ((CommandSourceStack)commandContext.getSource()).getServer().getRecipeManager();
        ResourceLocation resourceLocation = getId(commandContext, string);
        return (Recipe)recipeManager.byKey(resourceLocation).orElseThrow(() -> {
            return ERROR_UNKNOWN_RECIPE.create(resourceLocation);
        });
    }

    public static LootItemCondition getPredicate(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        ResourceLocation resourceLocation = getId(commandContext, string);
        PredicateManager predicateManager = ((CommandSourceStack)commandContext.getSource()).getServer().getPredicateManager();
        LootItemCondition lootItemCondition = predicateManager.get(resourceLocation);
        if (lootItemCondition == null) {
            throw ERROR_UNKNOWN_PREDICATE.create(resourceLocation);
        } else {
            return lootItemCondition;
        }
    }

    public static LootItemFunction getItemModifier(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        ResourceLocation resourceLocation = getId(commandContext, string);
        ItemModifierManager itemModifierManager = ((CommandSourceStack)commandContext.getSource()).getServer().getItemModifierManager();
        LootItemFunction lootItemFunction = itemModifierManager.get(resourceLocation);
        if (lootItemFunction == null) {
            throw ERROR_UNKNOWN_ITEM_MODIFIER.create(resourceLocation);
        } else {
            return lootItemFunction;
        }
    }

    public static Attribute getAttribute(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        ResourceLocation resourceLocation = getId(commandContext, string);
        return (Attribute)Registry.ATTRIBUTE.getOptional(resourceLocation).orElseThrow(() -> {
            return ERROR_UNKNOWN_ATTRIBUTE.create(resourceLocation);
        });
    }

    private static <T> LocatedResource<T> getRegistryType(CommandContext<CommandSourceStack> commandContext, String string, ResourceKey<Registry<T>> resourceKey, DynamicCommandExceptionType dynamicCommandExceptionType) throws CommandSyntaxException {
        ResourceLocation resourceLocation = getId(commandContext, string);
        T object = ((CommandSourceStack)commandContext.getSource()).getServer().registryAccess().registryOrThrow(resourceKey).getOptional(resourceLocation).orElseThrow(() -> {
            return dynamicCommandExceptionType.create(resourceLocation);
        });
        return new LocatedResource(resourceLocation, object);
    }

    public static LocatedResource<Biome> getBiome(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        return getRegistryType(commandContext, string, Registry.BIOME_REGISTRY, ERROR_INVALID_BIOME);
    }

    public static LocatedResource<ConfiguredFeature<?, ?>> getConfiguredFeature(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        return getRegistryType(commandContext, string, Registry.CONFIGURED_FEATURE_REGISTRY, ERROR_INVALID_FEATURE);
    }

    public static LocatedResource<StructureFeature<?>> getStructureFeature(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        return getRegistryType(commandContext, string, Registry.STRUCTURE_FEATURE_REGISTRY, ERROR_INVALID_STRUCTURE);
    }

    public static ResourceLocation getId(CommandContext<CommandSourceStack> commandContext, String string) {
        return (ResourceLocation)commandContext.getArgument(string, ResourceLocation.class);
    }

    public ResourceLocation parse(StringReader stringReader) throws CommandSyntaxException {
        return ResourceLocation.read(stringReader);
    }

    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    public static record LocatedResource<T>(ResourceLocation id, T resource) {
        public LocatedResource(ResourceLocation resourceLocation, T object) {
            this.id = resourceLocation;
            this.resource = object;
        }

        public ResourceLocation id() {
            return this.id;
        }

        public T resource() {
            return this.resource;
        }
    }
}

