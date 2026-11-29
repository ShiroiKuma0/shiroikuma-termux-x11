package com.termux.x11.shiroikuma;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.termux.x11.R;

/**
 * shiroikuma-termux-x11: the colour roles of the app — the one role table. Every item the app
 * draws has a role of its own here; the two primaries and the colours that carry a meaning are
 * written once, below, and nowhere else. No layout, drawable or style carries a colour: upstream's
 * views are repainted from these roles at run time ({@link ShiroikumaSkin}), ours are drawn in code.
 *
 * <p>Everything lives in the {@code shiroikuma_ui} SharedPreferences file, which the Export /
 * Import "settings" category carries. An absent key means "default" — resetting a role removes its
 * key. {@link #generation} moves on every change, so a painter knows when to paint again.
 */
public final class ShiroikumaTheme {

    public static final String PREFS = "shiroikuma_ui";

    // ---- the two primaries, and the colours that carry a meaning: written once ------------------
    public static final int BLACK = 0xFF000000;
    public static final int YELLOW = 0xFFFFFF00;
    public static final int YELLOW_DIM = 0xFFC8C800;   // dim gold: notes
    public static final int YELLOW_DARK = 0xFFB3B300;  // dividers: 70 % of the way from black to yellow
    public static final int YELLOW_OFF = 0xFF8C8C00;   // a switch that is off
    public static final int WHITE = 0xFFFFFFFF;        // seed of the colour picker only
    public static final int WARN = 0xFFFF5252;
    public static final int GREEN = 0xFF00A550;
    public static final int LIGHT_BLUE = 0xFF00B0FF;
    public static final int HEAVY_BLUE = 0xFF0066FF;
    public static final int ORANGE = 0xFFFF8000;
    public static final int RED = 0xFFFF0000;
    public static final int ROSE = 0xFFFF3D7F;

    // ---- section ids of the page (default order; see ShiroikumaUiFragment.SECTIONS) -------------
    public static final String S_SCREEN = "screen";
    public static final String S_BUTTONS = "buttons";
    public static final String S_PREFS = "prefs";
    public static final String S_DIALOGS = "dialogs";
    public static final String S_SWITCHES = "switches";
    public static final String S_KEYS = "keys";
    public static final String S_TOASTS = "toasts";
    public static final String S_BARS = "bars";
    public static final String S_PAGE = "page";

