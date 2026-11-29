package com.termux.x11.shiroikuma;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.documentfile.provider.DocumentFile;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceScreen;
import androidx.preference.SwitchPreferenceCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.termux.x11.LoriePreferences;
import com.termux.x11.R;
import com.termux.x11.shiroikuma.automation.AutomationAuth;

import java.util.ArrayList;
import java.util.List;

import static com.termux.x11.shiroikuma.ShiroikumaIcons.*;
import static com.termux.x11.shiroikuma.ShiroikumaTheme.*;

/**
 * The 白い熊 Termux X11 UI page: a folding accordion with a draggable chip index, built in code.
 *
 * <p>From the top: the 「App settings」 pill (upstream's Preferences screen), the chip index — one
 * chip for every section, each as wide as its icon and label, a tap unfolds and scrolls, a
 * long-press drags and the sections follow — and the sections, every one folded by default, in the
 * stored order ({@link ShiroikumaPageState}). 「App language」 is the first of the default order.
 * {@link #SECTIONS} is the one registry of id, title, icon and colour: heading and chip both read
 * it, and in its order no two neighbours share a colour.
 *
 * <p>Every colour role of {@link ShiroikumaTheme#ROLES} is a swatch row in the section of its
 * item: a tap opens the picker, a long-press puts the default back. Rows are drawn by
 * {@link ShiroikumaRows}; nothing here or in the row layouts carries a colour.
 */
public class ShiroikumaUiFragment extends PreferenceFragmentCompat implements ShiroikumaIndexPreference.Host {

    private static final String S_LANGUAGE = "language";
    private static final String S_EXIMPORT = "eximport";
    private static final String S_MAINTENANCE = "maintenance";

    /** {id, title, icon, colour role}: the default order. No two neighbours share a colour. */
    private static final Object[][] SECTIONS = {
        {S_LANGUAGE, R.string.shiroikuma_ui_section_language, ICON_GLOBE, SECTION_WORDS},
        {S_EXIMPORT, R.string.shiroikuma_ui_section_eim, ICON_EXPORT, SECTION_REACH},
        {S_SCREEN, R.string.shiroikuma_ui_section_screen, ICON_WINDOW, SECTION_BASE},
        {S_BUTTONS, R.string.shiroikuma_ui_section_buttons, ICON_SQUARE, SECTION_CONTROLS},
        {S_PREFS, R.string.shiroikuma_ui_section_prefs, ICON_PAGE, SECTION_FRAME},
        {S_DIALOGS, R.string.shiroikuma_ui_section_dialogs, ICON_DIALOG, SECTION_REACH},
        {S_SWITCHES, R.string.shiroikuma_ui_section_switches, ICON_TOGGLE, SECTION_CONTROLS},
        {S_KEYS, R.string.shiroikuma_ui_section_keys, ICON_KEYBOARD, SECTION_FRAME},
        {S_TOASTS, R.string.shiroikuma_ui_section_toasts, ICON_BELL, SECTION_FLASH},
        {S_BARS, R.string.shiroikuma_ui_section_bars, ICON_BAR, SECTION_FRAME},
        {S_PAGE, R.string.shiroikuma_ui_section_page, ICON_GRID, SECTION_BASE},
        {S_MAINTENANCE, R.string.shiroikuma_ui_section_maintenance, ICON_WARNING, SECTION_WARNING},
    };

