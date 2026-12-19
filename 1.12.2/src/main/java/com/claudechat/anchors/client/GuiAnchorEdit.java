package com.claudechat.anchors.client;

import java.io.IOException;
import com.claudechat.anchors.Anchor;
import com.claudechat.anchors.AnchorMod;
import com.claudechat.anchors.Msg;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;

/** Register a new anchor at the current position, or edit an existing one. */
public class GuiAnchorEdit extends GuiScreen {
    private static final int BTN_ICON = 1, BTN_DEFAULT = 2, BTN_SCOPE = 3, BTN_SAVE = 4, BTN_CANCEL = 5, BTN_MOVE = 6;

    private final GuiScreen parent;
    private final Anchor editing; // null = new
    private GuiTextField nameField;
    String icon;
    private boolean shared;
    private final int dim;
    private final int bx, by, bz;
    private String keepName;
    /** Editing only: move the anchor to where the player stands now. */
    private boolean moveHere;
    /** Shown grey while the name box is empty, and used as the name if nothing is typed. */
    private final String placeholder;

    public GuiAnchorEdit(GuiScreen parent, Anchor a) {
        this.parent = parent; this.editing = a;
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.func_71410_x();
        if (a != null) {
            icon = a.icon; shared = a.shared; dim = a.dim; keepName = a.name; placeholder = a.name;
            bx = (int) Math.floor(a.x); by = (int) Math.floor(a.y); bz = (int) Math.floor(a.z);
        } else {
            icon = ""; shared = false; keepName = ""; placeholder = "アンカー " + (ClientState.anchors.size() + 1);
            if (mc != null && mc.field_71439_g != null) {
                dim = mc.field_71439_g.field_71093_bK;
                bx = (int) Math.floor(mc.field_71439_g.field_70165_t); by = (int) Math.floor(mc.field_71439_g.field_70163_u); bz = (int) Math.floor(mc.field_71439_g.field_70161_v);
            } else { dim = 0; bx = by = bz = 0; }
        }
    }

    private int W() { return 300; }
    private int left() { return (field_146294_l - W()) / 2; }
    private int oy() { return Math.max(4, (field_146295_m - 182) / 2); }

    @Override
    public void func_73866_w_() {
        field_146292_n.clear();
        int l = left(), y = oy();
        if (nameField != null) keepName = nameField.func_146179_b();
        nameField = new GuiTextField(0, field_146289_q, l + 1, y + 28, W() - 2, 18);
        nameField.func_146203_f(48);
        nameField.func_146180_a(keepName);
        nameField.func_146195_b(true);
        field_146292_n.add(new GuiButton(BTN_ICON, l + 22, y + 74, 136, 20, "アイコンを選ぶ…"));
        field_146292_n.add(new GuiButton(BTN_DEFAULT, l + 162, y + 74, 138, 20, "ディメンションの既定"));
        boolean canShare = editing == null || editing.editable;
        GuiButton scope = new GuiButton(BTN_SCOPE, l, y + 100, W(), 20, shared ? "登録先: §b全員共通" : "登録先: 自分のみ");
        scope.field_146124_l = canShare;
        field_146292_n.add(scope);
        if (editing != null) {
            GuiButton move = new GuiButton(BTN_MOVE, l, y + 124, W(), 20, moveHere ? "§e位置: 現在地に変更する" : "位置: そのまま（押すと現在地に変更）");
            move.field_146124_l = editing.editable;
            field_146292_n.add(move);
        }
        field_146292_n.add(new GuiButton(BTN_SAVE, l, y + 160, W() / 2 - 2, 20, editing == null ? "登録" : "保存"));
        field_146292_n.add(new GuiButton(BTN_CANCEL, l + W() / 2 + 2, y + 160, W() / 2 - 2, 20, "キャンセル"));
    }

