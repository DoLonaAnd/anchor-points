package com.claudechat.anchors.client;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import com.claudechat.anchors.Anchor;
import com.claudechat.anchors.AnchorMod;
import com.claudechat.anchors.Msg;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.input.Mouse;

/** Main screen: list, sort, filter, register, teleport, edit, delete. */
public class GuiAnchorList extends GuiScreen {
    private static final int ROW_H = 22;
    private static final int BTN_ADD = 1, BTN_SORT = 2, BTN_SCOPE = 3, BTN_TP = 4, BTN_EDIT = 5, BTN_DEL = 6, BTN_CLOSE = 7, BTN_TRACK = 8;
    private static final String[] SORTS = { "名前", "距離", "新しい順", "ディメンション" };
    private static final String[] SCOPES = { "すべて", "★ お気に入り", "自分の", "全員共通", "このディメンション" };
    /** Width of the ★ / pin column at the left of each row. */
    private static final int MARK_W = 12;

    // remembered between openings
    private static int sortMode = 1, scopeMode = 0;
    private static String lastFilter = "";

    private GuiTextField filter;
    private final List<Anchor> shown = new ArrayList<Anchor>();
    private String selectedId = null;
    private String confirmDeleteId = null;
    private int scroll = 0;
    private GuiButton tpBtn, editBtn, delBtn, trackBtn;
    private String markTip;

    private int W() { return Math.min(400, field_146294_l - 20); }
    private int left() { return (field_146294_l - W()) / 2; }
    private int rows() { return Math.max(3, Math.min(10, (field_146295_m - 120) / ROW_H)); }
    private int oy() { return Math.max(4, (field_146295_m - (62 + rows() * ROW_H + 50)) / 2); }
    private int listY() { return oy() + 62; }

    @Override
    public void func_73866_w_() {
        field_146292_n.clear();
        int l = left(), w = W(), y = oy();
        field_146292_n.add(new GuiButton(BTN_ADD, l, y + 14, 130, 20, "＋ 現在地を登録"));
        String keep = filter == null ? lastFilter : filter.func_146179_b();
        filter = new GuiTextField(0, field_146289_q, l + 135, y + 15, w - 136, 18);
        filter.func_146203_f(40);
        filter.func_146180_a(keep);
        filter.func_146195_b(true);
        field_146292_n.add(new GuiButton(BTN_SORT, l, y + 38, w / 2 - 2, 20, "並び: " + SORTS[sortMode]));
        field_146292_n.add(new GuiButton(BTN_SCOPE, l + w / 2 + 2, y + 38, w / 2 - 2, 20, "表示: " + SCOPES[scopeMode]));
        int by = listY() + rows() * ROW_H + 6, bw = (w - 16) / 5;
        trackBtn = new GuiButton(BTN_TRACK, l, by, bw, 20, "追跡");
        tpBtn = new GuiButton(BTN_TP, l + (bw + 4), by, bw, 20, "テレポート");
        editBtn = new GuiButton(BTN_EDIT, l + (bw + 4) * 2, by, bw, 20, "編集");
        delBtn = new GuiButton(BTN_DEL, l + (bw + 4) * 3, by, bw, 20, "削除");
        field_146292_n.add(trackBtn); field_146292_n.add(tpBtn); field_146292_n.add(editBtn); field_146292_n.add(delBtn);
        field_146292_n.add(new GuiButton(BTN_CLOSE, l + (bw + 4) * 4, by, w - (bw + 4) * 4, 20, "閉じる"));
        refresh();
    }

