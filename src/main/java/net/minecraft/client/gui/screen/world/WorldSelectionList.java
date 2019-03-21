package net.minecraft.client.gui.screen.world;

import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.FatalErrorScreen;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.MathHelper;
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
    @Nullable
    private List<WorldSaveInfo> f_8436787;

    public WorldSelectionList(
        SelectWorldScreen selectWorldScreen,
        Minecraft minecraft,
        int i,
        int j,
        int k,
        int l,
        int m,
        Supplier<String> supplier,
        @Nullable WorldSelectionList worldSelectionList
    ) {
        super(minecraft, i, j, k, l, m);
        this.screen = selectWorldScreen;
        if (worldSelectionList != null) {
            this.f_8436787 = worldSelectionList.f_8436787;
        }

        this.load(supplier, false);
    }

    public void load(Supplier<String> supplier, boolean bl) {
        this.clear();
        WorldStorageSource worldStorageSource = this.minecraft.getWorldStorageSource();
        if (this.f_8436787 == null || bl) {
            try {
                this.f_8436787 = worldStorageSource.getAll();
            } catch (WorldStorageException worldStorageException) {
                LOGGER.error("Couldn't load level list", worldStorageException);
                this.minecraft.openScreen(new FatalErrorScreen(new TranslatableText("selectWorld.unable_to_load"), worldStorageException.getMessage()));
                return;
            }

            Collections.sort(this.f_8436787);
        }

        String string = supplier.get().toLowerCase(Locale.ROOT);

        for (WorldSaveInfo worldSaveInfo : this.f_8436787) {
            if (worldSaveInfo.getName().toLowerCase(Locale.ROOT).contains(string) || worldSaveInfo.getSaveName().toLowerCase(Locale.ROOT).contains(string)) {
                this.add(new WorldSelectionEntry(this, worldSaveInfo, this.minecraft.getWorldStorageSource()));
            }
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

    @Override
    protected boolean isFocused() {
        return this.screen.getFocused() == this;
    }

    public void select(int i) {
        this.selected = i;
        this.screen.m_4849118(this.getSelected().isPresent());
    }

    @Override
    protected void moveSelection(int i) {
        this.selected = MathHelper.clamp(this.selected + i, 0, this.getItemCount() - 1);
        Optional<WorldSelectionEntry> optional = this.getSelected();
        optional.ifPresent(this::m_2598063);
        this.screen.m_4849118(optional.isPresent());
    }

    @Override
    public boolean isPartOfFocusCycle() {
        return true;
    }

    @Override
    protected boolean isSelectedItem(int i) {
        return i == this.selected;
    }

    public Optional<WorldSelectionEntry> getSelected() {
        return this.selected >= 0 && this.selected < this.getItemCount() ? Optional.of(this.children().get(this.selected)) : Optional.empty();
    }

    public SelectWorldScreen getScreen() {
        return this.screen;
    }

    @Override
    public void onFocusChanged(boolean bl) {
        if (bl && !this.getSelected().isPresent() && this.getItemCount() > 0) {
            this.selected = 0;
            this.screen.m_4849118(false);
        }
    }
}

