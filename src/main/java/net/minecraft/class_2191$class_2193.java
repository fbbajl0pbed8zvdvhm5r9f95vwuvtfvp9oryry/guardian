package net.minecraft;

import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Collection;
import java.util.List;
import net.minecraft.command.EntitySelector;
import net.minecraft.command.arguments.EntityArgumentType;
import net.minecraft.command.arguments.GameProfileArgumentType;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;

public class class_2191$class_2193 implements GameProfileArgumentType.GameProfileArgument {
    private final EntitySelector field_9870;

    public class_2191$class_2193(EntitySelector entitySelector) {
        this.field_9870 = entitySelector;
    }

    @Override
    public Collection<GameProfile> getNames(ServerCommandSource serverCommandSource) throws CommandSyntaxException {
        List<ServerPlayerEntity> list = this.field_9870.getPlayers(serverCommandSource);
        if (list.isEmpty()) {
            throw EntityArgumentType.PLAYER_NOT_FOUND_EXCEPTION.create();
        }

        List<GameProfile> list2 = Lists.newArrayList();

        for (ServerPlayerEntity serverPlayerEntity : list) {
            list2.add(serverPlayerEntity.getGameProfile());
        }

        return list2;
    }
}

