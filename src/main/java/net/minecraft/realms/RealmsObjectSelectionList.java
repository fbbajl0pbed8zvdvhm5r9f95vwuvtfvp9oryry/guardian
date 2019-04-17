package net.minecraft.realms;

import java.util.Collection;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiEventListener;

@Environment(EnvType.CLIENT)
public abstract class RealmsObjectSelectionList<E extends RealmListEntry> extends RealmsGuiEventListener {
    private final RealmsObjectSelectionListProxy f_87644393;

    public RealmsObjectSelectionList(int i, int j, int k, int l, int m) {
        this.f_87644393 = new RealmsObjectSelectionListProxy(this, i, j, k, l, m);
    }

    public void m_16436240(int i, int j, float f) {
        this.f_87644393.render(i, j, f);
    }

    public void m_33958347(E realmListEntry) {
        this.f_87644393.add(realmListEntry);
    }

    public void m_07886666(int i) {
        this.f_87644393.m_95536423(i);
    }

    public void m_15192806() {
        this.f_87644393.m_46348979();
    }

    public boolean m_46965097(E realmListEntry) {
        return this.f_87644393.m_49998955(realmListEntry);
    }

    public int m_01007253() {
        return this.f_87644393.m_52289502();
    }

    protected void m_81377584(int i, int j, int k, int l, Tezzelator tezzelator, int m, int n) {
    }

    public void m_96370295(int i) {
        this.f_87644393.setX(i);
    }

    public void m_26408988(int i, int j, int k, int l, int m, int n) {
        this.m_81377584(i, j, k, l, Tezzelator.INSTANCE, m, n);
    }

    public void m_39866239(int i) {
        this.f_87644393.m_69072640(i);
    }

    public void m_46177587(int i, int j, double d, double e, int k) {
    }

    public int m_94345432() {
        return this.f_87644393.size();
    }

    public void m_82604020() {
    }

    public int m_73253971() {
        return 0;
    }

    public int m_58016945() {
        return this.f_87644393.m_26712707() + this.f_87644393.getRowWidth();
    }

    public int m_42306112() {
        return this.f_87644393.m_81315331();
    }

    public int m_62043102() {
        return this.f_87644393.m_51111404();
    }

    public int m_28572404() {
        return this.f_87644393.m_32103516();
    }

    public int m_26910585() {
        return this.f_87644393.m_07382867();
    }

    public void m_93996641(int i) {
        this.f_87644393.m_43055016(i);
    }

    public int m_81971655() {
        return (int)this.f_87644393.m_90350902();
    }

    @Override
    public GuiEventListener m_32960168() {
        return this.f_87644393;
    }

    public int m_34484173() {
        return (int)(this.m_01007253() * 0.6);
    }

    public abstract boolean m_41267172();

    public void m_14799550(int i) {
        this.m_39866239(i);
    }

    @Nullable
    public E m_00350933() {
        return (E)this.f_87644393.getSelected();
    }

    public List<E> m_13646062() {
        return (List<E>)this.f_87644393.getChildren();
    }

    public void m_06796118(Collection<E> collection) {
        this.f_87644393.m_78210090(collection);
    }

    public int m_60113750(int i) {
        return this.f_87644393.m_07834828(i);
    }

    public int m_09140019() {
        return this.f_87644393.m_26712707();
    }
}

