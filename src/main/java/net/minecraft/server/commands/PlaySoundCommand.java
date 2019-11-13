package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import java.util.Iterator;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.commands.synchronization.SuggestionProviders;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.network.protocol.game.ClientboundCustomSoundPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class PlaySoundCommand {
    private static final SimpleCommandExceptionType ERROR_TOO_FAR = new SimpleCommandExceptionType(new TranslatableComponent("commands.playsound.failed", new Object[0]));

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        RequiredArgumentBuilder<CommandSourceStack, ResourceLocation> requiredArgumentBuilder = Commands.argument("sound", ResourceLocationArgument.id()).suggests(SuggestionProviders.AVAILABLE_SOUNDS);
        SoundSource[] var2 = SoundSource.values();
        int var3 = var2.length;

        for(int var4 = 0; var4 < var3; ++var4) {
            SoundSource soundSource = var2[var4];
            requiredArgumentBuilder.then(source(soundSource));
        }

        commandDispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("playsound").requires((commandSourceStack) -> {
            return commandSourceStack.hasPermission(2);
        })).then(requiredArgumentBuilder));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> source(SoundSource soundSource) {
        return (LiteralArgumentBuilder)Commands.literal(soundSource.getName()).then(((RequiredArgumentBuilder)Commands.argument("targets", EntityArgument.players()).executes((commandContext) -> {
            return playSound((CommandSourceStack)commandContext.getSource(), EntityArgument.getPlayers(commandContext, "targets"), ResourceLocationArgument.getId(commandContext, "sound"), soundSource, ((CommandSourceStack)commandContext.getSource()).getPosition(), 1.0F, 1.0F, 0.0F);
        })).then(((RequiredArgumentBuilder)Commands.argument("pos", Vec3Argument.vec3()).executes((commandContext) -> {
            return playSound((CommandSourceStack)commandContext.getSource(), EntityArgument.getPlayers(commandContext, "targets"), ResourceLocationArgument.getId(commandContext, "sound"), soundSource, Vec3Argument.getVec3(commandContext, "pos"), 1.0F, 1.0F, 0.0F);
        })).then(((RequiredArgumentBuilder)Commands.argument("volume", FloatArgumentType.floatArg(0.0F)).executes((commandContext) -> {
            return playSound((CommandSourceStack)commandContext.getSource(), EntityArgument.getPlayers(commandContext, "targets"), ResourceLocationArgument.getId(commandContext, "sound"), soundSource, Vec3Argument.getVec3(commandContext, "pos"), (Float)commandContext.getArgument("volume", Float.class), 1.0F, 0.0F);
        })).then(((RequiredArgumentBuilder)Commands.argument("pitch", FloatArgumentType.floatArg(0.0F, 2.0F)).executes((commandContext) -> {
            return playSound((CommandSourceStack)commandContext.getSource(), EntityArgument.getPlayers(commandContext, "targets"), ResourceLocationArgument.getId(commandContext, "sound"), soundSource, Vec3Argument.getVec3(commandContext, "pos"), (Float)commandContext.getArgument("volume", Float.class), (Float)commandContext.getArgument("pitch", Float.class), 0.0F);
        })).then(Commands.argument("minVolume", FloatArgumentType.floatArg(0.0F, 1.0F)).executes((commandContext) -> {
            return playSound((CommandSourceStack)commandContext.getSource(), EntityArgument.getPlayers(commandContext, "targets"), ResourceLocationArgument.getId(commandContext, "sound"), soundSource, Vec3Argument.getVec3(commandContext, "pos"), (Float)commandContext.getArgument("volume", Float.class), (Float)commandContext.getArgument("pitch", Float.class), (Float)commandContext.getArgument("minVolume", Float.class));
        }))))));
    }

    private static int playSound(CommandSourceStack commandSourceStack, Collection<ServerPlayer> collection, ResourceLocation resourceLocation, SoundSource soundSource, Vec3 vec3, float f, float g, float h) throws CommandSyntaxException {
        double d = Math.pow(f > 1.0F ? (double)(f * 16.0F) : 16.0, 2.0);
        int i = 0;
        Iterator var11 = collection.iterator();

        while(true) {
            ServerPlayer serverPlayer;
            Vec3 vec32;
            float m;
            while(true) {
                if (!var11.hasNext()) {
                    if (i == 0) {
                        throw ERROR_TOO_FAR.create();
                    }

                    if (collection.size() == 1) {
                        commandSourceStack.sendSuccess(new TranslatableComponent("commands.playsound.success.single", new Object[]{resourceLocation, ((ServerPlayer)collection.iterator().next()).getDisplayName()}), true);
                    } else {
                        commandSourceStack.sendSuccess(new TranslatableComponent("commands.playsound.success.multiple", new Object[]{resourceLocation, ((ServerPlayer)collection.iterator().next()).getDisplayName()}), true);
                    }

                    return i;
                }

                serverPlayer = (ServerPlayer)var11.next();
                double e = vec3.x - serverPlayer.getX();
                double j = vec3.y - serverPlayer.getY();
                double k = vec3.z - serverPlayer.getZ();
                double l = e * e + j * j + k * k;
                vec32 = vec3;
                m = f;
                if (!(l > d)) {
                    break;
                }

                if (!(h <= 0.0F)) {
                    double n = (double)Mth.sqrt(l);
                    vec32 = new Vec3(serverPlayer.getX() + e / n * 2.0, serverPlayer.getY() + j / n * 2.0, serverPlayer.getZ() + k / n * 2.0);
                    m = h;
                    break;
                }
            }

            serverPlayer.connection.send(new ClientboundCustomSoundPacket(resourceLocation, soundSource, vec32, m, g));
            ++i;
        }
    }
}