    private final List<ShiroikumaSectionCategory> mSections = new ArrayList<>();
    private ExportImportPanel mPanel;
    private final ActivityResultLauncher<Uri> mPickExportDir =
            registerForActivityResult(new ActivityResultContracts.OpenDocumentTree(), this::onExportDirPicked);
    private final ActivityResultLauncher<String[]> mPickImportFile =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), this::onImportFilePicked);

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        build();
    }

    @NonNull
    @Override
    @SuppressLint("RestrictedApi")
    protected RecyclerView.Adapter<?> onCreateAdapter(@NonNull PreferenceScreen preferenceScreen) {
        return new ShiroikumaRows.Adapter(preferenceScreen);
    }

    @Override
    public void onResume() {
        super.onResume();
        setDivider(null);
        setDividerHeight(0);
        refreshDirRow();
        refreshLastExportRow();
    }

    // ---- the page --------------------------------------------------------------------------------

    private void build() {
        final Context ctx = requireContext();
        PreferenceScreen screen = getPreferenceManager().createPreferenceScreen(ctx);
        mSections.clear();

        // The link to the app's own settings: the first, thick pill. Not a section, never reordered.
        ShiroikumaActionPreference settings = action("app_settings", R.string.shiroikuma_ui_app_settings, R.string.shiroikuma_ui_app_settings_desc, true, true, false);
        settings.setOnPreferenceClickListener(p -> {
            startActivity(new Intent(ctx, LoriePreferences.class).setAction(Intent.ACTION_MAIN));
            return true;
        });
        screen.addPreference(settings);
        screen.addPreference(new ShiroikumaIndexPreference(ctx, this));

        List<String> defaults = new ArrayList<>();
        for (Object[] s : SECTIONS) defaults.add((String) s[0]);
        for (String id : ShiroikumaPageState.order(ctx, defaults)) {
            Object[] spec = null;
            for (Object[] s : SECTIONS) if (id.equals(s[0])) spec = s;
            if (spec == null) continue;
            ShiroikumaSectionCategory section = new ShiroikumaSectionCategory(ctx, null);
            section.setKey(ShiroikumaSectionCategory.KEY_PREFIX + id);
            section.setTitle((Integer) spec[1]);
            section.look((Integer) spec[2], (String) spec[3]);
            section.setPersistent(false);
            screen.addPreference(section); // before its rows: a row needs its group attached
            mSections.add(section);
            switch (id) {
                case S_LANGUAGE:
                    fillLanguage(section);
                    break;
                case S_EXIMPORT:
                    fillExport(section);
                    break;
                case S_MAINTENANCE:
                    fillMaintenance(section);
                    break;
                default:
                    fillColors(section, id);
            }
        }
        setPreferenceScreen(screen);
        for (ShiroikumaSectionCategory section : mSections) section.setOpen(ShiroikumaPageState.isOpen(ctx, section.id()), false);
    }

    private ShiroikumaActionPreference action(String key, int title, int summary, boolean main, boolean opens, boolean destructive) {
        ShiroikumaActionPreference p = new ShiroikumaActionPreference(requireContext(), main, opens, destructive);
        p.setKey(key);
        p.setTitle(title);
        if (summary != 0) p.setSummary(summary);
        return p;
    }

    private ShiroikumaPreference plain(String key, int title, int indent) {
        ShiroikumaPreference p = new ShiroikumaPreference(requireContext());
        p.setKey(key);
        p.setTitle(title);
        p.setPersistent(false);
        p.setLayoutResource(indent == 2 ? R.layout.preference_shiroikuma_indent2 : R.layout.preference_shiroikuma_indent1);
        return p;
    }

    /** Colours, order, the language: the page and its bars are drawn again from what is stored now. */
    private void repaint() {
        Activity activity = getActivity();
        if (activity instanceof ShiroikumaUiActivity) ((ShiroikumaUiActivity) activity).applyPageColors();
        RecyclerView list = getListView();
        if (list != null && list.getAdapter() != null) list.getAdapter().notifyDataSetChanged();
    }

    // ---- the chip index ---------------------------------------------------------------------------

    @NonNull
    @Override
    public List<ShiroikumaSectionCategory> sections() {
        return mSections;
    }

    @Override
    public void jump(@NonNull ShiroikumaSectionCategory section) {
        section.setOpen(true, true);
        scrollToPreference(section);
    }

    @Override
    public void reorder(@NonNull List<String> order) {
        ShiroikumaPageState.setOrder(requireContext(), order);
        build(); // fold state is stored per section, so it survives the move
        refreshDirRow();
        refreshLastExportRow();
    }

    // ---- App language ------------------------------------------------------------------------------

    private void fillLanguage(ShiroikumaSectionCategory section) {
        ShiroikumaActionPreference row = new ShiroikumaActionPreference(requireContext(), true, true, false);
        row.setKey("app_language");
        row.setTitle(getString(R.string.shiroikuma_lang_row, AppLanguage.currentName(requireContext())));
        row.setSummary(R.string.shiroikuma_lang_row_desc);
        row.setOnPreferenceClickListener(p -> {
            Activity activity = getActivity();
            if (activity != null) AppLanguage.showPicker(activity);
            return true;
        });
        section.addPreference(row);
    }

    // ---- colours -----------------------------------------------------------------------------------

    private void fillColors(ShiroikumaSectionCategory section, String id) {
        int group = 0;
        for (final Role role : ROLES) {
            if (!role.section.equals(id)) continue;
            if (role.group != group) {
                group = role.group;
                if (group != 0) {
                    Preference heading = new Preference(requireContext());
                    heading.setTitle(group);
                    heading.setSelectable(false);
                    heading.setPersistent(false);
                    heading.setLayoutResource(R.layout.preference_shiroikuma_subheader);
                    section.addPreference(heading);
                }
            }
            final ShiroikumaPreference row = plain(role.key, role.label, role.group != 0 ? 2 : 1);
            row.setWidgetLayoutResource(R.layout.preference_widget_shiroikuma_swatch);
            showColor(row, role);
            row.setOnPreferenceClickListener(p -> {
                Activity activity = getActivity();
                if (activity == null) return true;
                // The picker calls back while a slider moves — the page follows live — and hands
                // the old colour back when it is dismissed without OK.
                ShiroikumaColorPicker.show(activity, getString(role.label), color(activity, role.key), true, c -> {
                    setInt(activity, role.key, c);
                    showColor(row, role);
                    repaint();
                });
                return true;
            });
            row.setOnLongClick(() -> {
                remove(requireContext(), role.key);
                showColor(row, role);
                repaint();
                ShiroikumaToast.makeText(requireContext(), R.string.shiroikuma_ui_colour_reset_done, android.widget.Toast.LENGTH_SHORT).show();
            });
            section.addPreference(row);
        }
    }

    private void showColor(ShiroikumaPreference row, Role role) {
        int c = color(requireContext(), role.key);
        row.setColor(c);
        row.setValueText(hex(c));
    }

    // ---- Export / Import ----------------------------------------------------------------------------

    private void fillExport(ShiroikumaSectionCategory section) {
        final Context ctx = requireContext();
        ShiroikumaActionPreference entry = action("eximport", R.string.shiroikuma_eim_entry, R.string.shiroikuma_eim_entry_desc, true, true, false);
        entry.setOnPreferenceClickListener(p -> {
            openPanel();
            return true;
        });
        section.addPreference(entry);

        // A value that opens a picker: a control row, plain.
        ShiroikumaPreference dir = plain("export_dir", R.string.shiroikuma_eim_dir, 1);
        dir.setSummaryValue(true);
        dir.setOnPreferenceClickListener(p -> {
            mPickExportDir.launch(ShiroikumaExport.exportDirUri(ctx));
            return true;
        });
        section.addPreference(dir);

        ShiroikumaPreference last = plain("last_export", R.string.shiroikuma_eim_last, 1);
        last.setSummaryValue(true);
        last.setSelectable(false);
        section.addPreference(last);

        // 保存復元 automation (contract v2 §2): the master switch (ON), "Use authorization token?"
        // (OFF), and the token row, shown only while the token is asked for. All three live in
        // AutomationAuth's own device-local file and never travel inside an export.
        SwitchPreferenceCompat enabled = toggle("automation_enabled", R.string.shiroikuma_auto_switch, R.string.shiroikuma_auto_switch_desc);
        enabled.setChecked(AutomationAuth.isEnabled(ctx));
        enabled.setOnPreferenceChangeListener((p, value) -> {
            AutomationAuth.setEnabled(ctx, Boolean.TRUE.equals(value));
            return true;
        });
        section.addPreference(enabled);

        final AutomationTokenPreference token = new AutomationTokenPreference(ctx);
        token.setKey("automation_token");
        token.setTitle(R.string.shiroikuma_auto_token);
        token.setPersistent(false);
        token.setLayoutResource(R.layout.preference_shiroikuma_indent1);
        token.setWidgetLayoutResource(R.layout.preference_widget_shiroikuma_regenerate);

        SwitchPreferenceCompat requireToken = toggle("automation_require_token", R.string.shiroikuma_auto_require_token, R.string.shiroikuma_auto_require_token_desc);
        requireToken.setChecked(AutomationAuth.isTokenRequired(ctx));
        requireToken.setOnPreferenceChangeListener((p, value) -> {
            boolean now = Boolean.TRUE.equals(value);
            AutomationAuth.setTokenRequired(ctx, now);
            ShiroikumaSectionCategory.setWanted(token, now);
            return true;
        });
        section.addPreference(requireToken);

        section.addPreference(token);
        ShiroikumaSectionCategory.setWanted(token, AutomationAuth.isTokenRequired(ctx));
        updateTokenRow(token);
        token.setOnPreferenceClickListener(p -> {
            ClipboardManager cb = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cb != null)
                cb.setPrimaryClip(ClipData.newPlainText("automation_token", AutomationAuth.token(ctx)));
            ShiroikumaToast.makeText(ctx, R.string.shiroikuma_auto_token_copied, android.widget.Toast.LENGTH_SHORT).show();
            return true;
        });
        token.setOnRegenerateListener(() -> {
            Activity activity = getActivity();
            if (activity == null)
                return;
            new ShiroikumaDialogs(activity).confirmDestructive(
                    getString(R.string.shiroikuma_auto_token_regen_title),
                    getString(R.string.shiroikuma_auto_token_regen_msg),
                    getString(R.string.shiroikuma_auto_regenerate),
                    () -> {
                        AutomationAuth.regenerateToken(ctx);
                        updateTokenRow(token);
                        ShiroikumaToast.makeText(ctx, R.string.shiroikuma_auto_token_regenerated, android.widget.Toast.LENGTH_SHORT).show();
                    });
        });
    }

    private SwitchPreferenceCompat toggle(String key, int title, int summary) {
        SwitchPreferenceCompat p = new SwitchPreferenceCompat(requireContext());
        p.setKey(key);
        p.setTitle(title);
        p.setSummary(summary);
        p.setPersistent(false);
        p.setLayoutResource(R.layout.preference_shiroikuma_indent1);
        return p;
    }

    private void updateTokenRow(AutomationTokenPreference token) {
        token.setSummary(AutomationAuth.abbreviate(AutomationAuth.token(requireContext()))
                + "\n" + getString(R.string.shiroikuma_auto_token_desc));
    }

    private void refreshDirRow() {
        Preference dir = findPreference("export_dir");
        if (dir == null || getContext() == null)
            return;
        String label = ExportImportPanel.dirLabel(requireContext());
        if (label != null) {
            dir.setSummary(label);
            return;
        }
        String remembered = ExportImportPanel.rememberedDirLabel(requireContext());
        dir.setSummary(warn(remembered != null
                ? remembered + "\n" + getString(R.string.shiroikuma_eim_dir_regrant)
                : getString(R.string.shiroikuma_eim_dir_unset)));
    }

    /** The directory is listed on a background thread — a SAF query is IPC to the documents provider. */
    private void refreshLastExportRow() {
        final Context app = getContext() == null ? null : requireContext().getApplicationContext();
        final Context strings = getContext();
        if (app == null || strings == null)
            return;
        new Thread(() -> {
            final CharSequence value;
            if (ShiroikumaExport.exportDir(app) == null) {
                value = warn(strings.getString(R.string.shiroikuma_eim_last_nodir));
            } else {
                DocumentFile newest = ShiroikumaExport.newestExport(app);
                value = newest == null
                        ? warn(strings.getString(R.string.shiroikuma_eim_last_none))
                        : strings.getString(R.string.shiroikuma_eim_last_value,
                        ExportImportPanel.formatTs(app, newest.lastModified()),
                        ShiroikumaExport.humanSize(newest.length()));
            }
            Activity activity = getActivity();
            if (activity == null)
                return;
            activity.runOnUiThread(() -> {
                if (!isAdded())
                    return;
                Preference last = findPreference("last_export");
                if (last != null)
                    last.setSummary(value);
            });
        }, "shiroikuma-last-export").start();
    }

    /** A value that needs attention ("not set"), in the page's warning colour. */
    private CharSequence warn(String s) {
        SpannableString span = new SpannableString(s);
        span.setSpan(new ForegroundColorSpan(color(requireContext(), PAGE_WARNING)), 0, s.length(), 0);
        return span;
    }

    private void openPanel() {
        final Activity activity = getActivity();
        if (activity == null)
            return;
        mPanel = new ExportImportPanel(activity, new ExportImportPanel.Host() {
            @Override
            public void pickExportDir(Uri initial) {
                mPickExportDir.launch(initial);
            }

            @Override
            public void pickImportFile() {
                mPickImportFile.launch(new String[]{"application/zip", "application/octet-stream", "*/*"});
            }

            @Override
            public void onChainFinished() {
                // A finished export/import closes the whole chain: info dialog → panel → this page.
                activity.finish();
            }
        });
        mPanel.show();
    }

    private void onExportDirPicked(Uri uri) {
        if (uri == null)
            return;
        if (mPanel != null && mPanel.isShowing())
            mPanel.onDirPicked(uri);
        else
            ShiroikumaExport.storeDir(requireContext(), uri);
        refreshDirRow();
        refreshLastExportRow();
    }

    private void onImportFilePicked(Uri uri) {
        if (uri != null && mPanel != null && mPanel.isShowing())
            mPanel.onImportFilePicked(uri);
    }

    // ---- Maintenance --------------------------------------------------------------------------------

    private void fillMaintenance(ShiroikumaSectionCategory section) {
        ShiroikumaActionPreference order = action("reset_order", R.string.shiroikuma_ui_reset_order, R.string.shiroikuma_ui_reset_order_desc, false, false, false);
        order.setOnPreferenceClickListener(p -> {
            ShiroikumaPageState.resetOrder(requireContext());
            build();
            refreshDirRow();
            refreshLastExportRow();
            return true;
        });
        section.addPreference(order);

        ShiroikumaActionPreference colors = action("reset_colors", R.string.shiroikuma_ui_reset_colors, R.string.shiroikuma_ui_reset_colors_desc, false, false, true);
        colors.setOnPreferenceClickListener(p -> {
            final Activity activity = getActivity();
            if (activity == null) return true;
            new ShiroikumaDialogs(activity).confirmDestructive(
                    getString(R.string.shiroikuma_ui_reset_colors_title),
                    getString(R.string.shiroikuma_ui_reset_colors_msg),
                    getString(R.string.shiroikuma_ui_reset_colors_action),
                    () -> {
                        resetColors(activity);
                        build();
                        refreshDirRow();
                        refreshLastExportRow();
                        repaint();
                        ShiroikumaToast.makeText(activity, R.string.shiroikuma_ui_reset_colors_done, android.widget.Toast.LENGTH_SHORT).show();
                    });
            return true;
        });
        section.addPreference(colors);

        ShiroikumaPreference hint = plain("reset_hint", R.string.shiroikuma_ui_reset_hint, 1);
        hint.setSelectable(false);
        section.addPreference(hint);
    }
}
