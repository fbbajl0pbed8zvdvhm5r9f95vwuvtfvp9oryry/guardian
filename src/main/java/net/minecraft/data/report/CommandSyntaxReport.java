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
import net.minecraft.unmapped.C_5804195;
import net.minecraft.unmapped.C_7192094;
import net.minecraft.util.datafix.DataFixes;

public class CommandSyntaxReport implements DataProvider {
    private static final Gson f_0249996 = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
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
        C_5804195 c_5804195 = new C_5804195(Paths.get("server.properties"));
        MinecraftServer minecraftServer = new DedicatedServer(
            file,
            c_5804195,
            DataFixes.getDataFixer(),
            yggdrasilAuthenticationService,
            minecraftSessionService,
            gameProfileRepository,
            gameProfileCache,
            C_7192094::new,
            c_5804195.m_3201597().f_0140319
        );
        Path path = this.generator.getOutput().resolve("reports/commands.json");
        CommandDispatcher<CommandSourceStack> commandDispatcher = minecraftServer.getCommandHandler().getDispatcher();
        DataProvider.m_3404755(f_0249996, hashCache, ArgumentSerializers.serializeNodeToJson(commandDispatcher, commandDispatcher.getRoot()), path);
    }

    @Override
    public String getName() {
        return "Command Syntax";
    }
}