    // ---- the not-connected screen -----------------------------------------------------------------
    public static final String SCREEN_BG = "screen_bg";
    public static final String SCREEN_TEXT = "screen_text";
    public static final String SCREEN_LOGO = "screen_logo";
    public static final String SCREEN_BUTTON_FRAME = "screen_button_frame";
    public static final String SCREEN_BUTTON_ICON = "screen_button_icon";
    public static final String STALL_BG = "stall_bg";
    public static final String STALL_FRAME = "stall_frame";
    public static final String STALL_TEXT = "stall_text";
    // ---- buttons (pills outside dialogs) ----------------------------------------------------------
    public static final String PILL_FRAME = "pill_frame";
    public static final String PILL_TEXT = "pill_text";
    public static final String MENU_DELETE = "menu_delete";
    // ---- upstream's Preferences screen ------------------------------------------------------------
    public static final String PREFS_BG = "prefs_bg";
    public static final String PREFS_LABEL = "prefs_label";
    public static final String PREFS_NOTE = "prefs_note";
    public static final String PREFS_WARNING = "prefs_warning";
    public static final String PREFS_DIVIDER = "prefs_divider";
    // ---- dialogs -----------------------------------------------------------------------------------
    public static final String DIALOG_BG = "dialog_bg";
    public static final String DIALOG_BORDER_COLOR = "dialog_border_color";
    public static final String DIALOG_TITLE = "dialog_title";
    public static final String DIALOG_TEXT = "dialog_text";
    public static final String DIALOG_BUTTON = "dialog_button";
    public static final String DIALOG_BUTTON_TEXT = "dialog_button_text";
    public static final String DIALOG_FIELD_TEXT = "dialog_field_text";
    public static final String DIALOG_FIELD_LINE = "dialog_field_line";
    public static final String DIALOG_ROW_FRAME = "dialog_row_frame";
    // ---- switches, marks, sliders -----------------------------------------------------------------
    public static final String SWITCH_ON = "switch_on";
    public static final String SWITCH_OFF = "switch_off";
    public static final String CHECK_ON = "check_on";
    public static final String CHECK_OFF = "check_off";
    public static final String SLIDER = "slider";
    public static final String SLIDER_TRACK = "slider_track";
    // ---- extra keys and the controls drawn over the X picture ------------------------------------
    public static final String EXTRAKEYS_BG = "extrakeys_bg";
    public static final String EXTRAKEYS_TEXT = "extrakeys_text";
    public static final String EXTRAKEYS_ACTIVE_TEXT = "extrakeys_active_text";
    public static final String EXTRAKEYS_ACTIVE_BG = "extrakeys_active_bg";
    public static final String INPUT_TEXT = "input_text";
    public static final String INPUT_LINE = "input_line";
    public static final String MOUSE_BG = "mouse_bg";
    public static final String MOUSE_TEXT = "mouse_text";
    // ---- toasts ------------------------------------------------------------------------------------
    public static final String TOAST_BG = "toast_bg";
    public static final String TOAST_FRAME = "toast_frame";
    public static final String TOAST_TEXT = "toast_text";
    // ---- bars --------------------------------------------------------------------------------------
    public static final String TOOLBAR_BG = "toolbar_bg";
    public static final String TOOLBAR_TEXT = "toolbar_text";
    public static final String TOOLBAR_ICON = "toolbar_icon";
    public static final String STATUSBAR_BG = "statusbar_bg";
    public static final String NAVBAR_BG = "navbar_bg";
    // ---- the UI page itself ------------------------------------------------------------------------
    public static final String PAGE_BG = "page_bg";
    public static final String PAGE_HEADING = "page_heading";
    public static final String PAGE_LABEL = "page_label";
    public static final String PAGE_NOTE = "page_note";
    public static final String PAGE_VALUE = "page_value";
    public static final String PAGE_DIVIDER = "page_divider";
    public static final String PAGE_WARNING = "page_warning";
    public static final String PAGE_ICON = "page_icon";
    public static final String CHIP_FRAME = "chip_frame";
    public static final String CHIP_TEXT = "chip_text";
    public static final String SWATCH_FRAME = "swatch_frame";
    // row icons: the colour says what the row does
    public static final String MENU_ICON_CONNECT = "menu_icon_connect";
    public static final String MENU_ICON_SHARE = "menu_icon_share";
    public static final String MENU_ICON_CONTACT = "menu_icon_contact";
    public static final String MENU_ICON_BLOCK = "menu_icon_block";
    // the seven section-icon colours: what kind of thing a section is
    public static final String SECTION_BASE = "section_base";
    public static final String SECTION_CONTROLS = "section_controls";
    public static final String SECTION_WORDS = "section_words";
    public static final String SECTION_FRAME = "section_frame";
    public static final String SECTION_REACH = "section_reach";
    public static final String SECTION_WARNING = "section_warning";
    public static final String SECTION_FLASH = "section_flash";

    // ---- not colours: the page's arrangement, the app language, the picker's memory -------------
    public static final String APP_LANGUAGE = "app_language";
    public static final String SECTION_ORDER = "ui_section_order";
    public static final String SECTIONS_OPEN = "ui_sections_open";
    public static final String RECENT_COLORS = "recent_colors";

    /** One colour role: its key, the section of the page it is set in, an optional group, its label. */
    public static final class Role {
        public final String key;
        public final String section;
        /** String resource of the sub-heading the role stands under, or 0. */
        public final int group;
        public final int label;

        Role(String key, String section, int group, int label) {
            this.key = key;
            this.section = section;
            this.group = group;
            this.label = label;
        }
    }

