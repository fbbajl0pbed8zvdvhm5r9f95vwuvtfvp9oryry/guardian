package net.minecraft.client.gui.screen.world;

import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.FatalErrorScreen;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.world.storage.WorldSaveInfo;
import net.minecraft.world.storage.WorldStorageSource;
import net.minecraft.world.storage.exception.WorldStorageException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class WorldSelectionList extends EntryListWidget<WorldSelectionEntry> {
    private static final Logger LOGGER = LogManager.getLogger();
    private final SelectWorldScreen screen;
    private int selected = -1;

    public WorldSelectionList(SelectWorldScreen selectWorldScreen, Minecraft minecraft, int i, int j, int k, int l, int m) {
        super(minecraft, i, j, k, l, m);
        this.screen = selectWorldScreen;
        this.load();
    }

    public void load() {
        this.clear();
        WorldStorageSource worldStorageSource = this.minecraft.getWorldStorageSource();

        List<WorldSaveInfo> list;
        try {
            list = worldStorageSource.getAll();
        } catch (WorldStorageException worldStorageException) {
            LOGGER.error("Couldn't load level list", worldStorageException);
            this.minecraft.openScreen(new FatalErrorScreen(I18n.translate("selectWorld.unable_to_load"), worldStorageException.getMessage()));
            return;
        }

        Collections.sort(list);

        for (WorldSaveInfo worldSaveInfo : list) {
            this.add(new WorldSelectionEntry(this, worldSaveInfo, this.minecraft.getWorldStorageSource()));
        }
    }

    @Override
    protected int getScrollbarPosition() {
        return super.getScrollbarPosition() + 20;
    }

    @Override
    public int getRowWidth() {
        return super.getRowWidth() + 50;
    }

    public void select(int i) {
        this.selected = i;
        this.screen.updateButtons(this.getSelected());
    }

    @Override
    protected boolean isEntrySelected(int i) {
        return i == this.selected;
    }

    @Nullable
    public WorldSelectionEntry getSelected() {
        return this.selected >= 0 && this.selected < this.size() ? this.children().get(this.selected) : null;
    }

    public SelectWorldScreen getScreen() {
        return this.screen;
    }
}

