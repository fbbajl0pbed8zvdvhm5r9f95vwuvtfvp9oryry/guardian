package net.minecraft.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiEventListener;

@Environment(EnvType.CLIENT)
public abstract class RealmsObjectSelectionList extends RealmsGuiEventListener {
    private final RealmsObjectSelectionListProxy f_73362501;
    private int f_62017050 = -1;

    public RealmsObjectSelectionList(int i, int j, int k, int l, int m) {
        this.f_73362501 = new RealmsObjectSelectionListProxy(this, i, j, k, l, m);
    }

    public void m_16436240(int i, int j, float f) {
        this.f_73362501.render(i, j, f);
    }

    public void m_33958347(RealmListEntry realmListEntry) {
        this.f_73362501.add(realmListEntry);
    }

    public void m_07886666(int i) {
        this.f_73362501.m_95536423(i);
    }

    public int m_01007253() {
        return this.f_73362501.m_52289502();
    }

    protected void m_81377584(int i, int j, int k, int l, Tezzelator tezzelator, int m, int n) {
    }

    public int m_00350933() {
        return this.f_73362501.getChildren().indexOf(this.f_73362501.getSelected());
    }

    protected void m_11415717(int i) {
        this.f_73362501.m_25017088(i);
    }

    public void m_96370295(int i) {
        this.f_73362501.setX(i);
    }

    public void m_26408988(int i, int j, int k, int l, int m, int n) {
        this.m_81377584(i, j, k, l, Tezzelator.INSTANCE, m, n);
    }

    public void m_86281304(int i, int j, int k, Tezzelator tezzelator) {
    }

    public void m_39866239(int i) {
        this.f_73362501.m_69072640(i);
    }

    public void m_46177587(int i, int j, double d, double e, int k) {
    }

    public int m_94345432() {
        return this.f_73362501.size();
    }

    public boolean m_14799550(int i, int j, double d, double e) {
        return true;
    }

    public boolean m_69897806(int i) {
        return i == this.f_62017050;
    }

    public void m_82604020() {
    }

    public int m_73253971() {
        return 0;
    }

    public int m_58016945() {
        return this.f_73362501.m_52289502() / 2 + 124;
    }

    public int m_42306112() {
        return this.f_73362501.m_81315331();
    }

    public int m_62043102() {
        return this.f_73362501.m_51111404();
    }

    public int m_28572404() {
        return this.f_73362501.m_32103516();
    }

    public int m_26910585() {
        return this.f_73362501.m_07382867();
    }

    public void m_93996641(int i) {
        this.f_73362501.m_43055016(i);
    }

    public int m_81971655() {
        return (int)this.f_73362501.m_90350902();
    }

    @Override
    public GuiEventListener m_32960168() {
        return this.f_73362501;
    }

    public int m_34484173() {
        return (int)(this.m_01007253() * 0.6);
    }

    public abstract boolean m_41267172();
}

