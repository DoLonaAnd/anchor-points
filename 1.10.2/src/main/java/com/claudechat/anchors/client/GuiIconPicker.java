package com.claudechat.anchors.client;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Mouse;

/** Browse every registered block / item (with icons) and click to add or remove it. */
public class GuiIconPicker extends GuiScreen {
    private static final int SLOT = 18;
    private static final int BTN_PREV = 1, BTN_NEXT = 2, BTN_BACK = 3;

    static final class Entry {
        final String id, name, search, modName; final ItemStack icon;
        Entry(String id, String name, ItemStack icon) {
            this.id = id; this.name = name; this.icon = icon;
            this.modName = modName(id);
            this.search = (id + " " + name + " @" + modName).toLowerCase(Locale.ROOT);
        }
        private static String modName(String id) {
            int c = id.indexOf(':');
            String domain = c > 0 ? id.substring(0, c) : "minecraft";
            if ("minecraft".equals(domain)) return "Minecraft";
            try {
                net.minecraftforge.fml.common.ModContainer mc = net.minecraftforge.fml.common.Loader.instance().getIndexedModList().get(domain);
                if (mc != null && mc.getName() != null) return mc.getName();
            } catch (Throwable ignored) {}
            return domain;
        }
    }

    private final GuiAnchorEdit parent;
    private final boolean items = false, withMeta = false;
    private final List<Entry> all = new ArrayList<Entry>();
    private final List<Entry> shown = new ArrayList<Entry>();
    private GuiTextField search;
    private String lastQuery = null;
    private int page = 0;
    private String status = "";
    private int statusColor = 0xAAAAAA;

    public GuiIconPicker(GuiAnchorEdit parent) { this.parent = parent; build(); }

    private void build() {
        Set<String> seen = new HashSet<String>();
        try {
            if (items) {
                for (ResourceLocation key : Item.field_150901_e.func_148742_b()) {
                    Item it = Item.field_150901_e.func_82594_a(key);
                    String id = String.valueOf(key);
                    if (it == null || !seen.add(id)) continue;
                    ItemStack st = Icons.forItem(it);
                    Entry en = new Entry(id, Icons.name(st, id), st); all.add(en);
                }
            } else {
                for (ResourceLocation key : Block.field_149771_c.func_148742_b()) {
                    Block b = Block.field_149771_c.func_82594_a(key);
                    String id = String.valueOf(key);
                    if (b == null || "minecraft:air".equals(id)) continue;
                    if (withMeta) {
                        java.util.List<Integer> metas = Icons.variantMetas(b);
                        if (metas.size() > 1) {
                            for (int m : metas) {
                                ItemStack st = Icons.forBlock(b, m);
                                String eid = id + ":" + m;
                                if (!seen.add(eid)) continue;
                                Entry en = new Entry(eid, Icons.name(st, eid), st); all.add(en);
                            }
                            continue;
                        }
                        if (seen.add(id)) {
                            ItemStack st = Icons.forBlock(b, 0);
                            Entry en = new Entry(id, Icons.name(st, id), st); all.add(en);
                        }
                    } else if (seen.add(id)) {
                        ItemStack st = Icons.forBlock(b, 0);
                        Entry en = new Entry(id, Icons.name(st, id), st); all.add(en);
                    }
                }
            }
        } catch (Throwable t) {
            status = "一覧の取得に失敗しました: " + t; statusColor = 0xFF5555;
        }
        java.util.Collections.sort(all, new java.util.Comparator<Entry>() {
            public int compare(Entry a, Entry b) { return a.id.compareTo(b.id); }
        });
    }

    // ---- grid geometry (JEI-like) ----
    private int cols() { return Math.max(1, Math.min(20, (field_146294_l - 20) / SLOT)); }
    private int rows() { return Math.max(1, (field_146295_m - 44 - 40) / SLOT); }
    private int perPage() { return cols() * rows(); }
    private int gridX() { return (field_146294_l - cols() * SLOT) / 2; }
    private int gridY() { return 44; }
    private int pages() { return Math.max(1, (shown.size() + perPage() - 1) / perPage()); }
    private int barX() { return gridX(); }
    private int barW() { return cols() * SLOT; }

    private void filter() {
        String q = search == null ? "" : search.func_146179_b().trim().toLowerCase(Locale.ROOT);
        if (q.equals(lastQuery)) return;
        lastQuery = q; page = 0; shown.clear();
        for (Entry e : all) if (q.isEmpty() || e.search.contains(q)) shown.add(e);
    }

    private boolean isRegistered(Entry e) { return parent.icon != null && parent.icon.equalsIgnoreCase(e.id); }

    /** Index into {@link #shown} under the mouse, or -1. */
    private int slotAt(int mx, int my) {
        int cx = mx - gridX(), cy = my - gridY();
        if (cx < 0 || cy < 0) return -1;
        int c = cx / SLOT, r = cy / SLOT;
        if (c >= cols() || r >= rows()) return -1;
        int idx = page * perPage() + r * cols() + c;
        return idx < shown.size() ? idx : -1;
    }

