package net.minecraft.server.command;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.command.argument.BlockPosArgument;
import net.minecraft.network.packet.s2c.play.SpawnPointS2CPacket;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;

public class SetWorldSpawnCommand {
    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("setworldspawn")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(2))
                .executes(commandContext -> setSpawnPoint(commandContext.getSource(), new BlockPos(commandContext.getSource().getPos())))
                .then(
                    CommandManager.argument("pos", BlockPosArgument.blockPos())
                        .executes(commandContext -> setSpawnPoint(commandContext.getSource(), BlockPosArgument.getBlockPos(commandContext, "pos")))
                )
        );
    }

    private static int setSpawnPoint(CommandSourceStack commandSourceStack, BlockPos blockPos) {
        commandSourceStack.getWorld().setSpawnPoint(blockPos);
        commandSourceStack.getServer().getPlayerManager().sendPacket(new SpawnPointS2CPacket(blockPos));
        commandSourceStack.sendSuccess(new TranslatableText("commands.setworldspawn.success", blockPos.getX(), blockPos.getY(), blockPos.getZ()), true);
        return 1;
    }
}

