package net.minecraft.data.report;

import com.mojang.authlib.GameProfileRepository;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import java.io.File;
import java.net.Proxy;
import java.nio.file.Paths;
import java.util.UUID;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.data.HashCache;
import net.minecraft.server.GameProfileCache;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.unmapped.C_74804493;
import net.minecraft.util.datafix.DataFixes;

public class CommandSyntaxReport implements DataProvider {
    private final DataGenerator generator;

    public CommandSyntaxReport(DataGenerator dataGenerator) {
        this.generator = dataGenerator;
    }

    @Override
    public void run(HashCache hashCache) {
        YggdrasilAuthenticationService yggdrasilAuthenticationService = new YggdrasilAuthenticationService(Proxy.NO_PROXY, UUID.randomUUID().toString());
        MinecraftSessionService minecraftSessionService = yggdrasilAuthenticationService.createMinecraftSessionService();
        GameProfileRepository gameProfileRepository = yggdrasilAuthenticationService.createProfileRepository();
        File file = new File(this.generator.getOutput().toFile(), "tmp");
        GameProfileCache gameProfileCache = new GameProfileCache(gameProfileRepository, new File(file, MinecraftServer.USER_CACHE_FILE.getName()));
        C_74804493 c_74804493 = new C_74804493(Paths.get("server.properties"));
        MinecraftServer minecraftServer = new DedicatedServer(
            file, c_74804493, DataFixes.getDataFixer(), yggdrasilAuthenticationService, minecraftSessionService, gameProfileRepository, gameProfileCache
        );
        minecraftServer.getCommandHandler().writeCommands(this.generator.getOutput().resolve("reports/commands.json").toFile());
    }

    @Override
    public String getName() {
        return "Command Syntax";
    }
}

