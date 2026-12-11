package com.github.ronyx2.omkamera;

import android.content.Context;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Language of the camera display. Everything in this app is written in German; for English and
 * Chinese every text is translated where it is drawn ({@link #t}), so the German code paths and
 * the diagnostics texts stay unchanged.
 *
 * The translation is looked up in this order: the whole text from the table
 * (assets/lang/en.tsv or assets/lang/zh.tsv), then the patterns for texts with numbers in the
 * middle ("re:" lines), then the longest German word inside a composed text ("nach 10 min" from
 * the pieces "nach " and " min "). The table is parsed once per language and kept in an
 * {@link Index}; texts that do not end up Chinese/English are collected for the debug page
 * (/api/i18n, see {@link #missing()}).
 */
public final class L {

    /** Menu entries of "Sprache / Language", index = value of the preference "lang" */
    public static final String[] CHOICES = {"wie Kamera", "Deutsch", "English", "中文"};

    /** Translation tables, index = language (0 = German, nothing is translated) */
    private static final String[] FILES = {null, "lang/en.tsv", "lang/zh.tsv"};

    /** Parsed tables per language, filled on first use (the camera CPU is slow, parsing is not free) */
    private static final Index[] INDEX = new Index[3];

    private static final Map<String, String> CACHE = new HashMap<String, String>();
    private static final Set<String> MISSING = new LinkedHashSet<String>();

    /**
     * German words that mark a text as untranslated, for the debug page only. Lower case and with
     * spaces, because they are searched in " " + text.toLowerCase() + " ".
     */
    private static final String[] GERMAN_WORDS = {" der ", " die ", " das ", " und ", " nicht ",
            " mit ", " ein ", " aus ", " bei ", " nach ", " vor ", " zeit", " bild", " einstellung",
            " wird ", " ist ", " für ", " auf ", " oder ", " uhr"};

    /** 0 = German (as camera), 1 = English, 2 = Chinese */
    private static int lang;

    private L() {
    }

    /** One parsed table: whole texts, patterns and the pieces of composed texts */
    private static final class Index {
        final Map<String, String> full = new HashMap<String, String>();
        final List<String[]> pieces = new ArrayList<String[]>();
        final List<Object[]> patterns = new ArrayList<Object[]>();
    }

    /** 0 = as camera, 1 = German, 2 = English, 3 = Chinese (see {@link #CHOICES}) */
    public static synchronized void init(Context ctx, int choice) {
        int l = 1;
        if (choice == 1) {
            l = 0;
        } else if (choice == 2) {
            l = 1;
        } else if (choice == 3) {
            l = 2;
        } else {
            // As camera: take the language the camera is set to
            String g = Locale.getDefault().getLanguage();
            if ("de".equals(g)) {
                l = 0;
            } else if ("zh".equals(g)) {
                l = 2;
            }
        }
        if (l != 0 && INDEX[l] == null) {
            load(ctx, l);
        }
        lang = l;
        CACHE.clear();
    }

    /** True if texts are translated (English or Chinese) */
    public static boolean english() {
        return lang != 0;
    }

    public static boolean chinese() {
        return lang == 2;
    }

    /** Display name of the language in use */
    public static String name() {
        return lang == 2 ? "中文" : lang == 1 ? "English" : "Deutsch";
    }

    private static void load(Context ctx, int l) {
        Index idx = new Index();
        try {
            BufferedReader r = new BufferedReader(new InputStreamReader(
                    ctx.getAssets().open(FILES[l]), "UTF-8"));
            String line;
            while ((line = r.readLine()) != null) {
                int tab = line.indexOf('\t');
                if (tab <= 0 || line.startsWith("#")) {
                    continue;
                }
                String de = unescape(line.substring(0, tab));
                String tr = unescape(line.substring(tab + 1));
                if (de.startsWith("re:")) {
                    idx.patterns.add(new Object[] {Pattern.compile(de.substring(3)), tr});
                    continue;
                }
                idx.full.put(de, tr);
                // Only words with three letters may be replaced inside a text, two-letter words
                // ("mm", "s") are too short to be found reliably
                int n = letters(de);
                if (n >= 3 || (n == 2 && n < de.length())) {
                    idx.pieces.add(new String[] {de, tr});
                }
            }
            r.close();
            // Longest word first, so "Einstellung" is replaced before "Einstell"
            Collections.sort(idx.pieces, new Comparator<String[]>() {
                @Override
                public int compare(String[] a, String[] b) {
                    return b[0].length() - a[0].length();
                }
            });
            INDEX[l] = idx;
        } catch (Exception e) {
            Log.error("lang", e);
        }
    }

    /** The table may hold "\s", "\t" and "\n" for the characters that would break the format */
    private static String unescape(String s) {
        return s.replace("\\s", " ").replace("\\t", "\t").replace("\\n", "\n");
    }

    private static int letters(String s) {
        int n = 0;
        for (int i = 0; i < s.length(); i++) {
            if (Character.isLetter(s.charAt(i))) {
                n++;
            }
        }
        return n;
    }

    /** The text in the display language */
    public static String t(String s) {
        Index idx = INDEX[lang];
        if (lang == 0 || idx == null || s == null || s.length() == 0) {
            return s;
        }
        synchronized (L.class) {
            String c = CACHE.get(s);
            if (c != null) {
                return c;
            }
            String r = translate(s, idx);
            if (CACHE.size() > 3000) {
                CACHE.clear();
            }
            CACHE.put(s, r);
            // Collect for the debug page: a text with a German word in it, or a text that looks
            // German even though something was replaced in it
            boolean untouched = r.equals(s) && !idx.full.containsKey(s) && hasLowerWord(s);
            if ((untouched || looksGerman(r)) && MISSING.size() < 2000) {
                MISSING.add(s);
            }
            return r;
        }
    }

    private static String translate(String s, Index idx) {
        String f = idx.full.get(s);
        if (f != null) {
            return f;
        }
        for (Object[] p : idx.patterns) {
            Matcher m = ((Pattern) p[0]).matcher(s);
            if (m.matches()) {
                return m.replaceFirst((String) p[1]);
            }
        }
        // Composed text: replace every German piece by a numbered marker and put the translation
        // in afterwards, so a translation is never searched again
        StringBuilder out = new StringBuilder(s);
        List<String> parts = new ArrayList<String>();
        for (String[] piece : idx.pieces) {
            String de = piece[0];
            int from = 0;
            while (true) {
                int at = out.indexOf(de, from);
                if (at < 0) {
                    break;
                }
                int end = at + de.length();
                if (!boundary(out, at, end, de)) {
                    from = at + 1;
                    continue;
                }
                String mark = "\u0001" + parts.size() + "\u0002";
                parts.add(piece[1]);
                out.replace(at, end, mark);
                from = at + mark.length();
            }
        }
        if (parts.isEmpty()) {
            return s;
        }
        String r = out.toString();
        for (int i = 0; i < parts.size(); i++) {
            r = r.replace("\u0001" + i + "\u0002", parts.get(i));
        }
        return r;
    }

    /** False if the piece would be cut out of a longer word ("Rot" in "Rotation") */
    private static boolean boundary(CharSequence s, int at, int end, String piece) {
        if (Character.isLetter(piece.charAt(0)) && at > 0 && isWordChar(s.charAt(at - 1))) {
            return false;
        }
        if (Character.isLetter(piece.charAt(piece.length() - 1)) && end < s.length()
                && isWordChar(s.charAt(end))) {
            return false;
        }
        return true;
    }

    private static boolean isWordChar(char c) {
        return Character.isLetterOrDigit(c);
    }

    /** True if the text holds a word of four letters with a lower case letter in it */
    private static boolean hasLowerWord(String s) {
        int run = 0;
        boolean lower = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (Character.isLetter(c)) {
                run++;
                lower |= Character.isLowerCase(c);
                if (run >= 4 && lower) {
                    return true;
                }
            } else {
                run = 0;
                lower = false;
            }
        }
        return false;
    }

    /** True if the text still looks German (umlaut or a German stop word) */
    private static boolean looksGerman(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if ("äöüÄÖÜß".indexOf(c) >= 0) {
                return true;
            }
        }
        String l = " " + s.toLowerCase(Locale.ROOT) + " ";
        for (String w : GERMAN_WORDS) {
            if (l.contains(w)) {
                return true;
            }
        }
        return false;
    }

    /** A text of several lines, each translated on its own */
    public static String lines(String s) {
        if (lang == 0 || s == null) {
            return s;
        }
        String[] ls = s.split("\n", -1);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ls.length; i++) {
            if (i > 0) {
                sb.append('\n');
            }
            sb.append(t(ls[i]));
        }
        return sb.toString();
    }

    /** Language and the texts that stayed untranslated, for the page /api/i18n */
    public static synchronized String missing() {
        StringBuilder sb = new StringBuilder();
        sb.append("Sprache: ").append(name()).append(lang == 0 ? " (keine Sammlung)\n" : "\n");
        sb.append(MISSING.size()).append(" Texte ohne Übersetzung\n\n");
        for (String s : MISSING) {
            sb.append(s.replace("\n", "\\n")).append(" \t→ ")
                    .append(CACHE.containsKey(s) ? CACHE.get(s).replace("\n", "\\n") : FnLayout.EMPTY)
                    .append('\n');
        }
        return sb.toString();
    }
}