    @Override
    protected void func_146284_a(GuiButton b) throws IOException {
        switch (b.field_146127_k) {
            case BTN_ICON: keepName = nameField.func_146179_b(); field_146297_k.func_147108_a(new GuiIconPicker(this)); return;
            case BTN_DEFAULT: icon = ""; break;
            case BTN_SCOPE: shared = !shared; break;
            case BTN_MOVE: moveHere = !moveHere; keepName = nameField.func_146179_b(); break;
            case BTN_SAVE: save(); return;
            case BTN_CANCEL: field_146297_k.func_147108_a(parent); return;
            default:
        }
        func_73866_w_();
    }

    private void save() {
        String name = nameField.func_146179_b().trim();
        if (name.isEmpty()) name = placeholder;
        if (editing == null) AnchorMod.net.sendToServer(new Msg(Msg.ADD, esc(name) + "\t" + esc(icon) + "\t" + (shared ? 1 : 0)));
        else AnchorMod.net.sendToServer(new Msg(Msg.EDIT, esc(editing.id) + "\t" + esc(name) + "\t" + esc(icon) + "\t" + (shared ? 1 : 0) + "\t" + (moveHere ? 1 : 0)));
        field_146297_k.func_147108_a(parent);
    }

    private static String esc(String s) { return s == null ? "" : s.replace("\\", "\\\\").replace("\t", " ").replace("\n", " "); }

    @Override
    protected void func_73869_a(char c, int key) throws IOException {
        if (key == 1) { field_146297_k.func_147108_a(parent); return; }
        if (key == 28 || key == 156) { save(); return; }
        if (nameField.func_146201_a(c, key)) return;
        super.func_73869_a(c, key);
    }

    @Override
    protected void func_73864_a(int x, int y, int b) throws IOException { super.func_73864_a(x, y, b); nameField.func_146192_a(x, y, b); }

    @Override
    public void func_73876_c() { if (nameField != null) nameField.func_146178_a(); }

    @Override
    public boolean func_73868_f() { return false; }

    @Override
    public void func_73863_a(int mouseX, int mouseY, float partial) {
        func_146276_q_();
        int l = left(), y = oy();
        func_73732_a(field_146289_q, editing == null ? "アンカーポイントを登録" : "アンカーポイントを編集", field_146294_l / 2, y + 2, 0xFFFF55);
        func_73731_b(field_146289_q, "名前", l, y + 18, 0xCCCCCC);
        nameField.func_146194_f();
        if (nameField.func_146179_b().isEmpty()) func_73731_b(field_146289_q, "§8" + placeholder + "  §8（空のままならこの名前）", l + 5, y + 33, 0x777777);
        String shownIcon = icon == null || icon.isEmpty() ? ClientState.defaultIcon(dim) : icon;
        net.minecraft.item.ItemStack st = Icons.forEntry(shownIcon, false);
        func_73731_b(field_146289_q, "アイコン: " + Icons.name(st, shownIcon) + (icon == null || icon.isEmpty() ? " §7（既定）" : ""), l + 22, y + 58, 0xFFFFFF);
        if (editing == null) func_73731_b(field_146289_q, "§7座標: " + bx + ", " + by + ", " + bz + "  " + ClientState.dimName(dim) + "（現在地）", l, y + 128, 0xAAAAAA);
        else {
            net.minecraft.entity.player.EntityPlayer me = field_146297_k.field_71439_g;
            String now = "§7座標: " + bx + ", " + by + ", " + bz + "  " + ClientState.dimName(dim);
            if (moveHere && me != null)
                now += "  §e→ " + (int) Math.floor(me.field_70165_t) + ", " + (int) Math.floor(me.field_70163_u) + ", " + (int) Math.floor(me.field_70161_v) + "  " + ClientState.dimName(me.field_71093_bK);
            func_73731_b(field_146289_q, now, l, y + 148, 0xAAAAAA);
        }
        if (editing != null && !editing.editable) func_73731_b(field_146289_q, "§cこのアンカーは作成者かOPしか変更できません", l, y + 184, 0xFF5555);
        super.func_73863_a(mouseX, mouseY, partial);
        Icons.draw(field_146297_k, st, l, y + 54);
    }
}
