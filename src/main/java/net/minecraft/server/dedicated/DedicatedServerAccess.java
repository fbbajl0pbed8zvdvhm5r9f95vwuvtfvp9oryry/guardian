package net.minecraft.server.dedicated;

import net.minecraft.unmapped.C_41635789;

public interface DedicatedServerAccess {
    C_41635789 m_90008518();

    String getIp();

    int getPort();

    String getMotd();

    String getGameVersion();

    int getPlayerCount();

    int getMaxPlayerCount();

    String[] getPlayerNames();

    String getWorldSaveName();

    String getPlugins();

    String runRconCommand(String string);

    boolean isDebuggingEnabled();

    void info(String string);

    void warn(String string);

    void error(String string);

    void log(String string);
}

