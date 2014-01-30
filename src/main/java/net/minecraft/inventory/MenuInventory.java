package net.minecraft.inventory;

import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.menu.LockableMenuProvider;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class MenuInventory extends SimpleInventory implements LockableMenuProvider {
    private String type;
    private Map data = Maps.newHashMap();

    public MenuInventory(String var1, Text var2, int var3) {
        super(var2, var3);
        this.type = var1;
    }

    @Override
    public int getData(int var1) {
        return this.data.containsKey(var1) ? (Integer)this.data.get(var1) : 0;
    }

    @Override
    public void setData(int var1, int var2) {
        this.data.put(var1, var2);
    }

    @Override
    public int getDataSize() {
        return this.data.size();
    }

    @Override
    public boolean isLocked() {
        return false;
    }

    @Override
    public void setLock(InventoryLock var1) {
    }

    @Override
    public InventoryLock getLock() {
        return InventoryLock.NONE;
    }

    @Override
    public String getMenuType() {
        return this.type;
    }

    @Override
    public InventoryMenu createMenu(PlayerInventory var1, PlayerEntity var2) {
        throw new UnsupportedOperationException();
    }
}