    /** Every colour role, in the order the page shows them. */
    public static final Role[] ROLES = {
        new Role(SCREEN_BG, S_SCREEN, 0, R.string.shiroikuma_role_screen_bg),
        new Role(SCREEN_TEXT, S_SCREEN, 0, R.string.shiroikuma_role_screen_text),
        new Role(SCREEN_LOGO, S_SCREEN, 0, R.string.shiroikuma_role_screen_logo),
        new Role(SCREEN_BUTTON_FRAME, S_SCREEN, 0, R.string.shiroikuma_role_screen_button_frame),
        new Role(SCREEN_BUTTON_ICON, S_SCREEN, 0, R.string.shiroikuma_role_screen_button_icon),
        new Role(STALL_BG, S_SCREEN, R.string.shiroikuma_group_stall, R.string.shiroikuma_role_stall_bg),
        new Role(STALL_FRAME, S_SCREEN, R.string.shiroikuma_group_stall, R.string.shiroikuma_role_stall_frame),
        new Role(STALL_TEXT, S_SCREEN, R.string.shiroikuma_group_stall, R.string.shiroikuma_role_stall_text),

        new Role(PILL_FRAME, S_BUTTONS, 0, R.string.shiroikuma_role_pill_frame),
        new Role(PILL_TEXT, S_BUTTONS, 0, R.string.shiroikuma_role_pill_text),
        new Role(MENU_DELETE, S_BUTTONS, 0, R.string.shiroikuma_role_delete),

        new Role(PREFS_BG, S_PREFS, 0, R.string.shiroikuma_role_prefs_bg),
        new Role(PREFS_LABEL, S_PREFS, 0, R.string.shiroikuma_role_prefs_label),
        new Role(PREFS_NOTE, S_PREFS, 0, R.string.shiroikuma_role_prefs_note),
        new Role(PREFS_WARNING, S_PREFS, 0, R.string.shiroikuma_role_prefs_warning),
        new Role(PREFS_DIVIDER, S_PREFS, 0, R.string.shiroikuma_role_prefs_divider),

        new Role(DIALOG_BG, S_DIALOGS, 0, R.string.shiroikuma_role_dialog_bg),
        new Role(DIALOG_BORDER_COLOR, S_DIALOGS, 0, R.string.shiroikuma_role_dialog_frame),
        new Role(DIALOG_TITLE, S_DIALOGS, 0, R.string.shiroikuma_role_dialog_title),
        new Role(DIALOG_TEXT, S_DIALOGS, 0, R.string.shiroikuma_role_dialog_text),
        new Role(DIALOG_BUTTON, S_DIALOGS, 0, R.string.shiroikuma_role_dialog_button),
        new Role(DIALOG_BUTTON_TEXT, S_DIALOGS, 0, R.string.shiroikuma_role_dialog_button_text),
        new Role(DIALOG_FIELD_TEXT, S_DIALOGS, 0, R.string.shiroikuma_role_dialog_field_text),
        new Role(DIALOG_FIELD_LINE, S_DIALOGS, 0, R.string.shiroikuma_role_dialog_field_line),
        new Role(DIALOG_ROW_FRAME, S_DIALOGS, 0, R.string.shiroikuma_role_dialog_row_frame),

        new Role(SWITCH_ON, S_SWITCHES, 0, R.string.shiroikuma_role_switch_on),
        new Role(SWITCH_OFF, S_SWITCHES, 0, R.string.shiroikuma_role_switch_off),
        new Role(CHECK_ON, S_SWITCHES, R.string.shiroikuma_group_marks, R.string.shiroikuma_role_check_on),
        new Role(CHECK_OFF, S_SWITCHES, R.string.shiroikuma_group_marks, R.string.shiroikuma_role_check_off),
        new Role(SLIDER, S_SWITCHES, R.string.shiroikuma_group_sliders, R.string.shiroikuma_role_slider),
        new Role(SLIDER_TRACK, S_SWITCHES, R.string.shiroikuma_group_sliders, R.string.shiroikuma_role_slider_track),

        new Role(EXTRAKEYS_BG, S_KEYS, 0, R.string.shiroikuma_role_keys_bg),
        new Role(EXTRAKEYS_TEXT, S_KEYS, 0, R.string.shiroikuma_role_keys_text),
        new Role(EXTRAKEYS_ACTIVE_BG, S_KEYS, 0, R.string.shiroikuma_role_keys_active_bg),
        new Role(EXTRAKEYS_ACTIVE_TEXT, S_KEYS, 0, R.string.shiroikuma_role_keys_active_text),
        new Role(INPUT_TEXT, S_KEYS, R.string.shiroikuma_group_input, R.string.shiroikuma_role_input_text),
        new Role(INPUT_LINE, S_KEYS, R.string.shiroikuma_group_input, R.string.shiroikuma_role_input_line),
        new Role(MOUSE_BG, S_KEYS, R.string.shiroikuma_group_mouse, R.string.shiroikuma_role_mouse_bg),
        new Role(MOUSE_TEXT, S_KEYS, R.string.shiroikuma_group_mouse, R.string.shiroikuma_role_mouse_text),

        new Role(TOAST_BG, S_TOASTS, 0, R.string.shiroikuma_role_toast_bg),
        new Role(TOAST_FRAME, S_TOASTS, 0, R.string.shiroikuma_role_toast_frame),
        new Role(TOAST_TEXT, S_TOASTS, 0, R.string.shiroikuma_role_toast_text),

        new Role(TOOLBAR_BG, S_BARS, 0, R.string.shiroikuma_role_toolbar_bg),
        new Role(TOOLBAR_TEXT, S_BARS, 0, R.string.shiroikuma_role_toolbar_text),
        new Role(TOOLBAR_ICON, S_BARS, 0, R.string.shiroikuma_role_toolbar_icon),
        new Role(STATUSBAR_BG, S_BARS, 0, R.string.shiroikuma_role_statusbar_bg),
        new Role(NAVBAR_BG, S_BARS, 0, R.string.shiroikuma_role_navbar_bg),

        new Role(PAGE_BG, S_PAGE, 0, R.string.shiroikuma_role_page_bg),
        new Role(PAGE_HEADING, S_PAGE, 0, R.string.shiroikuma_role_page_heading),
        new Role(PAGE_LABEL, S_PAGE, 0, R.string.shiroikuma_role_page_label),
        new Role(PAGE_NOTE, S_PAGE, 0, R.string.shiroikuma_role_page_note),
        new Role(PAGE_VALUE, S_PAGE, 0, R.string.shiroikuma_role_page_value),
        new Role(PAGE_DIVIDER, S_PAGE, 0, R.string.shiroikuma_role_page_divider),
        new Role(PAGE_WARNING, S_PAGE, 0, R.string.shiroikuma_role_page_warning),
        new Role(CHIP_FRAME, S_PAGE, 0, R.string.shiroikuma_role_chip_frame),
        new Role(CHIP_TEXT, S_PAGE, 0, R.string.shiroikuma_role_chip_text),
        new Role(SWATCH_FRAME, S_PAGE, 0, R.string.shiroikuma_role_swatch_frame),
        new Role(PAGE_ICON, S_PAGE, R.string.shiroikuma_group_row_icons, R.string.shiroikuma_role_icon_view),
        new Role(MENU_ICON_CONNECT, S_PAGE, R.string.shiroikuma_group_row_icons, R.string.shiroikuma_role_icon_connect),
        new Role(MENU_ICON_SHARE, S_PAGE, R.string.shiroikuma_group_row_icons, R.string.shiroikuma_role_icon_share),
        new Role(MENU_ICON_CONTACT, S_PAGE, R.string.shiroikuma_group_row_icons, R.string.shiroikuma_role_icon_contact),
        new Role(MENU_ICON_BLOCK, S_PAGE, R.string.shiroikuma_group_row_icons, R.string.shiroikuma_role_icon_block),
        new Role(SECTION_BASE, S_PAGE, R.string.shiroikuma_group_section_icons, R.string.shiroikuma_role_section_base),
        new Role(SECTION_CONTROLS, S_PAGE, R.string.shiroikuma_group_section_icons, R.string.shiroikuma_role_section_controls),
        new Role(SECTION_WORDS, S_PAGE, R.string.shiroikuma_group_section_icons, R.string.shiroikuma_role_section_words),
        new Role(SECTION_FRAME, S_PAGE, R.string.shiroikuma_group_section_icons, R.string.shiroikuma_role_section_frame),
        new Role(SECTION_REACH, S_PAGE, R.string.shiroikuma_group_section_icons, R.string.shiroikuma_role_section_reach),
        new Role(SECTION_WARNING, S_PAGE, R.string.shiroikuma_group_section_icons, R.string.shiroikuma_role_section_warning),
        new Role(SECTION_FLASH, S_PAGE, R.string.shiroikuma_group_section_icons, R.string.shiroikuma_role_section_flash),
    };

