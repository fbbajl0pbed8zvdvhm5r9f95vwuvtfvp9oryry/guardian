package net.minecraft.unmapped;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.command.argument.DimensionTypeArgument;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TranslatableText;
import net.minecraft.world.dimension.DimensionType;

public class C_10970102 {
    public static void m_86749328(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        IntegerArgumentType integerArgumentType = IntegerArgumentType.integer(-1875000, 1875000);
        commandDispatcher.register(
            CommandManager.literal("chunk")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(4))
                .then(
                    CommandManager.literal("in")
                        .then(
                            CommandManager.argument("dimension", DimensionTypeArgument.dimension())
                                .then(
                                    CommandManager.literal("force")
                                        .then(
                                            CommandManager.argument("x", integerArgumentType)
                                                .then(
                                                    CommandManager.argument("z", integerArgumentType)
                                                        .executes(
                                                            commandContext -> m_98679028(
                                                                commandContext, DimensionTypeArgument.getDimension(commandContext, "dimension"), true
                                                            )
                                                        )
                                                )
                                        )
                                )
                                .then(
                                    CommandManager.literal("unforce")
                                        .then(
                                            CommandManager.argument("x", integerArgumentType)
                                                .then(
                                                    CommandManager.argument("z", integerArgumentType)
                                                        .executes(
                                                            commandContext -> m_98679028(
                                                                commandContext, DimensionTypeArgument.getDimension(commandContext, "dimension"), false
                                                            )
                                                        )
                                                )
                                        )
                                )
                        )
                )
                .then(
                    CommandManager.literal("force")
                        .then(
                            CommandManager.argument("x", integerArgumentType)
                                .then(
                                    CommandManager.argument("z", integerArgumentType)
                                        .executes(commandContext -> m_98679028(commandContext, DimensionType.OVERWORLD, true))
                                )
                        )
                )
                .then(
                    CommandManager.literal("unforce")
                        .then(
                            CommandManager.argument("x", integerArgumentType)
                                .then(
                                    CommandManager.argument("z", integerArgumentType)
                                        .executes(commandContext -> m_98679028(commandContext, DimensionType.OVERWORLD, false))
                                )
                        )
                )
        );
    }

    private static int m_98679028(CommandContext<CommandSourceStack> commandContext, DimensionType dimensionType, boolean bl) {
        int i = commandContext.getArgument("x", Integer.class);
        int j = commandContext.getArgument("z", Integer.class);
        boolean bl2 = commandContext.getSource().getServer().getWorld(dimensionType).setChunkForced(i, j, bl);
        if (bl2) {
            commandContext.getSource().sendSuccess(new TranslatableText("commands.chunk." + (bl ? "forced" : "unforced"), i, j), true);
        } else {
            commandContext.getSource().sendFailure(new TranslatableText("commands.chunk." + (bl ? "not.forced" : "not.unforced"), i, j));
        }

        return bl2 ? 1 : 0;
    }
}

