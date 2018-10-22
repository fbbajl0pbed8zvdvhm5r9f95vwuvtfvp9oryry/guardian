package net.minecraft;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.network.packet.s2c.play.PlayerSpawnPositionS2CPacket;
import net.minecraft.server.command.CommandManager;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;

public class class_4430 {
    public static void method_21011(CommandDispatcher<class_3915> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.method_17529("setworldspawn")
                .requires(lvt0 -> lvt0.method_17575(2))
                .executes(commandContext -> method_21010(commandContext.getSource(), new BlockPos(commandContext.getSource().method_17467())))
                .then(
                    CommandManager.method_17530("pos", class_4252.method_19358())
                        .executes(commandContext -> method_21010(commandContext.getSource(), class_4252.method_19361(commandContext, "pos")))
                )
        );
    }

    private static int method_21010(class_3915 lvt0, BlockPos blockPos) {
        lvt0.method_17468().setSpawnPos(blockPos);
        lvt0.method_17473().getPlayerManager().sendToAll(new PlayerSpawnPositionS2CPacket(blockPos));
        lvt0.method_17459(new TranslatableText("commands.setworldspawn.success", blockPos.getX(), blockPos.getY(), blockPos.getZ()), true);
        return 1;
    }
}