    /** Rebuild the visible list (also called when a new list arrives from the server). */
    public void refresh() {
        if (filter == null) return;
        lastFilter = filter.func_146179_b();
        String q = lastFilter.trim().toLowerCase(Locale.ROOT);
        int myDim = field_146297_k != null && field_146297_k.field_71439_g != null ? field_146297_k.field_71439_g.field_71093_bK : 0;
        shown.clear();
        for (Anchor a : ClientState.anchors) {
            boolean mine = a.owner.equals(ClientState.myUuid);
            if (scopeMode == 1 && !ClientState.isFav(a)) continue;
            if (scopeMode == 2 && !mine) continue;
            if (scopeMode == 3 && !a.shared) continue;
            if (scopeMode == 4 && a.dim != myDim) continue;
            if (!q.isEmpty()) {
                String hay = (a.name + " " + a.ownerName + " " + ClientState.dimName(a.dim)).toLowerCase(Locale.ROOT);
                if (!hay.contains(q)) continue;
            }
            shown.add(a);
        }
        Comparator<Anchor> byName = new Comparator<Anchor>() { public int compare(Anchor a, Anchor b) { return a.name.compareToIgnoreCase(b.name); } };
        Comparator<Anchor> cmp;
        switch (sortMode) {
            case 1: cmp = new Comparator<Anchor>() { public int compare(Anchor a, Anchor b) { return Double.compare(dist(a), dist(b)); } }; break;
            case 2: cmp = new Comparator<Anchor>() { public int compare(Anchor a, Anchor b) { return Long.compare(b.created, a.created); } }; break;
            case 3: cmp = new Comparator<Anchor>() { public int compare(Anchor a, Anchor b) { int c = Integer.compare(dimOrder(a.dim), dimOrder(b.dim)); return c != 0 ? c : a.name.compareToIgnoreCase(b.name); } }; break;
            default: cmp = byName;
        }
        Collections.sort(shown, cmp);
        // pinned anchors always stay at the top (in the chosen order among themselves)
        final Comparator<Anchor> inner = cmp;
        Collections.sort(shown, new Comparator<Anchor>() { public int compare(Anchor a, Anchor b) {
            boolean pa = ClientState.isPinned(a), pb = ClientState.isPinned(b);
            return pa == pb ? 0 : pa ? -1 : 1;
        } });
        int max = Math.max(0, shown.size() - rows());
        if (scroll > max) scroll = max;
        if (scroll < 0) scroll = 0;
        updateButtons();
    }

    private static int dimOrder(int d) { return d == 0 ? -1000 : d == -1 ? -999 : d == 1 ? -998 : d; }

