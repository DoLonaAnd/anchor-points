package com.claudechat.anchors;

import java.util.ArrayList;
import java.util.List;

/** A saved position. Serialized as one tab-separated line. */
public class Anchor {
    public String id = "", owner = "", ownerName = "", name = "", icon = "";
    public boolean shared;
    public int dim;
    public double x, y, z;
    public long created;
    /** Client-side only: may the viewing player edit/delete it? */
    public boolean editable;

    static String esc(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\t", "\\t").replace("\n", "\\n");
    }
    static String unesc(String s) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                char n = s.charAt(++i);
                b.append(n == 't' ? '\t' : n == 'n' ? '\n' : n);
            } else b.append(c);
        }
        return b.toString();
    }
    /** Splits on tabs that are not escaped. */
    static List<String> split(String line) {
        List<String> out = new ArrayList<String>();
        StringBuilder cur = new StringBuilder();
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '\\' && i + 1 < line.length()) { cur.append(c).append(line.charAt(++i)); }
            else if (c == '\t') { out.add(unesc(cur.toString())); cur.setLength(0); }
            else cur.append(c);
        }
        out.add(unesc(cur.toString()));
        return out;
    }

    public String toLine() {
        return esc(id) + "\t" + esc(owner) + "\t" + esc(ownerName) + "\t" + (shared ? 1 : 0) + "\t" + esc(name) + "\t"
                + dim + "\t" + x + "\t" + y + "\t" + z + "\t" + esc(icon) + "\t" + created + "\t" + (editable ? 1 : 0);
    }

    public static Anchor fromLine(String line) {
        List<String> f = split(line);
        if (f.size() < 11) return null;
        try {
            Anchor a = new Anchor();
            a.id = f.get(0); a.owner = f.get(1); a.ownerName = f.get(2); a.shared = "1".equals(f.get(3)); a.name = f.get(4);
            a.dim = Integer.parseInt(f.get(5)); a.x = Double.parseDouble(f.get(6)); a.y = Double.parseDouble(f.get(7)); a.z = Double.parseDouble(f.get(8));
            a.icon = f.get(9); a.created = Long.parseLong(f.get(10));
            a.editable = f.size() > 11 && "1".equals(f.get(11));
            return a;
        } catch (RuntimeException e) { return null; }
    }

    public Anchor copy() { Anchor a = fromLine(toLine()); return a == null ? new Anchor() : a; }
}
