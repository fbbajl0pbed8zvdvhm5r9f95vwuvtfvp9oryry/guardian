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

    public DedicatedPlayerManager(DedicatedServer var1) {
        super(var1);
        this.updateViewDistance(var1.getIntProperty("view-distance", 10));
        this.maxPlayerCount = var1.getIntProperty("max-players", 20);
        this.setEnforceWhitelist(var1.getBooleanProperty("white-list", false));
        if (!var1.isSingleplayer()) {
            this.getBans().setEnabled(true);
            this.getIpBans().setEnabled(true);
        }

        this.loadPlayerBans();
        this.savePlayerBans();
        this.loadIpBans();
        this.saveIpBans();
        this.loadOps();
        this.loadWhitelist();
        this.saveOps();
        if (!this.getWhitelist().getFile().exists()) {
            this.saveWhitelist();
        }
    }

    @Override
    public void setEnforceWhitelist(boolean var1) {
        super.setEnforceWhitelist(var1);
        this.getServer().setProperty("white-list", var1);
        this.getServer().saveProperties();
    }

    @Override
    public void addOp(GameProfile var1) {
        super.addOp(var1);
        this.saveOps();
    }

    @Override
    public void removeOp(GameProfile var1) {
        super.removeOp(var1);
        this.saveOps();
    }

    @Override
    public void removeFromWhitelist(GameProfile var1) {
        super.removeFromWhitelist(var1);
        this.saveWhitelist();
    }

    @Override
    public void addToWhitelist(GameProfile var1) {
        super.addToWhitelist(var1);
        this.saveWhitelist();
    }

    @Override
    public void reloadWhitelist() {
        this.loadWhitelist();
    }

    private void saveIpBans() {
        try {
            this.getIpBans().save();
        } catch (IOException var2) {
            LOGGER.warn("Failed to save ip banlist: ", var2);
        }
    }

    private void savePlayerBans() {
        try {
            this.getBans().save();
        } catch (IOException var2) {
            LOGGER.warn("Failed to save user banlist: ", var2);
        }
    }

    private void loadIpBans() {
        try {
            this.getIpBans().load();
        } catch (IOException var2) {
            LOGGER.warn("Failed to load ip banlist: ", var2);
        }
    }

    private void loadPlayerBans() {
        try {
            this.getBans().load();
        } catch (IOException var2) {
            LOGGER.warn("Failed to load user banlist: ", var2);
        }
    }

    private void loadOps() {
        try {
            this.getOps().load();
        } catch (Exception var2) {
            LOGGER.warn("Failed to load operators list: ", var2);
        }
    }

    private void saveOps() {
        try {
            this.getOps().save();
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
        return !this.isWhitelistEnforced() || this.isOp(var1) || this.getWhitelist().isWhitelisted(var1);
    }

    public DedicatedServer getServer() {
        return (DedicatedServer)super.getServer();
    }
}

