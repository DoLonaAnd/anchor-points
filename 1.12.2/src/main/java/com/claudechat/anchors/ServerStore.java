package com.claudechat.anchors;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.PlayerList;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.DimensionManager;

/** Server-side storage and rules. Runs on the server thread only. */
public final class ServerStore {
    private ServerStore() {}

    private static final Map<String, Anchor> anchors = new LinkedHashMap<String, Anchor>();
    /** Players who announced that they have the mod (only they ever receive packets). */
    private static final Set<UUID> modPlayers = new HashSet<UUID>();
    private static File file = null;
    private static boolean loaded = false;

    public static synchronized void reset() { anchors.clear(); modPlayers.clear(); file = null; loaded = false; }

    private static void ensureLoaded() {
        if (loaded) return;
        loaded = true;
        anchors.clear();
        try {
            File root = DimensionManager.getCurrentSaveRootDirectory();
            if (root == null) return;
            file = new File(root, "anchorpoints.txt");
            if (!file.exists()) return;
            BufferedReader r = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8));
            try {
                String line;
                while ((line = r.readLine()) != null) {
                    if (line.trim().isEmpty() || line.startsWith("#")) continue;
                    Anchor a = Anchor.fromLine(line);
                    if (a != null && !a.id.isEmpty()) { a.editable = false; anchors.put(a.id, a); }
                }
            } finally { r.close(); }
        } catch (IOException e) { System.out.println("[AnchorPoints] failed to load: " + e); }
    }

    private static void save() {
        if (file == null) return;
        try {
            File tmp = new File(file.getPath() + ".tmp");
            Writer w = new OutputStreamWriter(new FileOutputStream(tmp), StandardCharsets.UTF_8);
            try {
                w.write("# Anchor Points data (id owner ownerName shared name dim x y z icon created)\n");
                for (Anchor a : anchors.values()) { Anchor c = a.copy(); c.editable = false; w.write(c.toLine()); w.write("\n"); }
            } finally { w.close(); }
            if (file.exists() && !file.delete()) System.out.println("[AnchorPoints] could not replace " + file);
            if (!tmp.renameTo(file)) System.out.println("[AnchorPoints] could not save " + file);
        } catch (IOException e) { System.out.println("[AnchorPoints] failed to save: " + e); }
    }

    static boolean isOp(EntityPlayerMP p) { try { return p.func_70003_b(2, "tp"); } catch (Throwable t) { return false; } }
    static boolean canTeleport(EntityPlayerMP p) {
        try { if (p.field_71075_bZ != null && p.field_71075_bZ.field_75098_d) return true; } catch (Throwable ignored) {}
        return isOp(p);
    }
    static String uuid(EntityPlayerMP p) { return String.valueOf(p.func_110124_au()); }

    static boolean visible(Anchor a, EntityPlayerMP p) { return a.shared || a.owner.equals(uuid(p)); }
    static boolean editable(Anchor a, EntityPlayerMP p) { return a.owner.equals(uuid(p)) || (a.shared && isOp(p)); }

    private static void tell(EntityPlayerMP p, String text) { AnchorMod.net.sendTo(new Msg(Msg.TEXT, text), p); }

    private static void sendList(EntityPlayerMP p) {
        StringBuilder sb = new StringBuilder();
        sb.append(canTeleport(p) ? 1 : 0).append('\t').append(isOp(p) ? 1 : 0).append('\t').append(uuid(p)).append('\n');
        for (Anchor a : anchors.values()) {
            if (!visible(a, p)) continue;
            Anchor c = a.copy(); c.editable = editable(a, p);
            sb.append(c.toLine()).append('\n');
        }
        AnchorMod.net.sendTo(new Msg(Msg.LIST, sb.toString()), p);
    }

    private static void broadcast(MinecraftServer server) {
        PlayerList list = server.func_184103_al();
        for (Iterator<UUID> it = modPlayers.iterator(); it.hasNext(); ) {
            EntityPlayerMP p = list == null ? null : list.func_177451_a(it.next());
            if (p == null) { it.remove(); continue; }
            sendList(p);
        }
    }

    public static synchronized void handle(MinecraftServer server, EntityPlayerMP p, Msg m) {
        ensureLoaded();
        List<String> f = Anchor.split(m.data);
        switch (m.op) {
            case Msg.HELLO:
                modPlayers.add(p.func_110124_au());
                sendList(p);
                return;
            case Msg.ADD: { // name, icon, shared
                if (!modPlayers.contains(p.func_110124_au())) modPlayers.add(p.func_110124_au());
                Anchor a = new Anchor();
                a.id = UUID.randomUUID().toString();
                a.owner = uuid(p); a.ownerName = p.func_70005_c_();
                a.name = clean(f.size() > 0 ? f.get(0) : "", "アンカー");
                a.icon = f.size() > 1 ? f.get(1).trim() : "";
                a.shared = f.size() > 2 && "1".equals(f.get(2));
                a.dim = p.field_71093_bK;
                a.x = Math.floor(p.field_70165_t) + 0.5; a.y = Math.floor(p.field_70163_u); a.z = Math.floor(p.field_70161_v) + 0.5;
                a.created = System.currentTimeMillis();
                anchors.put(a.id, a);
                save();
                tell(p, "「" + a.name + "」を登録しました");
                broadcast(server);
                return;
            }
            case Msg.EDIT: { // id, name, icon, shared
                Anchor a = f.size() > 0 ? anchors.get(f.get(0)) : null;
                if (a == null || !visible(a, p)) { tell(p, "アンカーが見つかりません"); return; }
                if (!editable(a, p)) { tell(p, "このアンカーは作成者かOPしか編集できません"); return; }
                if (f.size() > 1) a.name = clean(f.get(1), a.name);
                if (f.size() > 2) a.icon = f.get(2).trim();
                if (f.size() > 3) a.shared = "1".equals(f.get(3));
                boolean moved = f.size() > 4 && "1".equals(f.get(4));
                if (moved) {
                    a.dim = p.field_71093_bK;
                    a.x = Math.floor(p.field_70165_t) + 0.5; a.y = Math.floor(p.field_70163_u); a.z = Math.floor(p.field_70161_v) + 0.5;
                }
                save();
                tell(p, "「" + a.name + "」を" + (moved ? "現在地に移して" : "") + "更新しました");
                broadcast(server);
                return;
            }
            case Msg.DELETE: {
                Anchor a = f.size() > 0 ? anchors.get(f.get(0)) : null;
                if (a == null || !visible(a, p)) { tell(p, "アンカーが見つかりません"); return; }
                if (!editable(a, p)) { tell(p, "このアンカーは作成者かOPしか削除できません"); return; }
                anchors.remove(a.id);
                save();
                tell(p, "「" + a.name + "」を削除しました");
                broadcast(server);
                return;
            }
            case Msg.TELEPORT: {
                Anchor a = f.size() > 0 ? anchors.get(f.get(0)) : null;
                if (a == null || !visible(a, p)) { tell(p, "アンカーが見つかりません"); return; }
                if (!canTeleport(p)) { tell(p, "テレポートにはOP権限かクリエイティブモードが必要です"); return; }
                if (p.field_71093_bK != a.dim) {
                    if (!DimensionManager.isDimensionRegistered(a.dim)) { tell(p, "移動先のディメンションが存在しません"); return; }
                    WorldServer target = server.func_71218_a(a.dim);
                    if (target == null) { tell(p, "移動先のディメンションを読み込めません"); return; }
                    server.func_184103_al().transferPlayerToDimension(p, a.dim, new AnchorTeleporter(target, a.x, a.y, a.z));
                }
                p.func_70634_a(a.x, a.y, a.z);
                tell(p, "「" + a.name + "」へテレポートしました");
                return;
            }
            default:
        }
    }

    private static String clean(String s, String fallback) {
        s = s == null ? "" : s.replace('\t', ' ').replace('\n', ' ').trim();
        if (s.length() > 48) s = s.substring(0, 48);
        return s.isEmpty() ? fallback : s;
    }

    /** For chat-less feedback paths (unused but kept for future commands). */
    static void chat(EntityPlayerMP p, String s) { p.func_145747_a(new TextComponentString(s)); }
}
