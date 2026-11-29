package com.termux.x11.shiroikuma;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CheckedTextView;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceCategory;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceGroup;
import androidx.preference.PreferenceGroupAdapter;
import androidx.preference.PreferenceScreen;
import androidx.preference.SeekBarPreference;
import androidx.preference.TwoStatePreference;
import androidx.recyclerview.widget.RecyclerView;

import com.termux.x11.LoriePreferences;
import com.termux.x11.MainActivity;
import com.termux.x11.R;
import com.termux.x11.extrakeys.ExtraKeysView;

import java.util.HashMap;
import java.util.Map;

import static com.termux.x11.shiroikuma.ShiroikumaIcons.*;
import static com.termux.x11.shiroikuma.ShiroikumaTheme.*;

/**
 * shiroikuma-termux-x11: paints upstream's screens from the colour roles at run time. Upstream's
 * layouts, styles and code keep their own colours and are never edited for colour (the fork is
 * rebased onto every upstream commit); instead, one {@link Application.ActivityLifecycleCallbacks}
 * dresses every activity but our own UI page:
 *
 * <ul>
 * <li>the X window's activity ({@link MainActivity}): the not-connected screen, its four glyph
 *     buttons (thin rings — glyph-only buttons stay glyphs), the "X server stalled" overlay, the
 *     extra-keys bar (a key grid, never pills), its text-input page, and the mouse buttons drawn
 *     over the X picture;</li>
 * <li>upstream's Preferences screen ({@link LoriePreferences}): bars, ground, every row — label,
 *     note, an icon coloured by what the row does and sized by the label, a pill with a › on a row
 *     that opens or runs something, the outlined switch, the slider — and Japanese labels for the
 *     choice lists whose entries are also their stored values;</li>
 * <li>every dialog either of them shows, stock ones included ({@link ShiroikumaViewInflater} tells
 *     us when one is being built): the bordered panel, title and text, pill buttons (the confirming
 *     one 3 dp and bold, a resetting one red), text fields, selection marks, and an action list as
 *     full-width icon pills.</li>
 * </ul>
 * Nothing is painted twice for nothing: a pass does work only when {@link ShiroikumaTheme#generation}
 * or the painted tree changed. What the X clients draw — the picture and its cursor — is theirs.
 */
@SuppressLint("RestrictedApi")
public final class ShiroikumaSkin {

    private ShiroikumaSkin() {
    }

