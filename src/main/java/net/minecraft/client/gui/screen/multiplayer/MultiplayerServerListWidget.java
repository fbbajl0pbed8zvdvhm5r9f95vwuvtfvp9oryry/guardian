package net.minecraft.client.gui.screen.multiplayer;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.class_1803;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.gui.widget.LanServerEntry;
import net.minecraft.client.gui.widget.ServerEntry;
import net.minecraft.client.option.ServerList;

@Environment(EnvType.CLIENT)
public class MultiplayerServerListWidget extends EntryListWidget {
    private final MultiplayerScreen parent;
    private final List servers = Lists.newArrayList();
    private final List lanServers = Lists.newArrayList();
    private final class_1803 field_7843 = new LanScanWidget();
    private int selectedEntry = -1;

    public MultiplayerServerListWidget(MultiplayerScreen var1, MinecraftClient var2, int var3, int var4, int var5, int var6, int var7) {
        super(var2, var3, var4, var5, var6, var7);
        this.parent = var1;
    }

    @Override
    public class_1803 method_6697(int var1) {
        if (var1 < this.servers.size()) {
            return (class_1803)this.servers.get(var1);
        }

        var1 -= this.servers.size();
        return var1 == 0 ? this.field_7843 : (class_1803)this.lanServers.get(--var1);
    }

    @Override
    protected int getEntryCount() {
        return this.servers.size() + 1 + this.lanServers.size();
    }

    public void setSelected(int var1) {
        this.selectedEntry = var1;
    }

    @Override
    protected boolean isEntrySelected(int var1) {
        return var1 == this.selectedEntry;
    }

    public int getSelected() {
        return this.selectedEntry;
    }

    public void setServers(ServerList var1) {
        this.servers.clear();

        for (int var2 = 0; var2 < var1.size(); var2++) {
            this.servers.add(new ServerEntry(this.parent, var1.get(var2)));
        }
    }

    public void addServers(List var1) {
        this.lanServers.clear();

        for (net.minecraft.client.network.ServerEntry var3 : var1) {
            this.lanServers.add(new LanServerEntry(this.parent, var3));
        }
    }

    @Override
    protected int getScrollbarPosition() {
        return super.getScrollbarPosition() + 30;
    }

    @Override
    public int getRowWidth() {
        return super.getRowWidth() + 85;
    }
}