    private double dist(Anchor a) {
        if (field_146297_k == null || field_146297_k.field_71439_g == null) return Double.MAX_VALUE;
        if (a.dim != field_146297_k.field_71439_g.field_71093_bK) return Double.MAX_VALUE / 2 + dimOrder(a.dim);
        double dx = a.x - field_146297_k.field_71439_g.field_70165_t, dy = a.y - field_146297_k.field_71439_g.field_70163_u, dz = a.z - field_146297_k.field_71439_g.field_70161_v;
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    private Anchor selected() {
        if (selectedId == null) return null;
        for (Anchor a : shown) if (a.id.equals(selectedId)) return a;
        return null;
    }

    private void updateButtons() {
        Anchor s = selected();
        if (tpBtn != null) tpBtn.field_146124_l = s != null && ClientState.canTeleport;
        if (trackBtn != null) {
            boolean sameDim = s != null && field_146297_k != null && field_146297_k.field_71439_g != null && s.dim == field_146297_k.field_71439_g.field_71093_bK;
            boolean tracking = TrackerHud.isTracking(s);
            trackBtn.field_146124_l = s != null && (sameDim || tracking);
            trackBtn.field_146126_j = tracking ? "§e追跡解除" : "追跡";
        }
        if (editBtn != null) editBtn.field_146124_l = s != null && s.editable;
        if (delBtn != null) {
            delBtn.field_146124_l = s != null && s.editable;
            delBtn.field_146126_j = s != null && s.id.equals(confirmDeleteId) ? "§c本当に削除?" : "削除";
        }
    }

    @Override
    protected void func_146284_a(GuiButton b) throws IOException {
        Anchor s = selected();
        switch (b.field_146127_k) {
            case BTN_ADD: field_146297_k.func_147108_a(new GuiAnchorEdit(this, null)); return;
            case BTN_SORT: sortMode = (sortMode + 1) % SORTS.length; b.field_146126_j = "並び: " + SORTS[sortMode]; break;
            case BTN_SCOPE: scopeMode = (scopeMode + 1) % SCOPES.length; b.field_146126_j = "表示: " + SCOPES[scopeMode]; scroll = 0; break;
            case BTN_TP:
                if (s != null) { AnchorMod.net.sendToServer(new Msg(Msg.TELEPORT, s.id)); field_146297_k.func_147108_a(null); }
                return;
            case BTN_TRACK:
                if (s == null) break;
                if (TrackerHud.isTracking(s)) TrackerHud.stop();
                else if (field_146297_k.field_71439_g != null && s.dim == field_146297_k.field_71439_g.field_71093_bK) { TrackerHud.start(s); field_146297_k.func_147108_a(null); return; }
                break;
            case BTN_EDIT: if (s != null) field_146297_k.func_147108_a(new GuiAnchorEdit(this, s)); return;
            case BTN_DEL:
                if (s == null) break;
                if (s.id.equals(confirmDeleteId)) { AnchorMod.net.sendToServer(new Msg(Msg.DELETE, s.id)); confirmDeleteId = null; selectedId = null; }
                else confirmDeleteId = s.id;
                break;
            case BTN_CLOSE: field_146297_k.func_147108_a(null); return;
            default:
        }
        refresh();
    }

    @Override
    protected void func_73869_a(char c, int key) throws IOException {
        if (key == 1) { field_146297_k.func_147108_a(null); return; }
        if (filter.func_146201_a(c, key)) { scroll = 0; refresh(); return; }
        super.func_73869_a(c, key);
    }

    @Override
    protected void func_73864_a(int x, int y, int button) throws IOException {
        super.func_73864_a(x, y, button);
        filter.func_146192_a(x, y, button);
        int ly = listY();
        if (x >= left() && x < left() + W() && y >= ly && y < ly + rows() * ROW_H) {
            int idx = scroll + (y - ly) / ROW_H;
            if (idx < shown.size()) {
                if (x < left() + MARK_W) {   // ★ (upper half) / pin (lower half)
                    Anchor a = shown.get(idx);
                    if ((y - ly) % ROW_H < ROW_H / 2) ClientState.toggleFav(a); else ClientState.togglePin(a);
                    refresh();
                    return;
                }
                String id = shown.get(idx).id;
                if (!id.equals(selectedId)) confirmDeleteId = null;
                selectedId = id;
                updateButtons();
            }
        }
    }

    @Override
    public void func_146274_d() throws IOException {
        super.func_146274_d();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) {
            scroll += wheel > 0 ? -1 : 1;
            refresh();
        }
    }

    @Override
    public void func_73876_c() { if (filter != null) filter.func_146178_a(); }

    @Override
    public boolean func_73868_f() { return false; }

