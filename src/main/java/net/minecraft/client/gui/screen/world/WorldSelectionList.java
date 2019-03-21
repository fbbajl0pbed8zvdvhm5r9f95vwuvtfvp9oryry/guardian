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
    private List<WorldSaveInfo> f_95092773;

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
            this.f_95092773 = worldSelectionList.f_95092773;
        }

        this.load(supplier, false);
    }

    public void load(Supplier<String> supplier, boolean bl) {
        this.clear();
        WorldStorageSource worldStorageSource = this.minecraft.getWorldStorageSource();
        if (this.f_95092773 == null || bl) {
            try {
                this.f_95092773 = worldStorageSource.getAll();
            } catch (WorldStorageException worldStorageException) {
                LOGGER.error("Couldn't load level list", worldStorageException);
                this.minecraft.openScreen(new FatalErrorScreen(new TranslatableText("selectWorld.unable_to_load"), worldStorageException.getMessage()));
                return;
            }

            Collections.sort(this.f_95092773);
        }

        String string = supplier.get().toLowerCase(Locale.ROOT);

        for (WorldSaveInfo worldSaveInfo : this.f_95092773) {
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
    protected boolean m_19054968() {
        return this.screen.getFocused() == this;
    }

    public void select(int i) {
        this.selected = i;
        this.screen.m_83910302(this.getSelected().isPresent());
    }

    @Override
    protected void m_59847856(int i) {
        this.selected = MathHelper.clamp(this.selected + i, 0, this.size() - 1);
        Optional<WorldSelectionEntry> optional = this.getSelected();
        optional.ifPresent(this::m_05038732);
        this.screen.m_83910302(optional.isPresent());
    }

    @Override
    public boolean m_09071144() {
        return true;
    }

    @Override
    protected boolean isEntrySelected(int i) {
        return i == this.selected;
    }

    public Optional<WorldSelectionEntry> getSelected() {
        return this.selected >= 0 && this.selected < this.size() ? Optional.of(this.getChildren().get(this.selected)) : Optional.empty();
    }

    public SelectWorldScreen getScreen() {
        return this.screen;
    }

    @Override
    public void changeFocus(boolean bl) {
        if (bl && !this.getSelected().isPresent() && this.size() > 0) {
            this.selected = 0;
            this.screen.m_83910302(false);
        }
    }
}

