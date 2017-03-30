package net.minecraft.server.command;

import com.google.common.collect.Lists;
import java.util.Collections;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.resource.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;

public class RecipeCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "recipe";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.recipe.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length < 2) {
            throw new IncorrectUsageException("commands.recipe.usage");
        }

        boolean bl = "give".equalsIgnoreCase(strings[0]);
        boolean bl2 = "take".equalsIgnoreCase(strings[0]);
        if (bl || bl2) {
            ServerPlayerEntity serverPlayerEntity = strings.length >= 3 ? parsePlayer(minecraftServer, commandSource, strings[1]) : asPlayer(commandSource);
            Recipe recipe = CraftingManager.getInstance().getRecipe(new Identifier(strings[2]));
            if (recipe == null && !"*".equals(strings[2])) {
                throw new CommandException("commands.recipe.unknownrecipe", strings[2]);
            }

            if (recipe == null) {
                if (bl) {
                    serverPlayerEntity.unlockRecipes(this.getAllRecipes());
                    sendSuccess(commandSource, this, "commands.recipe.give.success.all", serverPlayerEntity.getName());
                } else if (bl2) {
                    serverPlayerEntity.lockRecipes(this.getAllRecipes());
                    sendSuccess(commandSource, this, "commands.recipe.take.success.all", serverPlayerEntity.getName());
                }
            } else {
                if (recipe != null) {
                    if (bl) {
                        if (serverPlayerEntity.getRecipeBook().exists(recipe.getLocation())
                            && serverPlayerEntity.getRecipeBook().contains(recipe.getLocation())) {
                            throw new CommandException("commands.recipe.alreadyHave", serverPlayerEntity.getName(), recipe.getLocation());
                        }

                        serverPlayerEntity.unlockRecipes(Lists.newArrayList(recipe.getLocation()));
                    } else if (bl2) {
                        if (serverPlayerEntity.getRecipeBook().exists(recipe.getLocation())
                            && !serverPlayerEntity.getRecipeBook().contains(recipe.getLocation())) {
                            throw new CommandException("commands.recipe.dontHave", serverPlayerEntity.getName(), recipe.getLocation());
                        }

                        serverPlayerEntity.lockRecipes(Lists.newArrayList(recipe.getLocation()));
                    }
                }

                if (bl) {
                    serverPlayerEntity.unlockRecipes(Lists.newArrayList(recipe.getLocation()));
                    sendSuccess(commandSource, this, "commands.recipe.give.success.one", serverPlayerEntity.getName(), recipe.getLocation());
                } else if (bl2) {
                    serverPlayerEntity.lockRecipes(Lists.newArrayList(recipe.getLocation()));
                    sendSuccess(commandSource, this, "commands.recipe.take.success.one", recipe.getLocation(), serverPlayerEntity.getName());
                }
            }
        }
    }

    @Nonnull
    private List<Identifier> getAllRecipes() {
        List<Identifier> list = Lists.newArrayList();
        list.addAll(CraftingManager.getInstance().getRecipes().keySet());
        return list;
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        if (strings.length == 1) {
            return suggestMatching(strings, "give", "take");
        } else if (strings.length == 2) {
            return suggestMatching(strings, minecraftServer.getPlayerNames());
        } else {
            return strings.length == 3 ? suggestMatching(strings, this.getAllRecipes()) : Collections.emptyList();
        }
    }

    @Override
    public boolean hasTargetSelectorAt(String[] strings, int i) {
        return i == 3;
    }
}