    @Override
    public void func_73863_a(int mouseX, int mouseY, float partial) {
        func_146276_q_();
        markTip = null;
        int l = left(), w = W(), y = oy(), ly = listY();
        func_73732_a(field_146289_q, "アンカーポイント", field_146294_l / 2, y + 2, 0xFFFF55);
        filter.func_146194_f();
        if (filter.func_146179_b().isEmpty()) func_73731_b(field_146289_q, "§8名前・作成者・ディメンションで絞り込み", l + 140, y + 20, 0x777777);

        func_73734_a(l, ly, l + w, ly + rows() * ROW_H, 0x60000000);
        if (!ClientState.received) func_73732_a(field_146289_q, "読み込み中…", field_146294_l / 2, ly + 8, 0xAAAAAA);
        else if (shown.isEmpty()) func_73732_a(field_146289_q, ClientState.anchors.isEmpty() ? "まだ登録がありません。「＋ 現在地を登録」から追加できます" : "条件に合うアンカーがありません", field_146294_l / 2, ly + 8, 0xAAAAAA);

        for (int i = 0; i < rows(); i++) {
            int idx = scroll + i;
            if (idx >= shown.size()) break;
            Anchor a = shown.get(idx);
            int ry = ly + i * ROW_H;
            boolean sel = a.id.equals(selectedId);
            boolean hover = mouseX >= l && mouseX < l + w && mouseY >= ry && mouseY < ry + ROW_H;
            boolean pinned = ClientState.isPinned(a);
            if (pinned) func_73734_a(l, ry, l + w, ry + ROW_H, 0x283C8CFF);
            if (sel) func_73734_a(l, ry, l + w, ry + ROW_H, 0x70FFFFFF);
            else if (hover) func_73734_a(l, ry, l + w, ry + ROW_H, 0x30FFFFFF);
            boolean overMark = hover && mouseX < l + MARK_W;
            boolean overStar = overMark && mouseY < ry + ROW_H / 2, overPin = overMark && !overStar;
            func_73731_b(field_146289_q, ClientState.isFav(a) ? "§6★" : overStar ? "§7☆" : "§8☆", l + 2, ry + 2, 0xFFFFFF);
            func_73731_b(field_146289_q, pinned ? "§b▲" : overPin ? "§7△" : "§8△", l + 2, ry + 12, 0xFFFFFF);
            if (overStar) markTip = ClientState.isFav(a) ? "お気に入りから外す" : "お気に入りに追加（表示:「★ お気に入り」で絞り込み）";
            if (overPin) markTip = pinned ? "ピン留めを外す" : "ピン留め（並び順に関係なくリストの一番上に表示）";
            String name = (TrackerHud.isTracking(a) ? "§e◎ §f" : "") + a.name;
            String tag = a.shared ? (a.owner.equals(ClientState.myUuid) ? "§b[共通]" : "§b[共通: " + a.ownerName + "]") : "§7[自分]";
            String detail = "§7" + (int) Math.floor(a.x) + ", " + (int) Math.floor(a.y) + ", " + (int) Math.floor(a.z) + "  " + ClientState.dimName(a.dim);
            double d = dist(a);
            String ds = d >= Double.MAX_VALUE / 4 ? "§8別ディメンション" : "§e" + (int) Math.round(d) + "m";
            func_73731_b(field_146289_q, name + " " + tag, l + MARK_W + 22, ry + 2, 0xFFFFFF);
            func_73731_b(field_146289_q, detail, l + MARK_W + 22, ry + 12, 0xAAAAAA);
            func_73731_b(field_146289_q, ds, l + w - 4 - field_146289_q.func_78256_a(ds), ry + 7, 0xFFFFFF);
        }
        if (shown.size() > rows()) {
            int total = shown.size(), h = rows() * ROW_H, bar = Math.max(8, h * rows() / total), pos = (h - bar) * scroll / Math.max(1, total - rows());
            func_73734_a(l + w - 2, ly + pos, l + w, ly + pos + bar, 0xFFAAAAAA);
        }

        int by = ly + rows() * ROW_H + 30;
        Anchor sel = selected();
        if (sel != null && field_146297_k.field_71439_g != null && sel.dim != field_146297_k.field_71439_g.field_71093_bK && !TrackerHud.isTracking(sel))
            func_73732_a(field_146289_q, "§7追跡は同じディメンションにあるアンカーだけ使えます", field_146294_l / 2, by, 0x888888);
        else if (!ClientState.canTeleport && ClientState.received)
            func_73732_a(field_146289_q, "§7テレポートはOPかクリエイティブモードのときに使えます", field_146294_l / 2, by, 0x888888);
        if (!ClientState.lastText.isEmpty() && System.currentTimeMillis() - ClientState.lastTextTime < 6000)
            func_73732_a(field_146289_q, ClientState.lastText, field_146294_l / 2, by + 10, 0x55FF55);

        super.func_73863_a(mouseX, mouseY, partial);
        for (int i = 0; i < rows(); i++) {
            int idx = scroll + i;
            if (idx >= shown.size()) break;
            Icons.draw(field_146297_k, Icons.forEntry(ClientState.iconOf(shown.get(idx)), false), l + MARK_W + 3, ly + i * ROW_H + 3);
        }
        if (markTip != null) func_146283_a(java.util.Collections.singletonList(markTip), mouseX, mouseY);
    }
}
