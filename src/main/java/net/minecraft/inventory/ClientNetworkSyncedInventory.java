package net.minecraft.inventory;

import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.LockableScreenHandlerFactory;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class ClientNetworkSyncedInventory extends SimpleInventory implements LockableScreenHandlerFactory {
    private String id;
    private Map properties = Maps.newHashMap();

    public ClientNetworkSyncedInventory(String var1, Text var2, int var3) {
        super(var2, var3);
        this.id = var1;
    }

    @Override
    public int getProperty(int var1) {
        return this.properties.containsKey(var1) ? (Integer)this.properties.get(var1) : 0;
    }

    @Override
    public void setProperty(int var1, int var2) {
        this.properties.put(var1, var2);
    }

    @Override
    public int getProperties() {
        return this.properties.size();
    }

    @Override
    public boolean hasLock() {
        return false;
    }

    @Override
    public void setLock(ScreenHandlerLock var1) {
    }

    @Override
    public ScreenHandlerLock getLock() {
        return ScreenHandlerLock.NONE;
    }

    @Override
    public String getId() {
        return this.id;
    }

    @Override
    public ScreenHandler createScreenHandler(PlayerInventory var1, PlayerEntity var2) {
        throw new UnsupportedOperationException();
    }
}

