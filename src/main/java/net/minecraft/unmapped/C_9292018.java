package net.minecraft.unmapped;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.datafixers.util.Either;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.WorldTemplate;
import com.mojang.realmsclient.dto.WorldTemplatePaginatedList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.RealmListEntry;
import net.minecraft.realms.Realms;
import net.minecraft.realms.RealmsButton;
import net.minecraft.realms.RealmsObjectSelectionList;
import net.minecraft.realms.RealmsScreen;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class C_9292018 extends RealmsScreen {
    private static final Logger f_6434132 = LogManager.getLogger();
    private final C_6159058<WorldTemplate> f_8546817;
    private C_9292018.C_3730562 f_1125500;
    private int f_1319106 = -1;
    private String f_6259098;
    private RealmsButton f_2203386;
    private RealmsButton f_0555177;
    private RealmsButton f_9932266;
    private String f_1010383;
    private String f_0917103;
    private final RealmsServer.c f_8781948;
    private int f_9133532;
    private String f_4532013;
    private String f_8110367;
    private boolean f_4341695;
    private boolean f_4175759;
    private List<C_4574808.C_4165583> f_7873865;

    public C_9292018(C_6159058<WorldTemplate> c_6159058, RealmsServer.c enum_) {
        this(c_6159058, enum_, null);
    }

    public C_9292018(C_6159058<WorldTemplate> c_6159058, RealmsServer.c enum_, @Nullable WorldTemplatePaginatedList worldTemplatePaginatedList) {
        this.f_8546817 = c_6159058;
        this.f_8781948 = enum_;
        if (worldTemplatePaginatedList == null) {
            this.f_1125500 = new C_9292018.C_3730562();
            this.m_2937123(new WorldTemplatePaginatedList(10));
        } else {
            this.f_1125500 = new C_9292018.C_3730562(new ArrayList<>(worldTemplatePaginatedList.templates));
            this.m_2937123(worldTemplatePaginatedList);
        }

        this.f_6259098 = getLocalizedString("mco.template.title");
    }

    public void m_3730688(String string) {
        this.f_6259098 = string;
    }

    public void m_2867004(String string) {
        this.f_4532013 = string;
        this.f_4341695 = true;
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        if (this.f_4175759 && this.f_8110367 != null) {
            C_1506493.m_6906201("https://beta.minecraft.net/realms/adventure-maps-in-1-9");
            return true;
        } else {
            return super.mouseClicked(d, e, i);
        }
    }

    @Override
    public void init() {
        this.setKeyboardHandlerSendRepeatsToGui(true);
        this.f_1125500 = new C_9292018.C_3730562(this.f_1125500.m_9518611());
        this.buttonsAdd(
            this.f_0555177 = new RealmsButton(2, this.width() / 2 - 206, this.height() - 32, 100, 20, getLocalizedString("mco.template.button.trailer")) {
                @Override
                public void onPress() {
                    C_9292018.this.m_6666987();
                }
            }
        );
        this.buttonsAdd(
            this.f_2203386 = new RealmsButton(1, this.width() / 2 - 100, this.height() - 32, 100, 20, getLocalizedString("mco.template.button.select")) {
                @Override
                public void onPress() {
                    C_9292018.this.m_3010261();
                }
            }
        );
        this.buttonsAdd(
            new RealmsButton(
                0,
                this.width() / 2 + 6,
                this.height() - 32,
                100,
                20,
                getLocalizedString(this.f_8781948 == RealmsServer.c.f_8018306 ? "gui.cancel" : "gui.back")
            ) {
                @Override
                public void onPress() {
                    C_9292018.this.m_7063136();
                }
            }
        );
        this.f_9932266 = new RealmsButton(3, this.width() / 2 + 112, this.height() - 32, 100, 20, getLocalizedString("mco.template.button.publisher")) {
            @Override
            public void onPress() {
                C_9292018.this.m_8072984();
            }
        };
        this.buttonsAdd(this.f_9932266);
        this.f_2203386.active(false);
        this.f_0555177.setVisible(false);
        this.f_9932266.setVisible(false);
        this.addWidget(this.f_1125500);
        this.focusOn(this.f_1125500);
        Realms.narrateNow(Stream.of(this.f_6259098, this.f_4532013).filter(Objects::nonNull).collect(Collectors.toList()));
    }

    private void m_9133267() {
        this.f_9932266.setVisible(this.m_3539789());
        this.f_0555177.setVisible(this.m_6742511());
        this.f_2203386.active(this.m_3278895());
    }

    private boolean m_3278895() {
        return this.f_1319106 != -1;
    }

    private boolean m_3539789() {
        return this.f_1319106 != -1 && !this.m_4664571().link.isEmpty();
    }

    private WorldTemplate m_4664571() {
        return this.f_1125500.m_5908875(this.f_1319106);
    }

    private boolean m_6742511() {
        return this.f_1319106 != -1 && !this.m_4664571().trailer.isEmpty();
    }

    @Override
    public void tick() {
        super.tick();
        this.f_9133532--;
        if (this.f_9133532 < 0) {
            this.f_9133532 = 0;
        }
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        switch (i) {
            case 256:
                this.m_7063136();
                return true;
            default:
                return super.keyPressed(i, j, k);
        }
    }

    private void m_7063136() {
        this.f_8546817.m_1720648(null);
        Realms.setScreen(this.f_8546817);
    }

    private void m_3010261() {
        if (this.f_1319106 >= 0 && this.f_1319106 < this.f_1125500.getItemCount()) {
            WorldTemplate worldTemplate = this.m_4664571();
            this.f_8546817.m_1720648(worldTemplate);
        }
    }

    private void m_6666987() {
        if (this.f_1319106 >= 0 && this.f_1319106 < this.f_1125500.getItemCount()) {
            WorldTemplate worldTemplate = this.m_4664571();
            if (!"".equals(worldTemplate.trailer)) {
                C_1506493.m_6906201(worldTemplate.trailer);
            }
        }
    }

    private void m_8072984() {
        if (this.f_1319106 >= 0 && this.f_1319106 < this.f_1125500.getItemCount()) {
            WorldTemplate worldTemplate = this.m_4664571();
            if (!"".equals(worldTemplate.link)) {
                C_1506493.m_6906201(worldTemplate.link);
            }
        }
    }

    private void m_2937123(final WorldTemplatePaginatedList worldTemplatePaginatedList) {
        (new Thread("realms-template-fetcher") {
                @Override
                public void run() {
                    WorldTemplatePaginatedList worldTemplatePaginatedListx = worldTemplatePaginatedList;
                    C_5868496 c_5868496 = C_5868496.m_9436733();

                    while (worldTemplatePaginatedListx != null) {
                        Either<WorldTemplatePaginatedList, String> either = C_9292018.this.m_1682397(worldTemplatePaginatedListx, c_5868496);
                        worldTemplatePaginatedListx = Realms.<WorldTemplatePaginatedList>execute(
                                () -> {
                                    if (either.right().isPresent()) {
                                        C_9292018.f_6434132.error("Couldn't fetch templates: {}", either.right().get());
                                        if (C_9292018.this.f_1125500.m_6379448()) {
                                            C_9292018.this.f_7873865 = C_4574808.m_4855085(RealmsScreen.getLocalizedString("mco.template.select.failure"));
                                        }

                                        return null;
                                    } else {
                                        assert either.left().isPresent();
                                        WorldTemplatePaginatedList worldTemplatePaginatedListxxx = either.left().get();

                                        for (WorldTemplate worldTemplate : worldTemplatePaginatedListxxx.templates) {
                                            C_9292018.this.f_1125500.m_7932310(worldTemplate);
                                        }

                                        if (worldTemplatePaginatedListxxx.templates.isEmpty()) {
                                            if (C_9292018.this.f_1125500.m_6379448()) {
                                                String string = RealmsScreen.getLocalizedString("mco.template.select.none", "%link");
                                                C_4574808.C_0539881 c_0539881 = C_4574808.C_0539881.m_6849461(
                                                    RealmsScreen.getLocalizedString("mco.template.select.none.linkTitle"),
                                                    "https://minecraft.net/realms/content-creator/"
                                                );
                                                C_9292018.this.f_7873865 = C_4574808.m_4855085(string, c_0539881);
                                            }

                                            return null;
                                        } else {
                                            return worldTemplatePaginatedListxxx;
                                        }
                                    }
                                }
                            )
                            .join();
                    }
                }
            })
            .start();
    }

    private Either<WorldTemplatePaginatedList, String> m_1682397(WorldTemplatePaginatedList worldTemplatePaginatedList, C_5868496 c_5868496) {
        try {
            return Either.left(c_5868496.m_3769637(worldTemplatePaginatedList.page + 1, worldTemplatePaginatedList.size, this.f_8781948));
        } catch (C_7267878 c_7267878) {
            return Either.right(c_7267878.getMessage());
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.f_1010383 = null;
        this.f_0917103 = null;
        this.f_4175759 = false;
        this.renderBackground();
        this.f_1125500.render(i, j, f);
        if (this.f_7873865 != null) {
            this.m_9737913(i, j, this.f_7873865);
        }

        this.drawCenteredString(this.f_6259098, this.width() / 2, 13, 16777215);
        if (this.f_4341695) {
            String[] strings = this.f_4532013.split("\\\\n");

            for (int k = 0; k < strings.length; k++) {
                int l = this.fontWidth(strings[k]);
                int m = this.width() / 2 - l / 2;
                int n = C_5477698.m_8811248(-1 + k);
                if (i >= m && i <= m + l && j >= n && j <= n + this.fontLineHeight()) {
                    this.f_4175759 = true;
                }
            }

            for (int o = 0; o < strings.length; o++) {
                String string = strings[o];
                int p = 10526880;
                if (this.f_8110367 != null) {
                    if (this.f_4175759) {
                        p = 7107012;
                        string = "§n" + string;
                    } else {
                        p = 3368635;
                    }
                }

                this.drawCenteredString(string, this.width() / 2, C_5477698.m_8811248(-1 + o), p);
            }
        }

        super.render(i, j, f);
        if (this.f_1010383 != null) {
            this.m_6340400(this.f_1010383, i, j);
        }
    }

    private void m_9737913(int i, int j, List<C_4574808.C_4165583> list) {
        for (int k = 0; k < list.size(); k++) {
            C_4574808.C_4165583 c_4165583 = list.get(k);
            int l = C_5477698.m_8811248(4 + k);
            int m = c_4165583.f_2557416.stream().mapToInt(c_0539881x -> this.fontWidth(c_0539881x.m_7793924())).sum();
            int n = this.width() / 2 - m / 2;

            for (C_4574808.C_0539881 c_0539881 : c_4165583.f_2557416) {
                int o = c_0539881.m_6098995() ? 3368635 : 16777215;
                int p = this.draw(c_0539881.m_7793924(), n, l, o, true);
                if (c_0539881.m_6098995() && i > n && i < p && j > l - 3 && j < l + 8) {
                    this.f_1010383 = c_0539881.m_6555526();
                    this.f_0917103 = c_0539881.m_6555526();
                }

                n = p;
            }
        }
    }

    protected void m_6340400(String string, int i, int j) {
        if (string != null) {
            int k = i + 12;
            int l = j - 12;
            int m = this.fontWidth(string);
            this.fillGradient(k - 3, l - 3, k + m + 3, l + 8 + 3, -1073741824, -1073741824);
            this.fontDrawShadow(string, k, l, 16777215);
        }
    }

    @Environment(EnvType.CLIENT)
    class C_2217911 extends RealmListEntry {
        final WorldTemplate f_6568282;

        public C_2217911(WorldTemplate worldTemplate) {
            this.f_6568282 = worldTemplate;
        }

        @Override
        public void render(int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
            this.m_9498434(this.f_6568282, k, j, n, o);
        }

        private void m_9498434(WorldTemplate worldTemplate, int i, int j, int k, int l) {
            int m = i + 45 + 20;
            C_9292018.this.drawString(worldTemplate.name, m, j + 2, 16777215);
            C_9292018.this.drawString(worldTemplate.author, m, j + 15, 7105644);
            C_9292018.this.drawString(worldTemplate.version, m + 227 - C_9292018.this.fontWidth(worldTemplate.version), j + 1, 7105644);
            if (!"".equals(worldTemplate.link) || !"".equals(worldTemplate.trailer) || !"".equals(worldTemplate.recommendedPlayers)) {
                this.m_6178711(m - 1, j + 25, k, l, worldTemplate.link, worldTemplate.trailer, worldTemplate.recommendedPlayers);
            }

            this.m_4241818(i, j + 1, k, l, worldTemplate);
        }

        private void m_4241818(int i, int j, int k, int l, WorldTemplate worldTemplate) {
            C_0637276.m_1570859(worldTemplate.f_8570345, worldTemplate.image);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            RealmsScreen.blit(i + 1, j + 1, 0.0F, 0.0F, 38, 38, 38, 38);
            RealmsScreen.bind("realms:textures/gui/realms/slot_frame.png");
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            RealmsScreen.blit(i, j, 0.0F, 0.0F, 40, 40, 40, 40);
        }

        private void m_6178711(int i, int j, int k, int l, String string, String string2, String string3) {
            if (!"".equals(string3)) {
                C_9292018.this.drawString(string3, i, j + 4, 5000268);
            }

            int m = "".equals(string3) ? 0 : C_9292018.this.fontWidth(string3) + 2;
            boolean bl = false;
            boolean bl2 = false;
            if (k >= i + m && k <= i + m + 32 && l >= j && l <= j + 15 && l < C_9292018.this.height() - 15 && l > 32) {
                if (k <= i + 15 + m && k > m) {
                    if ("".equals(string)) {
                        bl2 = true;
                    } else {
                        bl = true;
                    }
                } else if (!"".equals(string)) {
                    bl2 = true;
                }
            }

            if (!"".equals(string)) {
                RealmsScreen.bind("realms:textures/gui/realms/link_icons.png");
                GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                GlStateManager.pushMatrix();
                GlStateManager.scalef(1.0F, 1.0F, 1.0F);
                RealmsScreen.blit(i + m, j, bl ? 15.0F : 0.0F, 0.0F, 15, 15, 30, 15);
                GlStateManager.popMatrix();
            }

            if (!"".equals(string2)) {
                RealmsScreen.bind("realms:textures/gui/realms/trailer_icons.png");
                GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                GlStateManager.pushMatrix();
                GlStateManager.scalef(1.0F, 1.0F, 1.0F);
                RealmsScreen.blit(i + m + ("".equals(string) ? 0 : 17), j, bl2 ? 15.0F : 0.0F, 0.0F, 15, 15, 30, 15);
                GlStateManager.popMatrix();
            }

            if (bl && !"".equals(string)) {
                C_9292018.this.f_1010383 = RealmsScreen.getLocalizedString("mco.template.info.tooltip");
                C_9292018.this.f_0917103 = string;
            } else if (bl2 && !"".equals(string2)) {
                C_9292018.this.f_1010383 = RealmsScreen.getLocalizedString("mco.template.trailer.tooltip");
                C_9292018.this.f_0917103 = string2;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    class C_3730562 extends RealmsObjectSelectionList<C_9292018.C_2217911> {
        public C_3730562() {
            this(Collections.emptyList());
        }

        public C_3730562(Iterable<WorldTemplate> iterable) {
            super(C_9292018.this.width(), C_9292018.this.height(), C_9292018.this.f_4341695 ? C_5477698.m_8811248(1) : 32, C_9292018.this.height() - 40, 46);
            iterable.forEach(this::m_7932310);
        }

        public void m_7932310(WorldTemplate worldTemplate) {
            this.addEntry(C_9292018.this.new C_2217911(worldTemplate));
        }

        @Override
        public boolean mouseClicked(double d, double e, int i) {
            if (i == 0 && e >= this.m_8608081() && e <= this.m_0954545()) {
                int j = this.width() / 2 - 150;
                if (C_9292018.this.f_0917103 != null) {
                    C_1506493.m_6906201(C_9292018.this.f_0917103);
                }

                int k = (int)Math.floor(e - this.m_8608081()) - this.headerHeight() + this.getScroll() - 4;
                int l = k / this.itemHeight();
                if (d >= j && d < this.getScrollbarPosition() && l >= 0 && k >= 0 && l < this.getItemCount()) {
                    this.selectItem(l);
                    this.itemClicked(k, l, d, e, this.width());
                    if (l >= C_9292018.this.f_1125500.getItemCount()) {
                        return super.mouseClicked(d, e, i);
                    }

                    C_9292018.this.f_1319106 = l;
                    C_9292018.this.m_9133267();
                    C_9292018.this.f_9133532 = C_9292018.this.f_9133532 + 7;
                    if (C_9292018.this.f_9133532 >= 10) {
                        C_9292018.this.m_3010261();
                    }

                    return true;
                }
            }

            return super.mouseClicked(d, e, i);
        }

        @Override
        public void selectItem(int i) {
            C_9292018.this.f_1319106 = i;
            this.setSelected(i);
            if (i != -1) {
                WorldTemplate worldTemplate = C_9292018.this.f_1125500.m_5908875(i);
                String string = RealmsScreen.getLocalizedString("narrator.select.list.position", i + 1, C_9292018.this.f_1125500.getItemCount());
                String string2 = RealmsScreen.getLocalizedString("mco.template.select.narrate.version", worldTemplate.version);
                String string3 = RealmsScreen.getLocalizedString("mco.template.select.narrate.authors", worldTemplate.author);
                String string4 = Realms.joinNarrations(Arrays.asList(worldTemplate.name, string3, worldTemplate.recommendedPlayers, string2, string));
                Realms.narrateNow(RealmsScreen.getLocalizedString("narrator.select", string4));
            }

            C_9292018.this.m_9133267();
        }

        @Override
        public void itemClicked(int i, int j, double d, double e, int k) {
            if (j < C_9292018.this.f_1125500.getItemCount()) {
                ;
            }
        }

        @Override
        public int getMaxPosition() {
            return this.getItemCount() * 46;
        }

        @Override
        public int getRowWidth() {
            return 300;
        }

        @Override
        public void renderBackground() {
            C_9292018.this.renderBackground();
        }

        @Override
        public boolean isFocused() {
            return C_9292018.this.isFocused(this);
        }

        public boolean m_6379448() {
            return this.getItemCount() == 0;
        }

        public WorldTemplate m_5908875(int i) {
            return this.children().get(i).f_6568282;
        }

        public List<WorldTemplate> m_9518611() {
            return this.children().stream().map(c_2217911 -> c_2217911.f_6568282).collect(Collectors.toList());
        }
    }
}

