package net.minecraft.server.dedicated;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.SERVER)
public interface DedicatedServerAccess {
    int getIntProperty(String string, int i);

    String getStringProperty(String string, String string2);

    void setProperty(String string, Object object);

    void saveProperties();

    String getPropertiesFilePath();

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

