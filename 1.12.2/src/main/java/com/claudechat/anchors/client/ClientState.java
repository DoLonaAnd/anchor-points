package com.claudechat.anchors.client;

import java.util.ArrayList;
import java.util.List;
import com.claudechat.anchors.Anchor;

/** What the client currently knows from the server. */
public final class ClientState {
    private ClientState() {}
    public static volatile boolean helloSent = false;
    public static volatile boolean received = false;
    public static boolean canTeleport = false, isOp = false;
    public static String myUuid = "";
    public static List<Anchor> anchors = new ArrayList<Anchor>();
    public static String lastText = "";
    public static long lastTextTime = 0;

    public static void reset() { helloSent = false; received = false; canTeleport = false; isOp = false; myUuid = ""; anchors = new ArrayList<Anchor>(); lastText = ""; }

    public static void applyList(String data) {
        List<Anchor> list = new ArrayList<Anchor>();
        String[] lines = data.split("\n");
        if (lines.length > 0) {
            List<String> h = Anchor_split(lines[0]);
            canTeleport = h.size() > 0 && "1".equals(h.get(0));
            isOp = h.size() > 1 && "1".equals(h.get(1));
            myUuid = h.size() > 2 ? h.get(2) : "";
        }
        for (int i = 1; i < lines.length; i++) {
            if (lines[i].isEmpty()) continue;
            Anchor a = Anchor.fromLine(lines[i]);
            if (a != null) list.add(a);
        }
        anchors = list;
        received = true;
    }

    private static List<String> Anchor_split(String s) {
        List<String> out = new ArrayList<String>();
        for (String p : s.split("\t", -1)) out.add(p);
        return out;
    }

    public static String dimName(int d) {
        switch (d) {
            case 0: return "オーバーワールド";
            case -1: return "ネザー";
            case 1: return "ジ・エンド";
            default: return "DIM " + d;
        }
    }

    public static String defaultIcon(int d) {
        switch (d) {
            case 0: return "minecraft:grass";
            case -1: return "minecraft:netherrack";
            case 1: return "minecraft:end_stone";
            default: return "minecraft:obsidian";
        }
    }

    // ---- favorites and pins: personal, saved on this computer (config/anchorpoints_marks.txt)
    private static java.util.Set<String> favs, pins;

    private static java.io.File marksFile() {
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.func_71410_x();
        return new java.io.File(new java.io.File(mc.field_71412_D, "config"), "anchorpoints_marks.txt");
    }

    private static void loadMarks() {
        if (favs != null) return;
        favs = new java.util.HashSet<String>(); pins = new java.util.HashSet<String>();
        try {
            java.io.File f = marksFile();
            if (!f.exists()) return;
            for (String line : java.nio.file.Files.readAllLines(f.toPath(), java.nio.charset.StandardCharsets.UTF_8)) {
                line = line.trim();
                if (line.startsWith("F ")) favs.add(line.substring(2).trim());
                else if (line.startsWith("P ")) pins.add(line.substring(2).trim());
            }
        } catch (Exception ignored) {}
    }

    private static void saveMarks() {
        try {
            java.io.File f = marksFile();
            f.getParentFile().mkdirs();
            StringBuilder b = new StringBuilder("# Anchor Points: favorites (F) and pins (P) by anchor id\n");
            for (String id : favs) b.append("F ").append(id).append('\n');
            for (String id : pins) b.append("P ").append(id).append('\n');
            java.nio.file.Files.write(f.toPath(), b.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
        } catch (Exception ignored) {}
    }

    public static boolean isFav(Anchor a) { loadMarks(); return favs.contains(a.id); }
    public static boolean isPinned(Anchor a) { loadMarks(); return pins.contains(a.id); }
    public static void toggleFav(Anchor a) { loadMarks(); if (!favs.remove(a.id)) favs.add(a.id); saveMarks(); }
    public static void togglePin(Anchor a) { loadMarks(); if (!pins.remove(a.id)) pins.add(a.id); saveMarks(); }

    public static String iconOf(Anchor a) { return a.icon == null || a.icon.isEmpty() ? defaultIcon(a.dim) : a.icon; }
}