    /** Once per process, from {@code LorieApp.onCreate}. */
    public static void install(@NonNull Application app) {
        AppLanguage.reassert(app);
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle state) {
                AppLanguage.onActivityCreated(activity);
                if (activity instanceof ShiroikumaUiActivity) return; // it draws itself
                // Inside super.onCreate(), before anything is inflated: every view of this activity
                // and of its dialogs now passes through our inflater. The overlay holds no colour.
                activity.getTheme().applyStyle(R.style.ShiroikumaSkin, true);
                final View decor = activity.getWindow().getDecorView();
                decor.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
                    @Override
                    public boolean onPreDraw() {
                        try {
                            paint(activity);
                        } catch (RuntimeException e) {
                            android.util.Log.e("ShiroikumaSkin", "paint", e);
                        }
                        return true;
                    }
                });
            }

            @Override
            public void onActivityStarted(@NonNull Activity activity) {
            }

            @Override
            public void onActivityResumed(@NonNull Activity activity) {
            }

            @Override
            public void onActivityPaused(@NonNull Activity activity) {
            }

            @Override
            public void onActivityStopped(@NonNull Activity activity) {
            }

            @Override
            public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle outState) {
            }

            @Override
            public void onActivityDestroyed(@NonNull Activity activity) {
            }
        });
    }

    private static int dp(@NonNull Context c, float v) {
        return ShiroikumaPanels.dp(c, v);
    }

    private static void paint(@NonNull Activity a) {
        if (a instanceof LoriePreferences) paintPreferences((LoriePreferences) a);
        else if (a instanceof MainActivity) paintMain(a);
    }

    /** The status and navigation bars of a window, and the tone of their icons. */
    public static void bars(@NonNull Window w) {
        Context c = w.getContext();
        int status = color(c, STATUSBAR_BG), nav = color(c, NAVBAR_BG);
        w.setStatusBarColor(status);
        w.setNavigationBarColor(nav);
        View decor = w.getDecorView();
        int flags = decor.getSystemUiVisibility();
        if (Build.VERSION.SDK_INT >= 23)
            flags = isDark(status) ? flags & ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR : flags | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
        if (Build.VERSION.SDK_INT >= 26)
            flags = isDark(nav) ? flags & ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR : flags | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        if (flags != decor.getSystemUiVisibility()) decor.setSystemUiVisibility(flags);
    }

    /** A toolbar's ground, title and back arrow. */
    public static void toolbar(@NonNull Toolbar bar) {
        Context c = bar.getContext();
        bar.setBackgroundColor(color(c, TOOLBAR_BG));
        bar.setTitleTextColor(color(c, TOOLBAR_TEXT));
        Drawable nav = bar.getNavigationIcon();
        if (nav != null) nav.mutate().setTint(color(c, TOOLBAR_ICON));
    }

    // =============================================================================================
    // the X window's activity
    // =============================================================================================

    private static void paintMain(@NonNull Activity a) {
        View decor = a.getWindow().getDecorView();
        ViewGroup pager = a.findViewById(R.id.terminal_toolbar_view_pager);
        // What can change under us without a role changing: pages and keys are built lazily and rebuilt.
        int signature = generation() * 31 + (pager == null ? 0 : descendants(pager));
        Object seen = decor.getTag(R.id.shiroikuma_skin_state);
        if (seen instanceof Integer && (Integer) seen == signature) return;
        decor.setTag(R.id.shiroikuma_skin_state, signature);

        bars(a.getWindow());
        int ground = color(a, SCREEN_BG);
        View content = a.findViewById(android.R.id.content);
        if (content instanceof ViewGroup && ((ViewGroup) content).getChildCount() > 0)
            ((ViewGroup) content).getChildAt(0).setBackgroundColor(ground);
        background(a, R.id.frame, ground);
        background(a, R.id.stub, ground);
        View label = a.findViewById(R.id.textView);
        if (label instanceof TextView) ((TextView) label).setTextColor(color(a, SCREEN_TEXT));
        View logo = a.findViewById(R.id.x11_image);
        if (logo instanceof ImageView) ((ImageView) logo).setColorFilter(color(a, SCREEN_LOGO));

        // Glyph-only buttons stay glyphs: a thin ring round each, the glyph in its own role.
        for (int id : new int[]{R.id.preferences_button, R.id.displays_button, R.id.help_button, R.id.exit_button}) {
            View v = a.findViewById(id);
            if (!(v instanceof ImageButton)) continue;
            int frame = color(a, SCREEN_BUTTON_FRAME);
            GradientDrawable ring = new GradientDrawable();
            ring.setShape(GradientDrawable.OVAL);
            ring.setColor(Color.TRANSPARENT);
            ring.setStroke(Math.max(1, dp(a, 1.25f)), frame);
            GradientDrawable mask = new GradientDrawable();
            mask.setShape(GradientDrawable.OVAL);
            mask.setColor(Color.WHITE);
            v.setBackground(new RippleDrawable(ColorStateList.valueOf(withAlpha(frame, 0x4D)), ring, mask));
            ((ImageButton) v).setImageTintList(ColorStateList.valueOf(color(a, SCREEN_BUTTON_ICON)));
        }

        View stall = a.findViewById(R.id.no_server_signal);
        if (stall instanceof TextView) {
            GradientDrawable panel = new GradientDrawable();
            panel.setColor(color(a, STALL_BG));
            panel.setStroke(Math.max(1, dp(a, 2)), color(a, STALL_FRAME));
            panel.setCornerRadius(dp(a, 16));
            stall.setBackground(panel);
            ((TextView) stall).setTextColor(color(a, STALL_TEXT));
        }

        // The mouse buttons over the X picture: outlined, never filled grey or white.
        for (int id : new int[]{R.id.button_visibility, R.id.button_left_click, R.id.button_middle_click, R.id.button_right_click,
            R.id.mouse_button_left_click, R.id.mouse_button_middle_click, R.id.mouse_button_right_click, R.id.mouse_buttons_position}) {
            View v = a.findViewById(id);
            if (v == null) continue;
            int ink = color(a, MOUSE_TEXT);
            GradientDrawable box = new GradientDrawable();
            box.setColor(color(a, MOUSE_BG));
            box.setStroke(Math.max(1, dp(a, 1.25f)), ink);
            box.setCornerRadius(dp(a, 4));
            v.setBackground(new RippleDrawable(ColorStateList.valueOf(withAlpha(ink, 0x4D)), box, null));
            if (v instanceof TextView) ((TextView) v).setTextColor(ink);
            if (v instanceof ImageButton) ((ImageButton) v).setImageTintList(ColorStateList.valueOf(ink));
        }

        if (pager != null) {
            pager.setBackgroundColor(color(a, EXTRAKEYS_BG));
            paintBar(pager);
        }
    }

    private static void background(@NonNull Activity a, int id, int color) {
        View v = a.findViewById(id);
        if (v != null) v.setBackgroundColor(color);
    }

    private static int descendants(@NonNull ViewGroup g) {
        int n = g.getChildCount();
        for (int i = 0; i < g.getChildCount(); i++) {
            View child = g.getChildAt(i);
            if (child instanceof ViewGroup) n += descendants((ViewGroup) child);
        }
        return n;
    }

    /** The extra-keys bar and its text-input page: a key grid in its own four colours. */
    private static void paintBar(@NonNull ViewGroup g) {
        Context c = g.getContext();
        for (int i = 0; i < g.getChildCount(); i++) {
            View v = g.getChildAt(i);
            if (v instanceof ExtraKeysView) {
                paintKeys((ExtraKeysView) v);
            } else if (v.getId() == R.id.terminal_toolbar_back_button && v instanceof Button) {
                ((Button) v).setTextColor(color(c, EXTRAKEYS_TEXT));
                if (v.getBackground() instanceof ColorDrawable) ((ColorDrawable) v.getBackground().mutate()).setColor(color(c, EXTRAKEYS_BG));
            } else if (v instanceof EditText) {
                EditText field = (EditText) v;
                field.setTextColor(color(c, INPUT_TEXT));
                field.setHighlightColor(withAlpha(color(c, INPUT_LINE), 0x55));
                field.setBackgroundTintList(ColorStateList.valueOf(color(c, INPUT_LINE)));
            } else if (v instanceof ViewGroup) {
                paintBar((ViewGroup) v);
            }
        }
    }

    private static void paintKeys(@NonNull ExtraKeysView keys) {
        Context c = keys.getContext();
        int text = color(c, EXTRAKEYS_TEXT), activeText = color(c, EXTRAKEYS_ACTIVE_TEXT);
        int ground = color(c, EXTRAKEYS_BG), activeGround = color(c, EXTRAKEYS_ACTIVE_BG);
        int wasActiveText = keys.getButtonActiveTextColor();
        // The colours upstream reads from now on: a special key changing state, a pressed key, the popup.
        keys.setButtonColors(text, activeText, ground, activeGround);
        // And the keys that exist already.
        for (int i = 0; i < keys.getChildCount(); i++) {
            View v = keys.getChildAt(i);
            if (!(v instanceof Button)) continue;
            Button key = (Button) v;
            key.setTextColor(key.getCurrentTextColor() == wasActiveText ? activeText : text);
            Drawable bg = key.getBackground();
            if (bg instanceof ColorDrawable) ((ColorDrawable) bg.mutate()).setColor(ground);
            if (Build.VERSION.SDK_INT >= 23) key.setForegroundTintList(ColorStateList.valueOf(text));
        }
    }

    // =============================================================================================
    // upstream's Preferences screen
    // =============================================================================================

    private static void paintPreferences(@NonNull LoriePreferences a) {
        View decor = a.getWindow().getDecorView();
        PreferenceFragmentCompat fragment = null;
        for (Fragment f : ((FragmentActivity) a).getSupportFragmentManager().getFragments())
            if (f instanceof PreferenceFragmentCompat && f.isAdded()) fragment = (PreferenceFragmentCompat) f;

        Object seen = decor.getTag(R.id.shiroikuma_skin_state);
        Object now = generation() * 31 + System.identityHashCode(fragment);
        if (!now.equals(seen)) {
            decor.setTag(R.id.shiroikuma_skin_state, now);
            bars(a.getWindow());
            View content = a.findViewById(android.R.id.content);
            if (content != null) content.setBackgroundColor(color(a, PREFS_BG));
            View bar = decor.findViewById(androidx.appcompat.R.id.action_bar);
            if (bar instanceof Toolbar) toolbar((Toolbar) bar);
            if (((AppCompatActivity) a).getSupportActionBar() != null)
                ((AppCompatActivity) a).getSupportActionBar().setBackgroundDrawable(new ColorDrawable(color(a, TOOLBAR_BG)));
            if (fragment != null) {
                fragment.setDivider(new ColorDrawable(color(a, PREFS_DIVIDER)));
                fragment.setDividerHeight(1);
                if (fragment.getPreferenceScreen() != null) localizeEntries(fragment.getPreferenceScreen());
            }
        }

        if (fragment == null) return;
        RecyclerView list = fragment.getListView();
        if (list == null || !(list.getAdapter() instanceof PreferenceGroupAdapter)) return;
        PreferenceGroupAdapter adapter = (PreferenceGroupAdapter) list.getAdapter();
        for (int i = 0; i < list.getChildCount(); i++) {
            View row = list.getChildAt(i);
            int position = list.getChildAdapterPosition(row);
            if (position == RecyclerView.NO_POSITION) continue;
            Preference p = adapter.getItem(position);
            if (p != null) paintRow(p, row);
        }
    }

    /** What a row was last painted for: paint again only when one of these moved. */
    private static final class RowState {
        int generation;
        Preference preference;
        CharSequence title, summary;
        boolean enabled;
    }

    private static void paintRow(@NonNull Preference p, @NonNull View row) {
        Context c = row.getContext();
        TextView title = row.findViewById(android.R.id.title);
        TextView summary = row.findViewById(android.R.id.summary);
        CharSequence titleText = title == null ? null : title.getText(), summaryText = summary == null ? null : summary.getText();
        Object tag = row.getTag(R.id.shiroikuma_skin_state);
        RowState state = tag instanceof RowState ? (RowState) tag : new RowState();
        if (state.generation == generation() && state.preference == p && state.enabled == p.isEnabled()
            && TextUtils.equals(state.title, titleText) && TextUtils.equals(state.summary, summaryText)) return;
        state.generation = generation();
        state.preference = p;
        state.enabled = p.isEnabled();
        state.title = titleText;
        state.summary = summaryText;
        row.setTag(R.id.shiroikuma_skin_state, state);

        boolean enabled = p.isEnabled();
        boolean heading = p instanceof PreferenceCategory;
        // A row that opens a screen or a dialog of its own, or runs something: a plain Preference
        // or a sub-screen. A switch, a slider, a value that opens a picker: a control row, plain.
        boolean action = !heading && (p instanceof PreferenceScreen || p.getClass() == Preference.class) && p.isSelectable();
        boolean main = "shiroikuma_ui".equals(p.getKey());
        int[] spec = rowSpec(p);
        if (title != null) {
            int ink = color(c, action ? PILL_TEXT : PREFS_LABEL);
            int iconColor = iconColor(c, spec[1]);
            title.setTextColor(enabled ? ink : disabled(ink));
            title.setTypeface(Typeface.DEFAULT, heading || main ? Typeface.BOLD : Typeface.NORMAL);
            ShiroikumaRows.labelIcon(title, spec[0], enabled ? iconColor : disabled(iconColor), action && spec[2] == 1, ink, 18);
            if (action) {
                int frame = color(c, PILL_FRAME);
                title.setBackground(ShiroikumaRows.pill(c, enabled ? frame : disabled(frame), main));
                title.setPaddingRelative(dp(c, 14), dp(c, 8), dp(c, 14), dp(c, 8));
            } else {
                title.setBackground(null);
                title.setPaddingRelative(0, 0, 0, 0);
            }
        }
        if (summary != null) {
            int note = color(c, PREFS_NOTE);
            summary.setTextColor(enabled ? note : disabled(note));
        }
        View sw = row.findViewById(androidx.preference.R.id.switchWidget);
        if (sw instanceof SwitchCompat) ShiroikumaRows.outlineSwitch((SwitchCompat) sw);
        View seek = row.findViewById(androidx.preference.R.id.seekbar);
        if (seek instanceof SeekBar) {
            ((SeekBar) seek).setThumbTintList(ColorStateList.valueOf(color(c, SLIDER)));
            ((SeekBar) seek).setProgressTintList(ColorStateList.valueOf(color(c, SLIDER)));
            ((SeekBar) seek).setProgressBackgroundTintList(ColorStateList.valueOf(color(c, SLIDER_TRACK)));
        }
        View value = row.findViewById(androidx.preference.R.id.seekbar_value);
        if (value instanceof TextView) ((TextView) value).setTextColor(color(c, PREFS_NOTE));
        View button = row.findViewById(R.id.button);
        if (button instanceof ImageButton) ((ImageButton) button).setImageTintList(ColorStateList.valueOf(color(c, PREFS_LABEL)));
        if (row instanceof ViewGroup) paintRules((ViewGroup) row, color(c, PREFS_DIVIDER));
        if (p instanceof ListPreference) localizeEntries((ListPreference) p);
    }

    /** The thin lines upstream's row layout draws from a theme attribute. */
    private static void paintRules(@NonNull ViewGroup g, int color) {
        for (int i = 0; i < g.getChildCount(); i++) {
            View v = g.getChildAt(i);
            if (v instanceof ViewGroup) {
                paintRules((ViewGroup) v, color);
            } else if (v.getClass() == View.class && v.getBackground() != null) {
                Drawable bg = v.getBackground();
                if (!(bg instanceof ColorDrawable) || Color.alpha(((ColorDrawable) bg).getColor()) != 0) v.setBackgroundColor(color);
            }
        }
    }

    private static final int VIEW = 0, CONNECT = 1, SHARE = 2, CONTACT = 3, BLOCK = 4, DELETE = 5;

    private static int iconColor(@NonNull Context c, int role) {
        switch (role) {
            case CONNECT:
                return color(c, MENU_ICON_CONNECT);
            case SHARE:
                return color(c, MENU_ICON_SHARE);
            case CONTACT:
                return color(c, MENU_ICON_CONTACT);
            case BLOCK:
                return color(c, MENU_ICON_BLOCK);
            case DELETE:
                return color(c, MENU_DELETE);
            default:
                return color(c, PAGE_ICON);
        }
    }

    /** {icon, role, opens} of upstream's rows, by key; the rest is told from the kind of row. */
    private static final Object[][] ROWS = {
        {"shiroikuma_ui", ICON_SUN, VIEW, 1},
        {"version", ICON_COPY, SHARE, 0},
        {"output", ICON_WINDOW, VIEW, 1},
        {"pointer", ICON_LINK, VIEW, 1},
        {"kbd", ICON_KEYBOARD, VIEW, 1},
        {"other", ICON_GRID, VIEW, 1},
        {"ekbar", ICON_BAR, VIEW, 1},
        {"userActions", ICON_BRANCH, VIEW, 1},
        {"extra_keys_config", ICON_KEYBOARD, VIEW, 1},
        {"enableAccessibilityService", ICON_PERSON, CONNECT, 1},
        {"enableAccessibilityServiceAutomatically", ICON_PERSON, CONNECT, 0},
        {"requestNotificationPermission", ICON_BELL, CONNECT, 0},
        {"clipboardEnable", ICON_COPY, SHARE, 0},
        {"fullscreen", ICON_WINDOW, VIEW, 0},
        {"PIP", ICON_LAYERS, VIEW, 0},
        {"hideCutout", ICON_FRAME, VIEW, 0},
        {"screenIdleTimeout", ICON_CLOCK, VIEW, 0},
        {"displayScale", ICON_SIZE, VIEW, 0},
        {"capturedPointerSpeedFactor", ICON_SIZE, VIEW, 0},
        {"opacityEKBar", ICON_DROP, VIEW, 0},
        {"pointerCapture", ICON_LOCK, BLOCK, 0},
        {"dexMetaKeyCapture", ICON_LOCK, BLOCK, 0},
        {"filterOutWinkey", ICON_LOCK, BLOCK, 0},
        {"pauseKeyInterceptingWithEsc", ICON_LOCK, BLOCK, 0},
        {"ignoreGamepadEvents", ICON_CANCEL, BLOCK, 0},
        {"storeSecondaryDisplayPreferencesSeparately", ICON_SAVE, SHARE, 0},
        {"notificationTapAction", ICON_BELL, VIEW, 0},
        {"notificationButton0Action", ICON_BELL, VIEW, 0},
        {"notificationButton1Action", ICON_BELL, VIEW, 0},
        {"showAdditionalKbd", ICON_KEYBOARD, VIEW, 0},
        {"showIMEWhileExternalConnected", ICON_KEYBOARD, VIEW, 0},
    };

    @NonNull
    private static int[] rowSpec(@NonNull Preference p) {
        String key = p.getKey();
        if (key != null) for (Object[] r : ROWS) if (key.equals(r[0])) return new int[]{(Integer) r[1], (Integer) r[2], (Integer) r[3]};
        if (p instanceof PreferenceCategory) return new int[]{ICON_DOT, VIEW, 0};
        if (p instanceof TwoStatePreference) return new int[]{ICON_TOGGLE, VIEW, 0};
        if (p instanceof SeekBarPreference) return new int[]{ICON_SLIDERS, VIEW, 0};
        if (p instanceof ListPreference) return new int[]{ICON_MENU, VIEW, 0};
        if (p instanceof PreferenceScreen) return new int[]{ICON_PAGE, VIEW, 1};
        return new int[]{ICON_TEXT, VIEW, 0};
    }

    // ---- choice lists whose entries are also their stored values ----------------------------------

    private static void localizeEntries(@NonNull PreferenceGroup group) {
        for (int i = 0; i < group.getPreferenceCount(); i++) {
            Preference p = group.getPreference(i);
            if (p instanceof ListPreference) localizeEntries((ListPreference) p);
            else if (p instanceof PreferenceGroup) localizeEntries((PreferenceGroup) p);
        }
    }

    /**
     * Upstream uses one array for a choice list's labels and for the values it stores ("native",
     * "no action", "top"), so a translation of the array would change what is stored. The labels
     * are translated here instead, where they are shown; the stored values stay upstream's.
     */
    private static void localizeEntries(@NonNull ListPreference list) {
        CharSequence[] entries = list.getEntries();
        if (entries == null) return;
        Context c = list.getContext();
        CharSequence[] shown = null;
        for (int i = 0; i < entries.length; i++) {
            CharSequence label = valueLabel(c, entries[i]);
            if (label == entries[i]) continue;
            if (shown == null) shown = entries.clone();
            shown[i] = label;
        }
        if (shown == null) return;
        list.setEntries(shown);
        // The row shows the entry through its summary provider: have it read the new labels.
        if (list.getSummaryProvider() != null) list.setSummaryProvider(list.getSummaryProvider());
    }

    /** The label of a value in the app's language; the very same object when there is none. */
    @NonNull
    private static CharSequence valueLabel(@NonNull Context c, @NonNull CharSequence value) {
        String[] keys = c.getResources().getStringArray(R.array.shiroikuma_value_keys);
        String[] labels = c.getResources().getStringArray(R.array.shiroikuma_value_labels);
        String s = value.toString();
        for (int i = 0; i < keys.length && i < labels.length; i++) {
            if (s.equals(keys[i])) return labels[i].equals(s) ? value : labels[i];
            // upstream appends what a "no action" stands for: "no action (…)"
            if (s.startsWith(keys[i] + " (") && s.endsWith(")")) {
                String inner = s.substring(keys[i].length() + 2, s.length() - 1);
                String out = labels[i] + " (" + valueLabel(c, inner) + ")";
                return out.equals(s) ? value : out;
            }
        }
        return value;
    }

    // =============================================================================================
    // texts upstream wrote into its code
    // =============================================================================================

    private static final Map<String, Integer> LITERALS = new HashMap<>();

    static {
        LITERALS.put("Permission denied", R.string.shiroikuma_x_permission_denied);
        LITERALS.put("Extra keys config", R.string.lorie_pref_extra_keys_config);
        LITERALS.put("Reset", R.string.shiroikuma_x_reset);
        LITERALS.put("Cancel", android.R.string.cancel);
        LITERALS.put("OK", android.R.string.ok);
        LITERALS.put("Copied to clipboard", R.string.shiroikuma_x_copied);
        LITERALS.put("Wrong resolution format", R.string.shiroikuma_x_wrong_resolution);
        LITERALS.put("Can't create default extra keys", R.string.shiroikuma_x_no_default_keys);
    }

    private static final String SECURE_SETTINGS = "Android requires WRITE_SECURE_SETTINGS permission to start accessibility service automatically.";
    private static final String BAD_KEYS = "Could not load and set the \"extra-keys\" property from the properties file: ";

    /**
     * The handful of user-visible texts upstream wrote as literals in its code (dialog titles,
     * messages, buttons, toasts), in the app's language — looked up where they are shown, so
     * upstream's lines stay as they are. The same object comes back when the text is not one of them.
     */
    @Nullable
    public static CharSequence localized(@NonNull Context c, @Nullable CharSequence text) {
        if (text == null) return null;
        String s = text.toString();
        Integer id = LITERALS.get(s);
        if (id != null) return c.getString(id);
        if (s.startsWith(SECURE_SETTINGS)) return c.getString(R.string.shiroikuma_x_secure_settings, c.getPackageName());
        if (s.startsWith(BAD_KEYS)) return c.getString(R.string.shiroikuma_x_bad_keys, s.substring(BAD_KEYS.length()));
        return text;
    }

    // =============================================================================================
    // dialogs
    // =============================================================================================

    /** True for a view inside a dialog's window (an activity's own window has another type). */
    private static boolean inDialog(@NonNull View v) {
        ViewGroup.LayoutParams lp = v.getRootView().getLayoutParams();
        return lp instanceof WindowManager.LayoutParams && ((WindowManager.LayoutParams) lp).type == WindowManager.LayoutParams.TYPE_APPLICATION;
    }

    /**
     * A view our inflater made was attached. In an activity's own window the painters above look
     * after it; in a dialog it is dressed here, and the first one also has the whole dialog swept,
     * for the views that never pass through the inflater (the platform's own title view).
     */
    static void attached(@NonNull View v) {
        if (!inDialog(v)) return;
        final View root = v.getRootView();
        dress(v);
        if (root.getTag(R.id.shiroikuma_skin_state) == null) {
            root.setTag(R.id.shiroikuma_skin_state, Boolean.TRUE);
            Context c = root.getContext();
            // The window's own ground: our bordered panel, a little off the screen edge.
            root.setBackground(new InsetDrawable(ShiroikumaPanels.panelBackground(c), dp(c, 16)));
            root.post(() -> sweep(root));
        }
    }

    private static void sweep(@NonNull View v) {
        dress(v);
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) sweep(g.getChildAt(i));
        }
    }

    private static int platformId(@NonNull String name) {
        return android.content.res.Resources.getSystem().getIdentifier(name, "id", "android");
    }

    /** One view of a dialog, from the dialog roles. Safe to call again: it sets, never adds. */
    private static void dress(@NonNull View v) {
        Context c = v.getContext();
        int id = v.getId();
        if (v instanceof ListView) {
            ((ListView) v).setSelector(new ColorDrawable(Color.TRANSPARENT));
            ((ListView) v).setDivider(null);
        } else if (v instanceof EditText) {
            EditText field = (EditText) v;
            int ink = color(c, DIALOG_FIELD_TEXT);
            field.setTextColor(ink);
            field.setHintTextColor(withAlpha(ink, 0x99));
            field.setHighlightColor(withAlpha(color(c, DIALOG_FIELD_LINE), 0x55));
            field.setBackgroundTintList(ColorStateList.valueOf(color(c, DIALOG_FIELD_LINE)));
        } else if (v instanceof Button && (id == android.R.id.button1 || id == android.R.id.button2 || id == android.R.id.button3)) {
            Button b = (Button) v;
            CharSequence label = localized(c, b.getText());
            if (label != b.getText()) b.setText(label);
            // The confirming button is the main pill; one that resets is red; never filled.
            boolean main = id == android.R.id.button1;
            boolean resets = TextUtils.equals(label, c.getString(R.string.shiroikuma_x_reset));
            int frame = color(c, resets ? MENU_DELETE : DIALOG_BUTTON), ink = color(c, resets ? MENU_DELETE : DIALOG_BUTTON_TEXT);
            ShiroikumaPanels.stylePill(b, main, frame, ink);
            // Dialog buttons touch each other: the pill sits in a small inset.
            b.setBackground(new InsetDrawable(b.getBackground(), dp(c, 4), dp(c, 5), dp(c, 4), dp(c, 5)));
            b.setPadding(dp(c, 22), dp(c, 6), dp(c, 22), dp(c, 6));
        } else if (v instanceof CheckedTextView) {
            // A pure choice list: plain rows, the mark in its own roles.
            CheckedTextView row = (CheckedTextView) v;
            row.setTextColor(color(c, DIALOG_TEXT));
            row.setCheckMarkTintList(new ColorStateList(new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{color(c, CHECK_ON), color(c, CHECK_OFF)}));
        } else if (v instanceof Button) {
            ShiroikumaPanels.stylePill((Button) v, false, color(c, DIALOG_BUTTON), color(c, DIALOG_BUTTON_TEXT));
        } else if (v instanceof TextView) {
            TextView t = (TextView) v;
            if (id == androidx.appcompat.R.id.alertTitle || (id != View.NO_ID && id == platformId("alertTitle"))) {
                CharSequence title = localized(c, t.getText());
                if (title != t.getText()) t.setText(title);
                t.setTextColor(color(c, DIALOG_TITLE));
            } else if (v.getParent() instanceof ListView) {
                // An action list (setItems): every row a full-width outlined pill, its icon inside, a ›.
                int ink = color(c, DIALOG_TEXT);
                t.setTextColor(ink);
                t.setBackground(new InsetDrawable(ShiroikumaRows.pill(c, color(c, DIALOG_ROW_FRAME), false), dp(c, 12), dp(c, 3), dp(c, 12), dp(c, 3)));
                t.setPaddingRelative(dp(c, 26), dp(c, 10), dp(c, 26), dp(c, 10));
                ShiroikumaRows.labelIcon(t, ICON_WINDOW, color(c, PAGE_ICON), true, ink, 18);
            } else {
                if (id == android.R.id.message) {
                    CharSequence message = localized(c, t.getText());
                    if (message != t.getText()) t.setText(message);
                }
                t.setTextColor(color(c, DIALOG_TEXT));
                t.setLinkTextColor(color(c, DIALOG_BUTTON_TEXT));
            }
        }
    }
}
