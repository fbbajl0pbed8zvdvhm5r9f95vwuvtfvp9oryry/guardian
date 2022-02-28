package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.AngleArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.TranslatableComponent;

public class SetWorldSpawnCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("setworldspawn")
                .requires(commandSourceStack -> commandSourceStack.hasPermission(2))
                .executes(commandContext -> setSpawn(commandContext.getSource(), new BlockPos(commandContext.getSource().getPosition()), 0.0F))
                .then(
                    Commands.argument("pos", BlockPosArgument.blockPos())
                        .executes(commandContext -> setSpawn(commandContext.getSource(), BlockPosArgument.getSpawnablePos(commandContext, "pos"), 0.0F))
                        .then(
                            Commands.argument("angle", AngleArgument.angle())
                                .executes(
                                    commandContext -> setSpawn(
                                        commandContext.getSource(),
                                        BlockPosArgument.getSpawnablePos(commandContext, "pos"),
                                        AngleArgument.getAngle(commandContext, "angle")
                                    )
                                )
                        )
                )
        );
    }

    private static int setSpawn(CommandSourceStack source, BlockPos pos, float angle) {
        source.getLevel().setDefaultSpawnPos(pos, angle);
        source.sendSuccess(new TranslatableComponent("commands.setworldspawn.success", pos.getX(), pos.getY(), pos.getZ(), angle), true);
        return 1;
    }
}

