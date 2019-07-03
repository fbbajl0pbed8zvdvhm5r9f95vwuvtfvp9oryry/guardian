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
public class C_27622957 extends RealmsScreen {
    private static final Logger f_96256847 = LogManager.getLogger();
    private final C_53713755<WorldTemplate> f_12895963;
    private C_27622957.C_99478177 f_04286058;
    private int f_34163051 = -1;
    private String f_49608819;
    private RealmsButton f_04039845;
    private RealmsButton f_47882961;
    private RealmsButton f_49086666;
    private String f_43271405;
    private String f_88027816;
    private final RealmsServer.C_50513764 f_59953767;
    private int f_39823711;
    private String f_25281262;
    private String f_23860131;
    private boolean f_33239223;
    private boolean f_37036634;
    private List<C_33875182.C_65939893> f_31079672;

    public C_27622957(C_53713755<WorldTemplate> c_53713755, RealmsServer.C_50513764 c_50513764) {
        this(c_53713755, c_50513764, null);
    }

    public C_27622957(C_53713755<WorldTemplate> c_53713755, RealmsServer.C_50513764 c_50513764, @Nullable WorldTemplatePaginatedList worldTemplatePaginatedList) {
        this.f_12895963 = c_53713755;
        this.f_59953767 = c_50513764;
        if (worldTemplatePaginatedList == null) {
            this.f_04286058 = new C_27622957.C_99478177();
            this.m_11856969(new WorldTemplatePaginatedList(10));
        } else {
            this.f_04286058 = new C_27622957.C_99478177(new ArrayList<>(worldTemplatePaginatedList.f_89320157));
            this.m_11856969(worldTemplatePaginatedList);
        }

        this.f_49608819 = m_05352511("mco.template.title");
    }

    public void m_04012259(String string) {
        this.f_49608819 = string;
    }

    public void m_01579261(String string) {
        this.f_25281262 = string;
        this.f_33239223 = true;
    }

    @Override
    public boolean m_10802945(double d, double e, int i) {
        if (this.f_37036634 && this.f_23860131 != null) {
            C_87704077.m_92527118("https://beta.minecraft.net/realms/adventure-maps-in-1-9");
            return true;
        } else {
            return super.m_10802945(d, e, i);
        }
    }

    @Override
    public void init() {
        this.m_32307124(true);
        this.f_04286058 = new C_27622957.C_99478177(this.f_04286058.m_62131557());
        this.addButton(
            this.f_47882961 = new RealmsButton(2, this.getWidth() / 2 - 206, this.getHeight() - 32, 100, 20, m_05352511("mco.template.button.trailer")) {
                @Override
                public void mouseClicked() {
                    C_27622957.this.m_93775704();
                }
            }
        );
        this.addButton(
            this.f_04039845 = new RealmsButton(1, this.getWidth() / 2 - 100, this.getHeight() - 32, 100, 20, m_05352511("mco.template.button.select")) {
                @Override
                public void mouseClicked() {
                    C_27622957.this.m_85423406();
                }
            }
        );
        this.addButton(
            new RealmsButton(
                0,
                this.getWidth() / 2 + 6,
                this.getHeight() - 32,
                100,
                20,
                m_05352511(this.f_59953767 == RealmsServer.C_50513764.MINIGAME ? "gui.cancel" : "gui.back")
            ) {
                @Override
                public void mouseClicked() {
                    C_27622957.this.m_98376690();
                }
            }
        );
        this.f_49086666 = new RealmsButton(3, this.getWidth() / 2 + 112, this.getHeight() - 32, 100, 20, m_05352511("mco.template.button.publisher")) {
            @Override
            public void mouseClicked() {
                C_27622957.this.m_54391732();
            }
        };
        this.addButton(this.f_49086666);
        this.f_04039845.m_77707615(false);
        this.f_47882961.m_55092175(false);
        this.f_49086666.m_55092175(false);
        this.m_74837724(this.f_04286058);
        this.m_00099044(this.f_04286058);
        Realms.m_75268384(Stream.of(this.f_49608819, this.f_25281262).filter(Objects::nonNull).collect(Collectors.toList()));
    }

    private void m_63134225() {
        this.f_49086666.m_55092175(this.m_99557942());
        this.f_47882961.m_55092175(this.m_93268355());
        this.f_04039845.m_77707615(this.m_98572454());
    }

    private boolean m_98572454() {
        return this.f_34163051 != -1;
    }

    private boolean m_99557942() {
        return this.f_34163051 != -1 && !this.m_88641566().f_60543683.isEmpty();
    }

    private WorldTemplate m_88641566() {
        return this.f_04286058.m_37554014(this.f_34163051);
    }

