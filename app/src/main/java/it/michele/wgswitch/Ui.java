package it.michele.wgswitch;

import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;

/**
 * Design "Arancio UI" (artifact "UI per le mie app", direttive-ui.md): marca #fe4c10 o una delle cinque
 * alternative, grigi caldi, font di sistema, pulsanti e campi con raggio 10, schede con raggio 20,
 * spaziatura 4/8/12/16/24/32, testo sul pulsante pieno sempre da onSolid (mai bianco scritto a mano).
 */
final class Ui {

    /** Una marca ammessa (§1.1): rampa 50-600 e i tre ruoli ink, ink-strong e solid. */
    static final class Accent {
        final String id, name;
        final int base, inkLight, inkDark, strongLight, strongDark, solid, onSolid, t50, t100, t200, t400, t600;

        Accent(String id, String name, int base, int inkLight, int inkDark, int strongLight, int strongDark,
               int solid, int onSolid, int t50, int t100, int t200, int t400, int t600) {
            this.id = id;
            this.name = name;
            this.base = base;
            this.inkLight = inkLight;
            this.inkDark = inkDark;
            this.strongLight = strongLight;
            this.strongDark = strongDark;
            this.solid = solid;
            this.onSolid = onSolid;
            this.t50 = t50;
            this.t100 = t100;
            this.t200 = t200;
            this.t400 = t400;
            this.t600 = t600;
        }

        /** Codice esadecimale del 500, mostrato accanto al nome (il colore da solo non è un'informazione). */
        String hex() {
            return String.format(java.util.Locale.ROOT, "#%06x", base & 0xFFFFFF);
        }
    }

    static final String DEFAULT_ACCENT = "arancio";

    private static final int ON_DARK = 0xFF1A1512;

    static final Accent[] ACCENTS = {
            new Accent("arancio", "Arancio", 0xFFFE4C10, 0xFFD63A05, 0xFFFF7A4D, 0xFFB02D05, 0xFFFF7A4D,
                    0xFFD63A05, 0xFFFFFFFF, 0xFFFFF3EE, 0xFFFFE1D4, 0xFFFFC0A6, 0xFFFF7043, 0xFFDB3A06),
            new Accent("viola", "Viola", 0xFF6F00FF, 0xFF6F00FF, 0xFFA35CFF, 0xFF4800A6, 0xFFC08FFF,
                    0xFF6F00FF, 0xFFFFFFFF, 0xFFE8D6FF, 0xFFD7B8FF, 0xFFC08FFF, 0xFF8C33FF, 0xFF5B00D1),
            new Accent("rosso", "Rosso", 0xFFF80000, 0xFFCA0000, 0xFFFF5555, 0xFF9F0000, 0xFFFF8888,
                    0xFFCA0000, 0xFFFFFFFF, 0xFFFFCFCF, 0xFFFFB1B1, 0xFFFF8888, 0xFFFF2C2C, 0xFFCA0000),
            new Accent("giallo", "Giallo", 0xFFF5B800, 0xFF8A6700, 0xFFFFD452, 0xFF785A00, 0xFFFFD452,
                    0xFFF5B800, ON_DARK, 0xFFFFF2CC, 0xFFFFEBAE, 0xFFFFE185, 0xFFFFCA29, 0xFFC79600),
            new Accent("blu", "Blu", 0xFF3D8BFF, 0xFF005BE3, 0xFF99C2FF, 0xFF005BE3, 0xFFCCE0FF,
                    0xFF005BE3, 0xFFFFFFFF, 0xFFF0F6FF, 0xFFE0EDFF, 0xFFCCE0FF, 0xFF66A4FF, 0xFF0F70FF),
            new Accent("verde", "Verde", 0xFF1FC46E, 0xFF137743, 0xFF5AE59C, 0xFF137743, 0xFF86ECB7,
                    0xFF1FC46E, ON_DARK, 0xFFC4F6DC, 0xFFA9F1CC, 0xFF86ECB7, 0xFF37DF87, 0xFF199C58),
    };

    static Accent accent(String id) {
        for (Accent a : ACCENTS) if (a.id.equals(id)) return a;
        return ACCENTS[0];
    }

