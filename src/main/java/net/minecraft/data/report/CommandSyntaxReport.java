package net.minecraft.data.report;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.authlib.GameProfileRepository;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import com.mojang.brigadier.CommandDispatcher;
import java.io.File;
import java.io.IOException;
import java.net.Proxy;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import net.minecraft.command.serdes.ArgumentSerializers;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.data.HashCache;
import net.minecraft.server.GameProfileCache;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.unmapped.C_19746946;
import net.minecraft.unmapped.C_74804493;
import net.minecraft.util.datafix.DataFixes;

public class CommandSyntaxReport implements DataProvider {
    private static final Gson f_33714204 = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private final DataGenerator generator;

    public CommandSyntaxReport(DataGenerator dataGenerator) {
        this.generator = dataGenerator;
    }

    @Override
    public void run(HashCache hashCache) throws IOException {
        YggdrasilAuthenticationService yggdrasilAuthenticationService = new YggdrasilAuthenticationService(Proxy.NO_PROXY, UUID.randomUUID().toString());
        MinecraftSessionService minecraftSessionService = yggdrasilAuthenticationService.createMinecraftSessionService();
        GameProfileRepository gameProfileRepository = yggdrasilAuthenticationService.createProfileRepository();
        File file = new File(this.generator.getOutput().toFile(), "tmp");
        GameProfileCache gameProfileCache = new GameProfileCache(gameProfileRepository, new File(file, MinecraftServer.USER_CACHE_FILE.getName()));
        C_74804493 c_74804493 = new C_74804493(Paths.get("server.properties"));
        MinecraftServer minecraftServer = new DedicatedServer(
            file,
            c_74804493,
            DataFixes.getDataFixer(),
            yggdrasilAuthenticationService,
            minecraftSessionService,
            gameProfileRepository,
            gameProfileCache,
            C_19746946::new,
            c_74804493.m_90750633().f_22832516
        );
        Path path = this.generator.getOutput().resolve("reports/commands.json");
        CommandDispatcher<CommandSourceStack> commandDispatcher = minecraftServer.getCommandHandler().getDispatcher();
        DataProvider.m_28809866(f_33714204, hashCache, ArgumentSerializers.serializeNodeToJson(commandDispatcher, commandDispatcher.getRoot()), path);
    }

    @Override
    public String getName() {
        return "Command Syntax";
    }
}

