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
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.storage.loot.LootDataManager;
import net.minecraft.world.level.storage.loot.LootDataType;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class ResourceLocationArgument implements ArgumentType<ResourceLocation> {
    private static final Collection<String> EXAMPLES = Arrays.asList("foo", "foo:bar", "012");
    private static final DynamicCommandExceptionType ERROR_UNKNOWN_ADVANCEMENT = new DynamicCommandExceptionType((object) -> {
        return Component.translatable("advancement.advancementNotFound", object);
    });
    private static final DynamicCommandExceptionType ERROR_UNKNOWN_RECIPE = new DynamicCommandExceptionType((object) -> {
        return Component.translatable("recipe.notFound", object);
    });
    private static final DynamicCommandExceptionType ERROR_UNKNOWN_PREDICATE = new DynamicCommandExceptionType((object) -> {
        return Component.translatable("predicate.unknown", object);
    });
    private static final DynamicCommandExceptionType ERROR_UNKNOWN_ITEM_MODIFIER = new DynamicCommandExceptionType((object) -> {
        return Component.translatable("item_modifier.unknown", object);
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
        LootDataManager lootDataManager = ((CommandSourceStack)commandContext.getSource()).getServer().getLootData();
        LootItemCondition lootItemCondition = (LootItemCondition)lootDataManager.getElement(LootDataType.PREDICATE, resourceLocation);
        if (lootItemCondition == null) {
            throw ERROR_UNKNOWN_PREDICATE.create(resourceLocation);
        } else {
            return lootItemCondition;
        }
    }

    public static LootItemFunction getItemModifier(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        ResourceLocation resourceLocation = getId(commandContext, string);
        LootDataManager lootDataManager = ((CommandSourceStack)commandContext.getSource()).getServer().getLootData();
        LootItemFunction lootItemFunction = (LootItemFunction)lootDataManager.getElement(LootDataType.MODIFIER, resourceLocation);
        if (lootItemFunction == null) {
            throw ERROR_UNKNOWN_ITEM_MODIFIER.create(resourceLocation);
        } else {
            return lootItemFunction;
        }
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
}

