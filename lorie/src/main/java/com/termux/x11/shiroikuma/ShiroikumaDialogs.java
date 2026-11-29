package com.termux.x11.shiroikuma;

import android.app.Activity;
import androidx.appcompat.app.AlertDialog;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;

import static com.termux.x11.shiroikuma.ShiroikumaTheme.*;

/**
 * shiroikuma-termux-x11: the dialogs of the Export / Import panel and of the UI page, bound to one
 * activity. Every one is a transparent window around one bordered panel; every colour comes from
 * the dialog roles and every button is an outlined pill ({@link ShiroikumaPanels} draws them).
 */
public final class ShiroikumaDialogs {

    private final Activity activity;

    public ShiroikumaDialogs(Activity activity) {
        this.activity = activity;
    }

    public int dp(float v) {
        return ShiroikumaPanels.dp(activity, v);
    }

    /** The colour of dialog text. */
    public int ink() {
        return color(activity, DIALOG_TEXT);
    }

    /** The warning colour of the page ("not set", a failed step). */
    public int warn() {
        return color(activity, PAGE_WARNING);
    }

    // ---- ready-made dialogs ---------------------------------------------------------------------

    /** Title, body, one OK pill. {@code onOk} runs after the dialog is dismissed. */
    public AlertDialog info(String title, String body, boolean cancelable, Runnable onOk) {
        return ShiroikumaPanels.infoDialog(activity, title, body, cancelable, onOk);
    }

    /** Title, body, Cancel + one main action pill. */
    public AlertDialog confirm(String title, String body, String action, Runnable onAction) {
        return ShiroikumaPanels.confirmDialog(activity, title, body, action, onAction);
    }

    /** Title, body, Cancel + one main pill in the delete red: the action removes something. */
    public AlertDialog confirmDestructive(String title, String body, String action, Runnable onAction) {
        LinearLayout box = infoBox(title, body);
        final AlertDialog dialog = boxDialog(box, true);
        LinearLayout buttons = buttonRow();
        ShiroikumaPanels.addPill(buttons, pill(activity.getString(android.R.string.cancel), v -> dialog.dismiss()));
        ShiroikumaPanels.addPill(buttons, ShiroikumaPanels.dangerPill(activity, action, true, v -> {
            dialog.dismiss();
            onAction.run();
        }));
        box.addView(buttons);
        dialog.show();
        return dialog;
    }

    public interface OnPick {
        void pick(int index);
    }

    /** A title over an action list — every row a full-width outlined pill with its icon — and a Cancel pill. */
    public AlertDialog list(String title, List<CharSequence> labels, int icon, OnPick onPick) {
        LinearLayout box = ShiroikumaPanels.infoBox(activity, title, null);
        final AlertDialog dialog = boxDialog(box, true);
        for (int i = 0; i < labels.size(); i++) {
            final int index = i;
            TextView row = text(labels.get(i), 16, ink(), false);
            row.setPaddingRelative(dp(14), dp(10), dp(14), dp(10));
            row.setBackground(ShiroikumaRows.pill(activity, color(activity, DIALOG_ROW_FRAME), false));
            ShiroikumaRows.labelIcon(row, icon, color(activity, MENU_ICON_SHARE), false, 0, 18);
            row.setOnClickListener(v -> {
                dialog.dismiss();
                onPick.pick(index);
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dp(i == 0 ? 12 : 6);
            box.addView(row, lp);
        }
        LinearLayout buttons = buttonRow();
        ShiroikumaPanels.addPill(buttons, pill(activity.getString(android.R.string.cancel), v -> dialog.dismiss()));
        box.addView(buttons);
        dialog.show();
        return dialog;
    }

    // ---- building blocks ------------------------------------------------------------------------

    public LinearLayout infoBox(String title, String body) {
        return ShiroikumaPanels.infoBox(activity, title, body);
    }

    /** A dialog whose only content is {@code content}, scrollable, on a transparent window. Not yet shown. */
    public AlertDialog boxDialog(View content, boolean cancelable) {
        return ShiroikumaPanels.panel(activity, content, cancelable);
    }

    public void transparentWindow(AlertDialog dialog) {
        ShiroikumaPanels.transparentWindow(dialog);
    }

    public LinearLayout buttonRow() {
        return ShiroikumaPanels.buttonRow(activity);
    }

    public GradientDrawable panelBackground() {
        return ShiroikumaPanels.panelBackground(activity);
    }

    public GradientDrawable boxBackground(int stroke) {
        return ShiroikumaPanels.boxBackground(activity, stroke);
    }

    public TextView text(CharSequence s, int sizeSp, int color, boolean bold) {
        return ShiroikumaPanels.text(activity, s, sizeSp, color, bold);
    }

    /** A selection mark (a check box that chooses an entry), in its own roles. */
    public CheckBox checkbox(String label, boolean bold, int indent) {
        CheckBox cb = new CheckBox(activity);
        cb.setText(label);
        cb.setTextColor(ink());
        cb.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        if (bold)
            cb.setTypeface(cb.getTypeface(), Typeface.BOLD);
        cb.setButtonTintList(new ColorStateList(new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{color(activity, CHECK_ON), color(activity, CHECK_OFF)}));
        cb.setPadding(dp(8) + indent, dp(7), 0, dp(7));
        return cb;
    }

    public View divider(int topGap) {
        return ShiroikumaPanels.divider(activity, topGap);
    }

    /** A regular pill: 1.25 dp frame, normal weight. */
    public Button pill(String label, View.OnClickListener onClick) {
        return ShiroikumaPanels.pill(activity, label, onClick);
    }

    /** The main action of its block: 3 dp frame, bold. */
    public Button mainPill(String label, View.OnClickListener onClick) {
        return ShiroikumaPanels.mainPill(activity, label, onClick);
    }
}
