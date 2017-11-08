package net.minecraft.server.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import net.minecraft.command.argument.EntityArgument;
import net.minecraft.command.argument.NbtCompoundArgument;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TranslatableText;

public class EntityDataCommand {
    private static final SimpleCommandExceptionType f_22909865 = new SimpleCommandExceptionType("commands.entitydata.invalid", "Unable to modify player data");
    private static final SimpleCommandExceptionType f_67609143 = new SimpleCommandExceptionType("commands.entitydata.failed", "Nothing changed!");

    public static void m_52559606(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("entitydata")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(2))
                .then(
                    CommandManager.argument("targets", EntityArgument.entities())
                        .executes(commandContext -> m_38769177(commandContext.getSource(), EntityArgument.getEntities(commandContext, "targets")))
                        .then(
                            CommandManager.argument("nbt", NbtCompoundArgument.nbtCompound())
                                .executes(
                                    commandContext -> m_97153462(
                                        commandContext.getSource(),
                                        EntityArgument.getEntities(commandContext, "targets"),
                                        NbtCompoundArgument.getNbtCompound(commandContext, "nbt")
                                    )
                                )
                        )
                )
        );
    }

    private static int m_97153462(CommandSourceStack commandSourceStack, Collection<? extends Entity> collection, NbtCompound nbtCompound) throws CommandSyntaxException {
        int i = 0;
        int j = 0;
        int k = 0;

        for (Entity entity : collection) {
            if (entity instanceof PlayerEntity) {
                j++;
            } else {
                NbtCompound nbtCompound2 = entity.writeNbtWithoutId(new NbtCompound());
                NbtCompound nbtCompound3 = nbtCompound2.copy();
                nbtCompound2.merge(nbtCompound);
                if (nbtCompound2.equals(nbtCompound3)) {
                    k++;
                } else {
                    i++;
                    commandSourceStack.sendSuccess(
                        new TranslatableText("commands.entitydata.success", entity.getDisplayName(), nbtCompound2.getDisplayText()), true
                    );
                }
            }
        }

        if (i == 0) {
            if (j > 0) {
                throw f_22909865.create();
            }

            if (k > 0) {
                throw f_67609143.create();
            }
        }

        return i;
    }

    private static int m_38769177(CommandSourceStack commandSourceStack, Collection<? extends Entity> collection) {
        int i = 0;

        for (Entity entity : collection) {
            NbtCompound nbtCompound = entity.writeNbtWithoutId(new NbtCompound());
            commandSourceStack.sendSuccess(new TranslatableText("commands.entitydata.query", entity.getDisplayName(), nbtCompound.getDisplayText()), false);
            i++;
        }

        return i;
    }
}