    private static volatile int sGeneration = 1;

    private ShiroikumaTheme() {
    }

    /** Moves on every change of a role; a painter paints again when it differs from what it saw. */
    public static int generation() {
        return sGeneration;
    }

    private static SharedPreferences sPrefs;

    /**
     * The page's own file, in THIS app's data directory: in the sharedUid flavour a context can
     * identify as Termux, so the file is opened through {@link ShiroikumaExport#appContext} — once.
     */
    @NonNull
    public static synchronized SharedPreferences prefs(@NonNull Context context) {
        if (sPrefs == null) sPrefs = ShiroikumaExport.appContext(context).getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return sPrefs;
    }

    /** The default of a colour role. */
    public static int defaultColor(@NonNull String key) {
        switch (key) {
            case SCREEN_BG:
            case STALL_BG:
            case PREFS_BG:
            case DIALOG_BG:
            case EXTRAKEYS_BG:
            case MOUSE_BG:
            case TOAST_BG:
            case TOOLBAR_BG:
            case STATUSBAR_BG:
            case NAVBAR_BG:
            case PAGE_BG:
                return BLACK;
            case PREFS_NOTE:
            case PAGE_NOTE:
            case SLIDER_TRACK:
                return YELLOW_DIM;
            case PREFS_DIVIDER:
            case PAGE_DIVIDER:
                return YELLOW_DARK;
            case SWITCH_OFF:
            case CHECK_OFF:
                return YELLOW_OFF;
            case EXTRAKEYS_ACTIVE_BG:
                return 0xFF4D4D00; // a pressed key: dark yellow ground, never grey
            case PREFS_WARNING:
            case PAGE_WARNING:
                return WARN;
            case MENU_DELETE:
            case SECTION_WARNING:
                return RED;
            case MENU_ICON_CONNECT:
            case SECTION_CONTROLS:
                return GREEN;
            case MENU_ICON_CONTACT:
            case SECTION_WORDS:
                return LIGHT_BLUE;
            case SECTION_FRAME:
                return HEAVY_BLUE;
            case MENU_ICON_SHARE:
            case SECTION_REACH:
                return ORANGE;
            case MENU_ICON_BLOCK:
            case SECTION_FLASH:
                return ROSE;
            default:
                return YELLOW;
        }
    }