    static boolean isDark(Context c) {
        return (c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
    }

    /** Colore principale per le notifiche. */
    static int notificationColor(Context c) {
        Accent a = accent(new Prefs(c).accent());
        return isDark(c) ? a.inkDark : a.inkLight;
    }

    static int alpha(int color, float a) {
        return (Math.round(a * 255) << 24) | (color & 0x00FFFFFF);
    }

    // ---- Token ----

    final Context c;
    final boolean dark;
    final Accent a;
    final int bg, panel, raised, border, fieldBorder, text, text2, disabled;
    /** fill = pulsante pieno (brand-solid), onFill = testo sopra (on-solid), fg = brand-ink, soft = brand-ink-strong. */
    final int fill, onFill, fg, soft, deep, deepBorder;
    final int okFg, okBg, errFg, errBg, errBorder, dangerBg, warnFg, warnBg;
    final Typeface regular, medium, semibold, mono;

    Ui(Context c, String accentId) {
        this.c = c;
        dark = isDark(c);
        a = accent(accentId);
        // brand-solid e on-solid non cambiano tra chiaro e scuro (§9.1)
        fill = a.solid; onFill = a.onSolid;
        if (dark) {
            bg = 0xFF12100F; panel = 0xFF1A1614; raised = 0xFF221C19; border = 0xFF332B27;
            fieldBorder = 0xFF453A34; text = 0xFFF6F1EE; text2 = 0xFFB9ACA4; disabled = 0xFF8A7D76;
            fg = a.inkDark; soft = a.strongDark;
            deep = alpha(a.base, 0.14f); deepBorder = alpha(a.base, 0.28f);
            okFg = 0xFF4EC98A; okBg = alpha(0xFF4EC98A, 0.14f);
            errFg = 0xFFFF6B57; errBg = alpha(0xFFFF6B57, 0.14f); errBorder = alpha(0xFFFF6B57, 0.30f);
            dangerBg = alpha(0xFFFF6B57, 0.10f);
            warnFg = 0xFFE0A63A; warnBg = alpha(0xFFE0A63A, 0.14f);
        } else {
            bg = 0xFFFDFBFA; panel = 0xFFFFFFFF; raised = 0xFFF7F2EF; border = 0xFFE8DED8;
            fieldBorder = 0xFFD6C8C0; text = 0xFF1A1512; text2 = 0xFF5C5049; disabled = 0xFF8B7D75;
            fg = a.inkLight; soft = a.strongLight;
            deep = a.t50; deepBorder = a.t100;
            okFg = 0xFF1F7A4D; okBg = alpha(0xFF1F7A4D, 0.10f);
            errFg = 0xFFC02A1B; errBg = alpha(0xFFC02A1B, 0.08f); errBorder = alpha(0xFFC02A1B, 0.30f);
            dangerBg = alpha(0xFFC02A1B, 0.06f);
            warnFg = 0xFFA86A00; warnBg = alpha(0xFFA86A00, 0.10f);
        }
        // font di sistema (§12.8): niente font incorporati
        regular = Typeface.create("sans-serif", Typeface.NORMAL);
        medium = Typeface.create(Typeface.SANS_SERIF, 500, false);
        semibold = Typeface.create(Typeface.SANS_SERIF, 600, false);
        mono = Typeface.MONOSPACE;
    }

    int dp(float v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    /** Segno dell'app: gradiente di marca 400 → 600 (come .logo__mark del kit). */
    GradientDrawable mark(float radiusDp) {
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{a.t400, a.t600});
        d.setCornerRadius(dp(radiusDp));
        return d;
    }

    GradientDrawable rect(int fillColor, int strokeColor, float radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fillColor);
        if (strokeColor != 0) d.setStroke(Math.max(1, dp(1)), strokeColor);
        d.setCornerRadius(dp(radiusDp));
        return d;
    }

    private Drawable ripple(Drawable content, int fgColor) {
        // la maschera esplicita rende visibile l'effetto anche sui pulsanti senza fondo
        return new RippleDrawable(ColorStateList.valueOf(alpha(fgColor, 0.18f)), content, rect(0xFFFFFFFF, 0, 10));
    }

    Drawable icon(int res, int color, int sizeDp) {
        Drawable d = c.getDrawable(res).mutate();
        d.setTint(color);
        d.setBounds(0, 0, dp(sizeDp), dp(sizeDp));
        return d;
    }