    private boolean m_93268355() {
        return this.f_34163051 != -1 && !this.m_88641566().f_91384260.isEmpty();
    }

    @Override
    public void m_39245299() {
        super.m_39245299();
        this.f_39823711--;
        if (this.f_39823711 < 0) {
            this.f_39823711 = 0;
        }
    }

    @Override
    public boolean m_56852870(int i, int j, int k) {
        switch (i) {
            case 256:
                this.m_98376690();
                return true;
            default:
                return super.m_56852870(i, j, k);
        }
    }

    private void m_98376690() {
        this.f_12895963.m_11610625(null);
        Realms.setScreen(this.f_12895963);
    }

    private void m_85423406() {
        if (this.f_34163051 >= 0 && this.f_34163051 < this.f_04286058.m_94345432()) {
            WorldTemplate worldTemplate = this.m_88641566();
            this.f_12895963.m_11610625(worldTemplate);
        }
    }

    private void m_93775704() {
        if (this.f_34163051 >= 0 && this.f_34163051 < this.f_04286058.m_94345432()) {
            WorldTemplate worldTemplate = this.m_88641566();
            if (!"".equals(worldTemplate.f_91384260)) {
                C_87704077.m_92527118(worldTemplate.f_91384260);
            }
        }
    }

    private void m_54391732() {
        if (this.f_34163051 >= 0 && this.f_34163051 < this.f_04286058.m_94345432()) {
            WorldTemplate worldTemplate = this.m_88641566();
            if (!"".equals(worldTemplate.f_60543683)) {
                C_87704077.m_92527118(worldTemplate.f_60543683);
            }
        }
    }

