package net.minecraft.server.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.command.argument.IdentifierArgument;
import net.minecraft.command.argument.NbtCompoundArgument;
import net.minecraft.command.argument.StatusEffectArgument;
import net.minecraft.command.argument.Vec3dArgument;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.storage.AnvilChunkStorage;

public class SummonCommand {
    private static final SimpleCommandExceptionType COULD_NOT_SUMMON_EXCEPTION = new SimpleCommandExceptionType(
        "commands.summon.failed", "Unable to summon entity"
    );

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("summon")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(2))
                .then(
                    CommandManager.argument("entity", StatusEffectArgument.effect())
                        .executes(
                            commandContext -> summon(
                                commandContext.getSource(),
                                IdentifierArgument.getEntityType(commandContext, "entity"),
                                commandContext.getSource().getPos(),
                                new NbtCompound()
                            )
                        )
                        .then(
                            CommandManager.argument("pos", Vec3dArgument.vec3d())
                                .executes(
                                    commandContext -> summon(
                                        commandContext.getSource(),
                                        IdentifierArgument.getEntityType(commandContext, "entity"),
                                        Vec3dArgument.getVec3d(commandContext, "pos"),
                                        new NbtCompound()
                                    )
                                )
                                .then(
                                    CommandManager.argument("nbt", NbtCompoundArgument.nbtCompound())
                                        .executes(
                                            commandContext -> summon(
                                                commandContext.getSource(),
                                                IdentifierArgument.getEntityType(commandContext, "entity"),
                                                Vec3dArgument.getVec3d(commandContext, "pos"),
                                                NbtCompoundArgument.getNbtCompound(commandContext, "nbt")
                                            )
                                        )
                                )
                        )
                )
        );
    }

    private static int summon(CommandSourceStack commandSourceStack, Identifier identifier, Vec3d vec3d, NbtCompound nbtCompound) throws CommandSyntaxException {
        NbtCompound nbtCompound2 = nbtCompound.copy();
        nbtCompound2.putString("id", identifier.toString());
        Entity entity = AnvilChunkStorage.loadEntity(nbtCompound2, commandSourceStack.getWorld(), vec3d.x, vec3d.y, vec3d.z, true);
        if (entity == null) {
            throw COULD_NOT_SUMMON_EXCEPTION.create();
        }

        entity.setPositionAndAngles(vec3d.x, vec3d.y, vec3d.z, entity.yaw, entity.pitch);
        commandSourceStack.sendSuccess(new TranslatableText("commands.summon.success", entity.getDisplayName()), true);
        return 1;
    }
}