    /** Spaziatura uniforme tra i figli di un LinearLayout. */
    private void gap(LinearLayout l, int gapDp, boolean vertical) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(0);
        if (vertical) d.setSize(0, dp(gapDp)); else d.setSize(dp(gapDp), 0);
        l.setDividerDrawable(d);
        l.setShowDividers(LinearLayout.SHOW_DIVIDER_MIDDLE);
    }

    // ---- Contenitori ----

    LinearLayout column(int gapDp) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        gap(l, gapDp, true);
        return l;
    }

    LinearLayout row(int gapDp) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        gap(l, gapDp, false);
        return l;
    }

    FlowLayout flow() {
        return new FlowLayout(c, dp(8), dp(8));
    }

    /** Scheda: superficie, bordo, raggio 20, con il titolo di sezione in maiuscoletto. */
    LinearLayout card(String title) {
        LinearLayout l = column(12);
        l.setBackground(rect(panel, border, 20));
        l.setPadding(dp(16), dp(16), dp(16), dp(16));
        if (title != null) l.addView(heading(title));
        return l;
    }

    // ---- Testo ----

    TextView text(String s, float sp, int color, Typeface tf) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        t.setTypeface(tf);
        t.setIncludeFontPadding(false);
        t.setLineSpacing(0, 1.4f);
        return t;
    }

    TextView title(String s) {
        TextView t = text(s, 24, text, semibold);
        t.setLetterSpacing(-0.02f);
        return t;
    }

    TextView heading(String s) {
        TextView t = text(s.toUpperCase(java.util.Locale.ITALIAN), 12, text2, semibold);
        t.setLetterSpacing(0.06f);
        t.setAccessibilityHeading(true);
        return t;
    }

    TextView body(String s) {
        return text(s, 16, text, regular);
    }

    TextView hint(String s) {
        TextView t = text(s, 14, text2, regular);
        t.setLineSpacing(0, 1.5f);
        return t;
    }

    TextView label(String s) {
        return text(s, 13, text2, semibold);
    }

    /** Etichetta a pillola (stati: ok teal, errore rosa, avviso ambra; categoria: colore principale). */
    TextView chip(String s, int fgColor, int bgColor) {
        TextView t = text(s, 12, fgColor, medium);
        t.setLineSpacing(0, 1f);
        t.setPadding(dp(10), dp(4), dp(10), dp(4));
        t.setGravity(Gravity.CENTER);
        t.setBackground(rect(bgColor, 0, 999));
        return t;
    }

    void styleChip(TextView t, String s, int fgColor, int bgColor) {
        t.setText(s);
        t.setTextColor(fgColor);
        t.setBackground(rect(bgColor, 0, 999));
    }

    ImageView image(int res, int color, int sizeDp) {
        ImageView v = new ImageView(c);
        v.setImageDrawable(icon(res, color, sizeDp));
        v.setLayoutParams(new LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp)));
        return v;
    }

    // ---- Pulsanti ----

    static final int PRIMARY = 0, SECONDARY = 1, GHOST = 2, DANGER = 3, TONAL = 4;

    TextView button(int kind, String label, int iconRes, View.OnClickListener onClick) {
        int fgColor, bgColor, strokeColor;
        switch (kind) {
            case PRIMARY: fgColor = onFill; bgColor = fill; strokeColor = 0; break;
            case GHOST: fgColor = fg; bgColor = 0; strokeColor = 0; break;
            case DANGER: fgColor = 0xFFFFFFFF; bgColor = 0xFFC02A1B; strokeColor = 0; break; // --err pieno, testo bianco
            case TONAL: fgColor = fg; bgColor = deep; strokeColor = deepBorder; break;
            default: fgColor = text; bgColor = panel; strokeColor = fieldBorder; break;
        }
        TextView b = text(label, 15, fgColor, semibold);
        b.setLineSpacing(0, 1.2f);
        b.setGravity(Gravity.CENTER);
        b.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        b.setMinHeight(dp(48));
        b.setPadding(dp(iconRes != 0 ? 16 : 20), dp(10), dp(20), dp(10));
        b.setBackground(ripple(rect(bgColor, strokeColor, 10), fgColor));
        if (iconRes != 0) {
            b.setCompoundDrawablesRelative(icon(iconRes, fgColor, 18), null, null, null);
            b.setCompoundDrawablePadding(dp(8));
        }
        b.setClickable(true);
        b.setFocusable(true);
        b.setOnClickListener(onClick);
        b.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, android.view.accessibility.AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName("android.widget.Button");
            }
        });
        return b;
    }

    /** Pulsante di scelta del colore principale: quadratino colore + nome, anello quando selezionato. */
    TextView swatch(final Accent opt, boolean selected, View.OnClickListener onClick) {
        int main = opt.base;
        TextView b = text(opt.name, 14, text, medium);
        b.setLineSpacing(0, 1.2f);
        b.setGravity(Gravity.CENTER);
        b.setMinHeight(dp(48));
        b.setPadding(dp(12), 0, dp(16), 0);
        b.setBackground(ripple(rect(selected ? alpha(main, 0.12f) : panel,
                selected ? (dark ? opt.inkDark : opt.inkLight) : border, 10), text));
        GradientDrawable sw = rect(main, 0, 999);
        sw.setSize(dp(22), dp(22));
        sw.setBounds(0, 0, dp(22), dp(22));
        b.setCompoundDrawablesRelative(sw, null, null, null);
        b.setCompoundDrawablePadding(dp(10));
        b.setClickable(true);
        b.setFocusable(true);
        b.setSelected(selected);
        b.setContentDescription("Colore " + opt.name + " " + opt.hex() + (selected ? ", selezionato" : ""));
        b.setOnClickListener(onClick);
        return b;
    }

    // ---- Controlli ----

    /** Interruttore 44×26 del kit: binario brand-ink quando acceso, line-strong quando spento, pallino bianco. */
    Switch toggle(String label, boolean checked, CompoundButton.OnCheckedChangeListener l) {
        Switch s = new Switch(c);
        s.setText(label);
        s.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        s.setTextColor(text);
        s.setTypeface(regular);
        s.setMinHeight(dp(48));
        s.setSwitchPadding(dp(16));

        StateListDrawable thumb = new StateListDrawable();
        thumb.addState(new int[]{android.R.attr.state_checked}, knob(0xFFFFFFFF));
        thumb.addState(new int[]{}, knob(0xFFFFFFFF));
        StateListDrawable track = new StateListDrawable();
        track.addState(new int[]{android.R.attr.state_checked}, pill(fg, 0));
        track.addState(new int[]{}, pill(fieldBorder, 0));
        s.setThumbDrawable(thumb);
        s.setTrackDrawable(track);
        s.setThumbTintList(null);
        s.setTrackTintList(null);
        s.setSwitchMinWidth(dp(44));
        s.setShowText(false);
        s.setChecked(checked);
        s.setOnCheckedChangeListener(l);
        return s;
    }

    private Drawable knob(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        d.setColor(color);
        d.setSize(dp(20), dp(20));
        return new InsetDrawable(d, dp(3));
    }

    private Drawable pill(int color, int stroke) {
        GradientDrawable d = rect(color, stroke, 13);
        d.setSize(dp(44), dp(26));
        return d;
    }

    CheckBox check(String label, boolean checked, CompoundButton.OnCheckedChangeListener l) {
        CheckBox cb = new CheckBox(c);
        cb.setText(label);
        cb.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        cb.setTextColor(text);
        cb.setTypeface(regular);
        cb.setMinHeight(dp(48));
        cb.setButtonTintList(new ColorStateList(
                new int[][]{{android.R.attr.state_checked}, {}}, new int[]{fg, text2}));
        cb.setChecked(checked);
        cb.setOnCheckedChangeListener(l);
        return cb;
    }

    /** Campo: superficie, bordo line-strong, raggio 10, testo 16; a fuoco bordo di marca e alone di 3 dp al 18%. */
    EditText field(String value, String hintText) {
        EditText e = new EditText(c);
        e.setText(value);
        e.setHint(hintText);
        e.setSingleLine();
        e.setEllipsize(TextUtils.TruncateAt.END);
        e.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        e.setTextColor(text);
        e.setHintTextColor(disabled);
        e.setTypeface(regular);
        e.setHighlightColor(alpha(fill, 0.30f));
        GradientDrawable cursor = new GradientDrawable();
        cursor.setColor(fill);
        cursor.setSize(dp(2), 0);
        e.setTextCursorDrawable(cursor);
        int ring = dp(3);
        int fieldBg = panel;
        StateListDrawable d = new StateListDrawable();
        LayerDrawable focused = new LayerDrawable(new Drawable[]{
                rect(alpha(a.base, 0.18f), 0, 13), new InsetDrawable(rect(fieldBg, a.base, 10), ring)});
        d.addState(new int[]{android.R.attr.state_focused}, focused);
        d.addState(new int[]{}, new InsetDrawable(rect(fieldBg, fieldBorder, 10), ring));
        e.setBackground(d);
        e.setPadding(dp(14) + ring, ring, dp(14) + ring, ring);
        e.setMinHeight(dp(48) + 2 * ring);
        return e;
    }

    /** Campo con etichetta sopra e testo d'aiuto opzionale sotto. */
    LinearLayout labeled(String labelText, View field, String help) {
        LinearLayout l = column(6);
        l.addView(label(labelText));
        l.addView(field, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        if (help != null) l.addView(hint(help));
        return l;
    }

    /** Avviso evidenziato (icona di attenzione nel colore principale). */
    LinearLayout callout(String titleText, String bodyText) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setBackground(rect(deep, deepBorder, 14));
        l.setPadding(dp(16), dp(14), dp(16), dp(14));
        ImageView ic = image(R.drawable.ic_alert, fg, 20);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(20), dp(20));
        lp.setMarginEnd(dp(12));
        lp.topMargin = dp(1);
        l.addView(ic, lp);
        LinearLayout txt = column(2);
        txt.addView(text(titleText, 16, text, semibold));
        if (bodyText != null) txt.addView(hint(bodyText));
        l.addView(txt, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        return l;
    }
}