    private void m_11856969(final WorldTemplatePaginatedList worldTemplatePaginatedList) {
        (new Thread("realms-template-fetcher") {
                @Override
                public void run() {
                    WorldTemplatePaginatedList worldTemplatePaginatedListx = worldTemplatePaginatedList;
                    C_57614091 c_57614091 = C_57614091.m_16096503();

                    while (worldTemplatePaginatedListx != null) {
                        Either<WorldTemplatePaginatedList, String> either = C_27622957.this.m_95613090(worldTemplatePaginatedListx, c_57614091);
                        worldTemplatePaginatedListx = Realms.<WorldTemplatePaginatedList>m_55538374(
                                () -> {
                                    if (either.right().isPresent()) {
                                        C_27622957.f_96256847.error("Couldn't fetch templates: {}", either.right().get());
                                        if (C_27622957.this.f_04286058.m_87611502()) {
                                            C_27622957.this.f_31079672 = C_33875182.m_04182158(RealmsScreen.m_05352511("mco.template.select.failure"));
                                        }

                                        return null;
                                    } else {
                                        assert either.left().isPresent();
                                        WorldTemplatePaginatedList worldTemplatePaginatedListxxx = either.left().get();

                                        for (WorldTemplate worldTemplate : worldTemplatePaginatedListxxx.f_89320157) {
                                            C_27622957.this.f_04286058.m_81055098(worldTemplate);
                                        }

                                        if (worldTemplatePaginatedListxxx.f_89320157.isEmpty()) {
                                            if (C_27622957.this.f_04286058.m_87611502()) {
                                                String string = RealmsScreen.m_87326710("mco.template.select.none", "%link");
                                                C_33875182.C_90346224 c_90346224 = C_33875182.C_90346224.m_21501784(
                                                    RealmsScreen.m_05352511("mco.template.select.none.linkTitle"),
                                                    "https://minecraft.net/realms/content-creator/"
                                                );
                                                C_27622957.this.f_31079672 = C_33875182.m_04182158(string, c_90346224);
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

    private Either<WorldTemplatePaginatedList, String> m_95613090(WorldTemplatePaginatedList worldTemplatePaginatedList, C_57614091 c_57614091) {
        try {
            return Either.left(c_57614091.m_60860478(worldTemplatePaginatedList.f_20997600 + 1, worldTemplatePaginatedList.f_67153928, this.f_59953767));
        } catch (C_83700169 c_83700169) {
            return Either.right(c_83700169.getMessage());
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.f_43271405 = null;
        this.f_88027816 = null;
        this.f_37036634 = false;
        this.renderBackground();
        this.f_04286058.m_16436240(i, j, f);
        if (this.f_31079672 != null) {
            this.m_22668730(i, j, this.f_31079672);
        }

        this.drawCenteredString(this.f_49608819, this.getWidth() / 2, 13, 16777215);
        if (this.f_33239223) {
            String[] strings = this.f_25281262.split("\\\\n");

            for (int k = 0; k < strings.length; k++) {
                int l = this.m_60030915(strings[k]);
                int m = this.getWidth() / 2 - l / 2;
                int n = C_98027579.m_11231687(-1 + k);
                if (i >= m && i <= m + l && j >= n && j <= n + this.getFontHeight()) {
                    this.f_37036634 = true;
                }
            }

            for (int o = 0; o < strings.length; o++) {
                String string = strings[o];
                int p = 10526880;
                if (this.f_23860131 != null) {
                    if (this.f_37036634) {
                        p = 7107012;
                        string = "§n" + string;
                    } else {
                        p = 3368635;
                    }
                }

                this.drawCenteredString(string, this.getWidth() / 2, C_98027579.m_11231687(-1 + o), p);
            }
        }

        super.render(i, j, f);
        if (this.f_43271405 != null) {
            this.m_38814300(this.f_43271405, i, j);
        }
    }

    private void m_22668730(int i, int j, List<C_33875182.C_65939893> list) {
        for (int k = 0; k < list.size(); k++) {
            C_33875182.C_65939893 c_65939893 = list.get(k);
            int l = C_98027579.m_11231687(4 + k);
            int m = c_65939893.f_14965582.stream().mapToInt(c_90346224x -> this.m_60030915(c_90346224x.m_02602994())).sum();
            int n = this.getWidth() / 2 - m / 2;

            for (C_33875182.C_90346224 c_90346224 : c_65939893.f_14965582) {
                int o = c_90346224.m_57568227() ? 3368635 : 16777215;
                int p = this.m_25010932(c_90346224.m_02602994(), n, l, o, true);
                if (c_90346224.m_57568227() && i > n && i < p && j > l - 3 && j < l + 8) {
                    this.f_43271405 = c_90346224.m_20433298();
                    this.f_88027816 = c_90346224.m_20433298();
                }

                n = p;
            }
        }
    }

    protected void m_38814300(String string, int i, int j) {
        if (string != null) {
            int k = i + 12;
            int l = j - 12;
            int m = this.m_60030915(string);
            this.m_00772877(k - 3, l - 3, k + m + 3, l + 8 + 3, -1073741824, -1073741824);
            this.m_87518961(string, k, l, 16777215);
        }
    }

    @Environment(EnvType.CLIENT)
    class C_52967431 extends RealmListEntry {
        final WorldTemplate f_35703774;

        public C_52967431(WorldTemplate worldTemplate) {
            this.f_35703774 = worldTemplate;
        }

        @Override
        public void m_79286027(int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
            this.m_61171935(this.f_35703774, k, j, n, o);
        }

        private void m_61171935(WorldTemplate worldTemplate, int i, int j, int k, int l) {
            int m = i + 45 + 20;
            C_27622957.this.m_77885516(worldTemplate.f_66585714, m, j + 2, 16777215);
            C_27622957.this.m_77885516(worldTemplate.f_64273812, m, j + 15, 7105644);
            C_27622957.this.m_77885516(worldTemplate.f_74855998, m + 227 - C_27622957.this.m_60030915(worldTemplate.f_74855998), j + 1, 7105644);
            if (!"".equals(worldTemplate.f_60543683) || !"".equals(worldTemplate.f_91384260) || !"".equals(worldTemplate.f_36558518)) {
                this.m_65225941(m - 1, j + 25, k, l, worldTemplate.f_60543683, worldTemplate.f_91384260, worldTemplate.f_36558518);
            }

            this.m_74195741(i, j + 1, k, l, worldTemplate);
        }

        private void m_74195741(int i, int j, int k, int l, WorldTemplate worldTemplate) {
            C_92564577.m_29223869(worldTemplate.f_09087826, worldTemplate.f_92167984);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            RealmsScreen.m_83808953(i + 1, j + 1, 0.0F, 0.0F, 38, 38, 38, 38);
            RealmsScreen.m_25897787("realms:textures/gui/realms/slot_frame.png");
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            RealmsScreen.m_83808953(i, j, 0.0F, 0.0F, 40, 40, 40, 40);
        }

        private void m_65225941(int i, int j, int k, int l, String string, String string2, String string3) {
            if (!"".equals(string3)) {
                C_27622957.this.m_77885516(string3, i, j + 4, 5000268);
            }

            int m = "".equals(string3) ? 0 : C_27622957.this.m_60030915(string3) + 2;
            boolean bl = false;
            boolean bl2 = false;
            if (k >= i + m && k <= i + m + 32 && l >= j && l <= j + 15 && l < C_27622957.this.getHeight() - 15 && l > 32) {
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
                RealmsScreen.m_25897787("realms:textures/gui/realms/link_icons.png");
                GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                GlStateManager.pushMatrix();
                GlStateManager.scale(1.0F, 1.0F, 1.0F);
                RealmsScreen.m_83808953(i + m, j, bl ? 15.0F : 0.0F, 0.0F, 15, 15, 30, 15);
                GlStateManager.popMatrix();
            }

            if (!"".equals(string2)) {
                RealmsScreen.m_25897787("realms:textures/gui/realms/trailer_icons.png");
                GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
                GlStateManager.pushMatrix();
                GlStateManager.scale(1.0F, 1.0F, 1.0F);
                RealmsScreen.m_83808953(i + m + ("".equals(string) ? 0 : 17), j, bl2 ? 15.0F : 0.0F, 0.0F, 15, 15, 30, 15);
                GlStateManager.popMatrix();
            }

            if (bl && !"".equals(string)) {
                C_27622957.this.f_43271405 = RealmsScreen.m_05352511("mco.template.info.tooltip");
                C_27622957.this.f_88027816 = string;
            } else if (bl2 && !"".equals(string2)) {
                C_27622957.this.f_43271405 = RealmsScreen.m_05352511("mco.template.trailer.tooltip");
                C_27622957.this.f_88027816 = string2;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    class C_99478177 extends RealmsObjectSelectionList<C_27622957.C_52967431> {
        public C_99478177() {
            this(Collections.emptyList());
        }

        public C_99478177(Iterable<WorldTemplate> iterable) {
            super(
                C_27622957.this.getWidth(),
                C_27622957.this.getHeight(),
                C_27622957.this.f_33239223 ? C_98027579.m_11231687(1) : 32,
                C_27622957.this.getHeight() - 40,
                46
            );
            iterable.forEach(this::m_81055098);
        }

        public void m_81055098(WorldTemplate worldTemplate) {
            this.m_33958347(C_27622957.this.new C_52967431(worldTemplate));
        }

        @Override
        public boolean m_10802945(double d, double e, int i) {
            if (i == 0 && e >= this.m_42306112() && e <= this.m_62043102()) {
                int j = this.m_01007253() / 2 - 150;
                if (C_27622957.this.f_88027816 != null) {
                    C_87704077.m_92527118(C_27622957.this.f_88027816);
                }

                int k = (int)Math.floor(e - this.m_42306112()) - this.m_28572404() + this.m_81971655() - 4;
                int l = k / this.m_26910585();
                if (d >= j && d < this.m_58016945() && l >= 0 && k >= 0 && l < this.m_94345432()) {
                    this.m_14799550(l);
                    this.m_46177587(k, l, d, e, this.m_01007253());
                    if (l >= C_27622957.this.f_04286058.m_94345432()) {
                        return super.m_10802945(d, e, i);
                    }

                    C_27622957.this.f_34163051 = l;
                    C_27622957.this.m_63134225();
                    C_27622957.this.f_39823711 = C_27622957.this.f_39823711 + 7;
                    if (C_27622957.this.f_39823711 >= 10) {
                        C_27622957.this.m_85423406();
                    }

                    return true;
                }
            }

            return super.m_10802945(d, e, i);
        }

        @Override
        public void m_14799550(int i) {
            C_27622957.this.f_34163051 = i;
            this.m_39866239(i);
            if (i != -1) {
                WorldTemplate worldTemplate = C_27622957.this.f_04286058.m_37554014(i);
                String string = RealmsScreen.m_87326710("narrator.select.list.position", i + 1, C_27622957.this.f_04286058.m_94345432());
                String string2 = RealmsScreen.m_87326710("mco.template.select.narrate.version", worldTemplate.f_74855998);
                String string3 = RealmsScreen.m_87326710("mco.template.select.narrate.authors", worldTemplate.f_64273812);
                String string4 = Realms.m_40604236(Arrays.asList(worldTemplate.f_66585714, string3, worldTemplate.f_36558518, string2, string));
                Realms.m_58352341(RealmsScreen.m_87326710("narrator.select", string4));
            }

            C_27622957.this.m_63134225();
        }

        @Override
        public void m_46177587(int i, int j, double d, double e, int k) {
            if (j < C_27622957.this.f_04286058.m_94345432()) {
                ;
            }
        }

        @Override
        public int m_73253971() {
            return this.m_94345432() * 46;
        }

        @Override
        public int m_34484173() {
            return 300;
        }

        @Override
        public void m_82604020() {
            C_27622957.this.renderBackground();
        }

        @Override
        public boolean m_41267172() {
            return C_27622957.this.m_03346955(this);
        }

        public boolean m_87611502() {
            return this.m_94345432() == 0;
        }

        public WorldTemplate m_37554014(int i) {
            return this.m_13646062().get(i).f_35703774;
        }

        public List<WorldTemplate> m_62131557() {
            return this.m_13646062().stream().map(c_52967431 -> c_52967431.f_35703774).collect(Collectors.toList());
        }
    }
}

