package net.minecraft.server.command;

import com.google.common.collect.Lists;
import java.util.Collections;
import java.util.List;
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
        if (!bl && !bl2) {
            throw new IncorrectUsageException("commands.recipe.usage");
        }

        ServerPlayerEntity serverPlayerEntity = parsePlayer(minecraftServer, commandSource, strings[1]);
        Recipe recipe = CraftingManager.getInstance().getRecipe(new Identifier(strings[2]));
        if (recipe == null) {
            if ("*".equals(strings[2])) {
                if (bl) {
                    serverPlayerEntity.unlockRecipes(this.getAllRecipes());
                    sendSuccess(commandSource, this, "commands.recipe.give.success.all", serverPlayerEntity.getName());
                } else {
                    serverPlayerEntity.lockRecipes(this.getAllRecipes());
                    sendSuccess(commandSource, this, "commands.recipe.take.success.all", serverPlayerEntity.getName());
                }
            } else {
                throw new CommandException("commands.recipe.unknownrecipe", strings[2]);
            }
        } else {
            Identifier identifier = recipe.getLocation();
            List<Identifier> list = Lists.newArrayList(identifier);
            if (bl == serverPlayerEntity.getRecipeBook().contains(identifier)) {
                String string = bl ? "commands.recipe.alreadyHave" : "commands.recipe.dontHave";
                throw new CommandException(string, serverPlayerEntity.getName(), recipe.getResult().getHoverName());
            }

            if (bl) {
                serverPlayerEntity.unlockRecipes(list);
                sendSuccess(commandSource, this, "commands.recipe.give.success.one", serverPlayerEntity.getName(), recipe.getResult().getHoverName());
            } else {
                serverPlayerEntity.lockRecipes(list);
                sendSuccess(commandSource, this, "commands.recipe.take.success.one", recipe.getResult().getHoverName(), serverPlayerEntity.getName());
            }
        }
    }

    private List<Identifier> getAllRecipes() {
        return Lists.newArrayList(CraftingManager.getInstance().getRecipes().keySet());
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

