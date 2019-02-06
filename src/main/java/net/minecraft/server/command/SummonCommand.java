package net.minecraft.server.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.command.SuggestionProviders;
import net.minecraft.command.argument.EntitySummonArgument;
import net.minecraft.command.argument.NbtCompoundArgument;
import net.minecraft.command.argument.Vec3dArgument;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.global.LightningBoltEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_31453009;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class SummonCommand {
    private static final SimpleCommandExceptionType COULD_NOT_SUMMON_EXCEPTION = new SimpleCommandExceptionType(new TranslatableText("commands.summon.failed"));

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("summon")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(2))
                .then(
                    CommandManager.argument("entity", EntitySummonArgument.entity())
                        .suggests(SuggestionProviders.SUMMONABLE_ENTITIES)
                        .executes(
                            commandContext -> summon(
                                commandContext.getSource(),
                                EntitySummonArgument.getEntity(commandContext, "entity"),
                                commandContext.getSource().getPos(),
                                new NbtCompound(),
                                true
                            )
                        )
                        .then(
                            CommandManager.argument("pos", Vec3dArgument.vec3d())
                                .executes(
                                    commandContext -> summon(
                                        commandContext.getSource(),
                                        EntitySummonArgument.getEntity(commandContext, "entity"),
                                        Vec3dArgument.getVec3d(commandContext, "pos"),
                                        new NbtCompound(),
                                        true
                                    )
                                )
                                .then(
                                    CommandManager.argument("nbt", NbtCompoundArgument.nbtCompound())
                                        .executes(
                                            commandContext -> summon(
                                                commandContext.getSource(),
                                                EntitySummonArgument.getEntity(commandContext, "entity"),
                                                Vec3dArgument.getVec3d(commandContext, "pos"),
                                                NbtCompoundArgument.getNbtCompound(commandContext, "nbt"),
                                                false
                                            )
                                        )
                                )
                        )
                )
        );
    }

    private static int summon(CommandSourceStack commandSourceStack, Identifier identifier, Vec3d vec3d, NbtCompound nbtCompound, boolean bl) throws CommandSyntaxException {
        NbtCompound nbtCompound2 = nbtCompound.copy();
        nbtCompound2.putString("id", identifier.toString());
        if (EntityType.getKey(EntityType.LIGHTNING_BOLT).equals(identifier)) {
            LightningBoltEntity lightningBoltEntity = new LightningBoltEntity(commandSourceStack.getWorld(), vec3d.x, vec3d.y, vec3d.z, false);
            commandSourceStack.getWorld().m_06673757(lightningBoltEntity);
            commandSourceStack.sendSuccess(new TranslatableText("commands.summon.success", lightningBoltEntity.getDisplayName()), true);
            return 1;
        }

        ServerWorld serverWorld = commandSourceStack.getWorld();
        Entity entity = EntityType.m_55077533(nbtCompound2, serverWorld, entityx -> {
            entityx.setPositionAndAngles(vec3d.x, vec3d.y, vec3d.z, entityx.yaw, entityx.pitch);
            return !serverWorld.m_16914415(entityx, true) ? null : entityx;
        });
        if (entity == null) {
            throw COULD_NOT_SUMMON_EXCEPTION.create();
        }

        if (bl && entity instanceof MobEntity) {
            ((MobEntity)entity)
                .initialize(
                    commandSourceStack.getWorld(), commandSourceStack.getWorld().getLocalDifficulty(new BlockPos(entity)), C_31453009.COMMAND, null, null
                );
        }

        commandSourceStack.sendSuccess(new TranslatableText("commands.summon.success", entity.getDisplayName()), true);
        return 1;
    }
}

