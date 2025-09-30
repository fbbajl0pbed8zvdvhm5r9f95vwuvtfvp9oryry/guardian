package net.minecraft.server.jsonrpc.methods;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import net.minecraft.Util;
import net.minecraft.server.jsonrpc.api.PlayerDto;
import net.minecraft.server.jsonrpc.internalapi.MinecraftApi;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.players.StoredUserEntry;
import net.minecraft.server.players.UserWhiteListEntry;

public class AllowlistService {
    public static List<PlayerDto> get(MinecraftApi api) {
        return api.allowListService().getEntries().stream().filter(entry -> entry.getUser() != null).map(entry -> PlayerDto.from(entry.getUser())).toList();
    }

    public static List<PlayerDto> add(MinecraftApi api, List<PlayerDto> players, ClientInfo clientInfo) {
        List<CompletableFuture<Optional<NameAndId>>> list = players.stream()
            .map(playerDto -> api.playerListService().getUser(playerDto.id(), playerDto.name()))
            .toList();

        for (Optional<NameAndId> optional : Util.sequence(list).join()) {
            optional.ifPresent(nameAndId -> api.allowListService().add(new UserWhiteListEntry(nameAndId), clientInfo));
        }

        return get(api);
    }

    public static List<PlayerDto> clear(MinecraftApi api, ClientInfo clientInfo) {
        api.allowListService().clear(clientInfo);
        return get(api);
    }

    public static List<PlayerDto> remove(MinecraftApi api, List<PlayerDto> players, ClientInfo clientInfo) {
        List<CompletableFuture<Optional<NameAndId>>> list = players.stream()
            .map(playerDto -> api.playerListService().getUser(playerDto.id(), playerDto.name()))
            .toList();

        for (Optional<NameAndId> optional : Util.sequence(list).join()) {
            optional.ifPresent(nameAndId -> api.allowListService().remove(nameAndId, clientInfo));
        }

        api.allowListService().kickUnlistedPlayers(clientInfo);
        return get(api);
    }

    public static List<PlayerDto> set(MinecraftApi api, List<PlayerDto> players, ClientInfo clientInfo) {
        List<CompletableFuture<Optional<NameAndId>>> list = players.stream()
            .map(playerDto -> api.playerListService().getUser(playerDto.id(), playerDto.name()))
            .toList();
        Set<NameAndId> set = Util.sequence(list).join().stream().filter(Optional::isPresent).map(Optional::get).collect(Collectors.toSet());
        Set<NameAndId> set2 = api.allowListService().getEntries().stream().map(StoredUserEntry::getUser).collect(Collectors.toSet());
        set2.stream().filter(nameAndId -> !set.contains(nameAndId)).forEach(nameAndId -> api.allowListService().remove(nameAndId, clientInfo));
        set.stream()
            .filter(nameAndId -> !set2.contains(nameAndId))
            .forEach(nameAndId -> api.allowListService().add(new UserWhiteListEntry(nameAndId), clientInfo));
        api.allowListService().kickUnlistedPlayers(clientInfo);
        return get(api);
    }
}

