package net.minecraft.realms;

import java.util.Collection;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_08318585;

@Environment(EnvType.CLIENT)
public class RealmsObjectSelectionListProxy<E extends C_08318585.C_95756557<E>> extends C_08318585<E> {
    private final RealmsObjectSelectionList f_95018057;

    public RealmsObjectSelectionListProxy(RealmsObjectSelectionList realmsObjectSelectionList, int i, int j, int k, int l, int m) {
        super(Minecraft.getInstance(), i, j, k, l, m);
        this.f_95018057 = realmsObjectSelectionList;
    }

    @Override
    public int size() {
        return super.size();
    }

    public void m_46348979() {
        super.clear();
    }

    @Override
    public boolean m_11149223() {
        return this.f_95018057.m_41267172();
    }

    protected void m_69072640(int i) {
        if (i == -1) {
            super.setSelected(null);
        } else if (super.size() != 0) {
            E c_95756557 = super.getEntry(i);
            super.setSelected(c_95756557);
        }
    }

    public void setSelected(@Nullable E c_95756557) {
        super.setSelected(c_95756557);
        this.f_95018057.m_14799550(super.getChildren().indexOf(c_95756557));
    }

    @Override
    public void m_73025081() {
        this.f_95018057.m_82604020();
    }

    public int m_52289502() {
        return this.width;
    }

    @Override
    public int getHeight() {
        return this.f_95018057.m_73253971();
    }

    @Override
    public int m_16236042() {
        return this.f_95018057.m_58016945();
    }

    @Override
    public boolean mouseScrolled(double d, double e, double f) {
        return this.f_95018057.m_71516961(d, e, f) ? true : super.mouseScrolled(d, e, f);
    }

    @Override
    public int getRowWidth() {
        return this.f_95018057.m_34484173();
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        return this.f_95018057.m_10802945(d, e, i) ? true : m_49155749(this, d, e, i);
    }

    @Override
    public boolean mouseReleased(double d, double e, int i) {
        return this.f_95018057.m_73025846(d, e, i);
    }

    @Override
    public boolean mouseDragged(double d, double e, int i, double f, double g) {
        return this.f_95018057.m_00867218(d, e, i, f, g) ? true : super.mouseDragged(d, e, i, f, g);
    }

    protected final int add(E c_95756557) {
        return super.add(c_95756557);
    }

    public E m_95536423(int i) {
        return super.m_95536423(i);
    }

    public boolean m_49998955(E c_95756557) {
        return super.m_49998955(c_95756557);
    }

    @Override
    public void m_43055016(double d) {
        super.m_43055016(d);
    }

    public int m_81315331() {
        return this.minY;
    }

    public int m_51111404() {
        return this.maxY;
    }

    public int m_32103516() {
        return this.headerHeight;
    }

    public int m_07382867() {
        return this.itemHeight;
    }

    @Override
    public boolean keyPressed(int i, int j, int k) {
        return super.keyPressed(i, j, k) ? true : this.f_95018057.m_56852870(i, j, k);
    }

    @Override
    public void m_78210090(Collection<E> collection) {
        super.m_78210090(collection);
    }

    @Override
    public int m_07834828(int i) {
        return super.m_07834828(i);
    }

    @Override
    public int m_26712707() {
        return super.m_26712707();
    }
}