    @Override
    public void func_73866_w_() {
        String keep = search == null ? "" : search.func_146179_b();
        int bottom = field_146295_m - 24;
        search = new GuiTextField(0, field_146289_q, barX() + 1, bottom + 1, Math.max(60, barW() - 66), 18);
        search.func_146203_f(64);
        search.func_146180_a(keep);
        search.func_146195_b(true);
        lastQuery = null;
        int keepPage = page;
        filter();
        page = Math.max(0, Math.min(keepPage, pages() - 1));
        field_146292_n.clear();
        GuiButton prev = new GuiButton(BTN_PREV, barX(), 20, 20, 20, "<");
        GuiButton next = new GuiButton(BTN_NEXT, barX() + barW() - 20, 20, 20, 20, ">");
        field_146292_n.add(prev); field_146292_n.add(next);
        field_146292_n.add(new GuiButton(BTN_BACK, barX() + barW() - 62, bottom, 62, 20, "戻る"));
        updateArrows();
    }

    private void updateArrows() {
        for (GuiButton b : field_146292_n) {
            if (b.field_146127_k == BTN_PREV) b.field_146124_l = pages() > 1;
            if (b.field_146127_k == BTN_NEXT) b.field_146124_l = pages() > 1;
        }
    }

    private void turn(int delta) {
        int n = pages();
        page = ((page + delta) % n + n) % n; // wraps around like JEI
    }

    @Override
    protected void func_146284_a(GuiButton b) throws IOException {
        int id = b.field_146127_k;
        if (id == BTN_BACK) { field_146297_k.func_147108_a(parent); return; }
        if (id == BTN_PREV) turn(-1);
        else if (id == BTN_NEXT) turn(1);
    }

    private void toggle(Entry e) { parent.icon = e.id; field_146297_k.func_147108_a(parent); }

    @Override
    protected void func_73869_a(char c, int key) throws IOException {
        if (key == 1) { field_146297_k.func_147108_a(parent); return; } // Esc returns to the editor
        if (search.func_146201_a(c, key)) { filter(); updateArrows(); return; }
        super.func_73869_a(c, key);
    }

    @Override
    protected void func_73864_a(int x, int y, int button) throws IOException {
        int idx = slotAt(x, y);
        if (idx >= 0 && (button == 0 || button == 1)) { toggle(shown.get(idx)); return; }
        super.func_73864_a(x, y, button);
        search.func_146192_a(x, y, button);
    }

    @Override
    public void func_146274_d() throws IOException {
        super.func_146274_d();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0 && pages() > 1) turn(wheel > 0 ? -1 : 1);
    }

    @Override
    public void func_73876_c() { if (search != null) search.func_146178_a(); }

    @Override
    public void func_73863_a(int mouseX, int mouseY, float partial) {
        func_146276_q_();
                func_73732_a(field_146289_q, "アイコンにするブロックを選ぶ（クリックで決定・緑枠＝現在のアイコン）", field_146294_l / 2, 6, 0xFFFF55);
        func_73732_a(field_146289_q, (page + 1) + "/" + pages(), field_146294_l / 2, 26, 0xFFFFFF);

        int per = perPage(), cols = cols(), gx = gridX(), gy = gridY();
        // slot backgrounds for registered entries
        for (int i = 0; i < per; i++) {
            int idx = page * per + i;
            if (idx >= shown.size()) break;
            if (isRegistered(shown.get(idx))) {
                int x = gx + (i % cols) * SLOT, y = gy + (i / cols) * SLOT;
                func_73734_a(x, y, x + SLOT, y + SLOT, 0xFF2E7D32);
                func_73734_a(x + 1, y + 1, x + SLOT - 1, y + SLOT - 1, 0x8000AA00);
            }
        }
        int hover = slotAt(mouseX, mouseY);
        if (hover >= 0) {
            int i = hover - page * per;
            int x = gx + (i % cols) * SLOT, y = gy + (i / cols) * SLOT;
            func_73734_a(x + 1, y + 1, x + SLOT - 1, y + SLOT - 1, 0x80FFFFFF);
        }
        for (int i = 0; i < per; i++) {
            int idx = page * per + i;
            if (idx >= shown.size()) break;
            Entry e = shown.get(idx);
            int x = gx + (i % cols) * SLOT + 1, y = gy + (i / cols) * SLOT + 1;
            if (e.icon != null) Icons.draw(field_146297_k, e.icon, x, y);
            else func_73731_b(field_146289_q, "?", x + 5, y + 4, 0xFF5555); // block without an item form
        }
        if (shown.isEmpty()) func_73732_a(field_146289_q, "見つかりません", field_146294_l / 2, gy + 20, 0x888888);

        search.func_146194_f();
        if (search.func_146179_b().isEmpty())
            func_73731_b(field_146289_q, "§8名前・ID・@MOD名で検索", barX() + 5, field_146295_m - 18, 0x777777);
        if (!status.isEmpty()) func_73732_a(field_146289_q, status, field_146294_l / 2, field_146295_m - 36, statusColor);
        super.func_73863_a(mouseX, mouseY, partial);

        if (hover >= 0) {
            Entry e = shown.get(hover);
            List<String> tip = new ArrayList<String>();
            tip.add(e.name);
            tip.add("§8" + e.id);
            tip.add("§9§o" + e.modName);
            tip.add(isRegistered(e) ? "§a現在のアイコン" : "§7クリックでこのアイコンにする");
            func_146283_a(tip, mouseX, mouseY);
        }
    }
}
