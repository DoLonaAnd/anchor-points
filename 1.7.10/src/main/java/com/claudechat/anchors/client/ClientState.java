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

    public static String iconOf(Anchor a) { return a.icon == null || a.icon.isEmpty() ? defaultIcon(a.dim) : a.icon; }
}
