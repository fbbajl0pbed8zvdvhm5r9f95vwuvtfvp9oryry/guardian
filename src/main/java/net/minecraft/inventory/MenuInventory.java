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
    private final String type;
    private final Map<Integer, Integer> data = Maps.newHashMap();

    public MenuInventory(String string, Text text, int i) {
        super(text, i);
        this.type = string;
    }

    @Override
    public int getData(int i) {
        return this.data.containsKey(i) ? this.data.get(i) : 0;
    }

    @Override
    public void setData(int i, int j) {
        this.data.put(i, j);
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
    public void setLock(InventoryLock inventoryLock) {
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
    public InventoryMenu createMenu(PlayerInventory playerInventory, PlayerEntity playerEntity) {
        throw new UnsupportedOperationException();
    }
}

