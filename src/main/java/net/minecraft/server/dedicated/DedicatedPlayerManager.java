package net.minecraft.server.dedicated;

import com.mojang.authlib.GameProfile;
import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.PlayerManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.SERVER)
public class DedicatedPlayerManager extends PlayerManager {
    private static final Logger LOGGER = LogManager.getLogger();

    public DedicatedPlayerManager(MinecraftDedicatedServer var1) {
        super(var1);
        this.setViewDistance(var1.getIntOrDefault("view-distance", 10));
        this.maxPlayers = var1.getIntOrDefault("max-players", 20);
        this.setWhitelistEnabled(var1.getBooleanOrDefault("white-list", false));
        if (!var1.isSinglePlayer()) {
            this.getUserBanList().setEnabled(true);
            this.getIpBanList().setEnabled(true);
        }

        this.loadUserBanList();
        this.saveUserBanList();
        this.loadIpBanList();
        this.saveIpBanList();
        this.loadOpList();
        this.loadWhitelist();
        this.saveOpList();
        if (!this.getWhitelist().getFile().exists()) {
            this.saveWhitelist();
        }
    }

    @Override
    public void setWhitelistEnabled(boolean var1) {
        super.setWhitelistEnabled(var1);
        this.getServer().setProperty("white-list", var1);
        this.getServer().saveAbstractPropertiesHandler();
    }

    @Override
    public void op(GameProfile var1) {
        super.op(var1);
        this.saveOpList();
    }

    @Override
    public void deop(GameProfile var1) {
        super.deop(var1);
        this.saveOpList();
    }

    @Override
    public void unWhitelist(GameProfile var1) {
        super.unWhitelist(var1);
        this.saveWhitelist();
    }

    @Override
    public void whitelist(GameProfile var1) {
        super.whitelist(var1);
        this.saveWhitelist();
    }

    @Override
    public void reloadWhitelist() {
        this.loadWhitelist();
    }

    private void saveIpBanList() {
        try {
            this.getIpBanList().save();
        } catch (IOException var2) {
            LOGGER.warn("Failed to save ip banlist: ", var2);
        }
    }

    private void saveUserBanList() {
        try {
            this.getUserBanList().save();
        } catch (IOException var2) {
            LOGGER.warn("Failed to save user banlist: ", var2);
        }
    }

    private void loadIpBanList() {
        try {
            this.getIpBanList().load();
        } catch (IOException var2) {
            LOGGER.warn("Failed to load ip banlist: ", var2);
        }
    }

    private void loadUserBanList() {
        try {
            this.getUserBanList().load();
        } catch (IOException var2) {
            LOGGER.warn("Failed to load user banlist: ", var2);
        }
    }

    private void loadOpList() {
        try {
            this.getOpList().load();
        } catch (Exception var2) {
            LOGGER.warn("Failed to load operators list: ", var2);
        }
    }

    private void saveOpList() {
        try {
            this.getOpList().save();
        } catch (Exception var2) {
            LOGGER.warn("Failed to save operators list: ", var2);
        }
    }

    private void loadWhitelist() {
        try {
            this.getWhitelist().load();
        } catch (Exception var2) {
            LOGGER.warn("Failed to load white-list: ", var2);
        }
    }

    private void saveWhitelist() {
        try {
            this.getWhitelist().save();
        } catch (Exception var2) {
            LOGGER.warn("Failed to save white-list: ", var2);
        }
    }

    @Override
    public boolean isWhitelisted(GameProfile var1) {
        return !this.isWhitelistEnabled() || this.isOperator(var1) || this.getWhitelist().isAllowed(var1);
    }

    public MinecraftDedicatedServer getServer() {
        return (MinecraftDedicatedServer)super.getServer();
    }
}