    public static int color(@NonNull Context context, @NonNull String key) {
        return prefs(context).getInt(key, defaultColor(key));
    }

    public static boolean isSet(@NonNull Context context, @NonNull String key) {
        return prefs(context).contains(key);
    }

    public static void setInt(@NonNull Context context, @NonNull String key, int value) {
        prefs(context).edit().putInt(key, value).apply();
        sGeneration++;
    }

    public static void remove(@NonNull Context context, @NonNull String key) {
        prefs(context).edit().remove(key).commit();
        sGeneration++;
    }

    @Nullable
    public static String getString(@NonNull Context context, @NonNull String key) {
        return prefs(context).getString(key, null);
    }

    public static void setString(@NonNull Context context, @NonNull String key, @Nullable String value) {
        SharedPreferences.Editor e = prefs(context).edit();
        if (value == null) e.remove(key); else e.putString(key, value);
        e.commit();
    }

    /** Every colour back to its default. The app language and the page's arrangement stay. */
    public static void resetColors(@NonNull Context context) {
        SharedPreferences.Editor e = prefs(context).edit();
        for (Role role : ROLES) e.remove(role.key);
        e.remove(RECENT_COLORS);
        e.commit();
        sGeneration++;
    }

    /** An import or anything else that wrote the file behind our back: paint again. */
    public static void changed() {
        sGeneration++;
    }

    /** A disabled item: the same colour at 38 %. */
    public static int disabled(int color) {
        return withAlpha(color, Math.round(Color.alpha(color) * 0.38f));
    }

    /** {@code #AARRGGBB}, the value of every colour row. */
    @NonNull
    public static String hex(int argb) {
        return String.format(java.util.Locale.ROOT, "#%08X", argb);
    }

    public static int withAlpha(int color, int alpha) {
        return (alpha << 24) | (color & 0x00FFFFFF);
    }

    /** True when the colour is closer to black than to white — picks light system-bar icons. */
    public static boolean isDark(int color) {
        return (0.299 * Color.red(color) + 0.587 * Color.green(color) + 0.114 * Color.blue(color)) < 128;
    }
}
