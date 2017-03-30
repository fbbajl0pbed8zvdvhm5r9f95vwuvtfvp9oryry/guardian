package net.minecraft.advancement;

import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;

public class AdvancementNode {
    private final Advancement advancement;
    private final AdvancementNode parent;
    private final AdvancementNode previousSibling;
    private final int index;
    private final List<AdvancementNode> children = Lists.newArrayList();
    private AdvancementNode ancestor = null;
    private AdvancementNode priorityChild = null;
    private int depth;
    private int row;
    private int mod;
    private int change;
    private int shift;

    public AdvancementNode(Advancement advancement, @Nullable AdvancementNode advancementNode, @Nullable AdvancementNode advancementNode2, int i, int j) {
        if (advancement.getInfo() == null) {
            throw new IllegalArgumentException("Can't position an invisible advancement!");
        }

        this.advancement = advancement;
        this.parent = advancementNode;
        this.previousSibling = advancementNode2;
        this.index = i;
        this.depth = j;
        AdvancementNode advancementNode3 = null;

        for (Advancement advancement2 : advancement.getChildren()) {
            advancementNode3 = this.addChild(advancement2, advancementNode3);
        }
    }

    @Nullable
    private AdvancementNode addChild(Advancement advancement, @Nullable AdvancementNode advancementNode) {
        if (advancement.getInfo() != null) {
            advancementNode = new AdvancementNode(advancement, this, advancementNode, this.children.size(), this.depth + 1);
            this.children.add(advancementNode);
        } else {
            for (Advancement advancement2 : advancement.getChildren()) {
                advancementNode = this.addChild(advancement2, advancementNode);
            }
        }

        return advancementNode;
    }

    private void firstWalk() {
        if (this.children.isEmpty()) {
            if (this.previousSibling != null) {
                this.row = this.previousSibling.row + 1;
            } else {
                this.row = 0;
            }
        } else {
            AdvancementNode advancementNode = null;

            for (AdvancementNode advancementNode2 : this.children) {
                advancementNode2.firstWalk();
                advancementNode = advancementNode2.apportion(advancementNode == null ? advancementNode2 : advancementNode);
            }

            this.doShifts();
            int i = (this.children.get(0).row + this.children.get(this.children.size() - 1).row) / 2;
            if (this.previousSibling != null) {
                this.row = this.previousSibling.row + 1;
                this.mod = this.row - i;
            } else {
                this.row = i;
            }
        }
    }

    private int secondWalk(int i, int j, int k) {
        this.row += i;
        this.depth = j;
        if (this.row < k) {
            k = this.row;
        }

        for (AdvancementNode advancementNode : this.children) {
            k = advancementNode.secondWalk(i + this.mod, j + 1, k);
        }

        return k;
    }

    private void thirdWalk(int i) {
        this.row += i;

        for (AdvancementNode advancementNode : this.children) {
            advancementNode.thirdWalk(i);
        }
    }

    private void doShifts() {
        int i = 0;
        int j = 0;

        for (int k = this.children.size() - 1; k >= 0; k--) {
            AdvancementNode advancementNode = this.children.get(k);
            advancementNode.row += i;
            advancementNode.mod += i;
            j += advancementNode.change;
            i += advancementNode.shift + j;
        }
    }

    @Nullable
    private AdvancementNode getFirstChild() {
        if (this.priorityChild != null) {
            return this.priorityChild;
        } else {
            return !this.children.isEmpty() ? this.children.get(0) : null;
        }
    }

    @Nullable
    private AdvancementNode getLastChild() {
        if (this.priorityChild != null) {
            return this.priorityChild;
        } else {
            return !this.children.isEmpty() ? this.children.get(this.children.size() - 1) : null;
        }
    }

    private AdvancementNode apportion(AdvancementNode advancementNode) {
        if (this.previousSibling == null) {
            return advancementNode;
        }

        AdvancementNode advancementNode2 = this;
        AdvancementNode advancementNode3 = this;
        AdvancementNode advancementNode4 = this.previousSibling;
        AdvancementNode advancementNode5 = this.parent.children.get(0);
        int i = this.mod;
        int j = this.mod;
        int k = advancementNode4.mod;
        int l = advancementNode5.mod;

        while (advancementNode4.getLastChild() != null && advancementNode2.getFirstChild() != null) {
            advancementNode4 = advancementNode4.getLastChild();
            advancementNode2 = advancementNode2.getFirstChild();
            advancementNode5 = advancementNode5.getFirstChild();
            advancementNode3 = advancementNode3.getLastChild();
            advancementNode3.ancestor = this;
            int m = advancementNode4.row + k - (advancementNode2.row + i) + 1;
            if (m > 0) {
                advancementNode4.getAncestor(this, advancementNode).move(this, m);
                i += m;
                j += m;
            }

            k += advancementNode4.mod;
            i += advancementNode2.mod;
            l += advancementNode5.mod;
            j += advancementNode3.mod;
        }

        if (advancementNode4.getLastChild() != null && advancementNode3.getLastChild() == null) {
            advancementNode3.priorityChild = advancementNode4.getLastChild();
            advancementNode3.mod += k - j;
        } else {
            if (advancementNode2.getFirstChild() != null && advancementNode5.getFirstChild() == null) {
                advancementNode5.priorityChild = advancementNode2.getFirstChild();
                advancementNode5.mod += i - l;
            }

            advancementNode = this;
        }

        return advancementNode;
    }

    private void move(AdvancementNode advancementNode, int i) {
        int j = advancementNode.index - this.index;
        if (j != 0) {
            advancementNode.change -= i / j;
            this.change += i / j;
        }

        advancementNode.shift += i;
        advancementNode.row += i;
        advancementNode.mod += i;
    }

    private AdvancementNode getAncestor(AdvancementNode advancementNode, AdvancementNode advancementNode2) {
        return this.ancestor != null && advancementNode.parent.children.contains(this.ancestor) ? this.ancestor : advancementNode2;
    }

    private void setPosition() {
        if (this.advancement.getInfo() != null) {
            this.advancement.getInfo().setPosition(this.depth, this.row);
        }

        if (!this.children.isEmpty()) {
            for (AdvancementNode advancementNode : this.children) {
                advancementNode.setPosition();
            }
        }
    }

    public static void run(Advancement advancement) {
        if (advancement.getInfo() == null) {
            throw new IllegalArgumentException("Can't position children of an invisible root!");
        }

        AdvancementNode advancementNode = new AdvancementNode(advancement, null, null, 0, 0);
        advancementNode.firstWalk();
        int i = advancementNode.secondWalk(0, 0, advancementNode.row);
        if (i < 0) {
            advancementNode.thirdWalk(-i);
        }

        advancementNode.setPosition();
    }
}

