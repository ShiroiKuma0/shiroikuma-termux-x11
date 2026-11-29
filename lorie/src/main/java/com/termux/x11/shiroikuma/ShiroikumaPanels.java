package com.termux.x11.shiroikuma;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import static com.termux.x11.shiroikuma.ShiroikumaTheme.*;

/**
 * shiroikuma-termux-x11 (Phase 4): the house dialog vocabulary, ported from raikidoban's
 * {@code ExportImportPanel} helpers so the Export / Import panel of Phase 4b can reuse it as is.
 *
 * <p>A dialog we build is a transparent-window {@link AlertDialog} whose content is ONE bordered
 * rounded box ({@link #panelBackground}: the Dialogs section's background, border colour/width and
 * corner radius), yellow text, and pill buttons — never filled: {@link #mainPill} for the one
 * action the dialog is for (3 dp frame, bold), {@link #pill} for every other (1.25 dp, normal);
 * corner 50 dp, dialog ground, translucent ripple, no all-caps, {@code minWidth 0}.
 * {@link #styleAlertDialog} retrofits the same look onto an AppCompat AlertDialog built with
 * {@code setTitle/setMessage/set*Button} — after {@code show()}, because the buttons exist only then.
 */
public final class ShiroikumaPanels {

    private ShiroikumaPanels() {
    }

    public static int dp(@NonNull Context context, float v) {
        return Math.round(v * context.getResources().getDisplayMetrics().density);
    }

    // ---- building blocks ------------------------------------------------------------------------

    /** The bordered rounded panel every surface of our dialogs is drawn on: 2 dp frame, 16 dp corners. */
    @NonNull
    public static GradientDrawable panelBackground(@NonNull Context context) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color(context, DIALOG_BG));
        bg.setStroke(Math.max(1, dp(context, 2)), color(context, DIALOG_BORDER_COLOR));
        bg.setCornerRadius(dp(context, 16));
        return bg;
    }

    /** A smaller bordered box inside a panel (the directory box): 2 dp stroke in {@code stroke}, 10 dp corners. */
    @NonNull
    public static GradientDrawable boxBackground(@NonNull Context context, int stroke) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color(context, DIALOG_BG));
        bg.setStroke(Math.max(1, dp(context, 2)), stroke);
        bg.setCornerRadius(dp(context, 10));
        return bg;
    }

    /** A vertical box on the panel background with the usual padding. */
    @NonNull
    public static LinearLayout box(@NonNull Context context) {
        LinearLayout box = new LinearLayout(context);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(context, 22), dp(context, 20), dp(context, 22), dp(context, 16));
        box.setBackground(panelBackground(context));
        return box;
    }

    @NonNull
    public static TextView text(@NonNull Context context, @Nullable CharSequence s, int sizeSp, int color, boolean bold) {
        TextView tv = new TextView(context);
        tv.setText(s);
        tv.setTextColor(color);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        if (bold) tv.setTypeface(tv.getTypeface(), Typeface.BOLD);
        return tv;
    }

    /** Title (19 sp bold, dialog title colour) + body (14 sp, dialog text colour) in a box. */
    @NonNull
    public static LinearLayout infoBox(@NonNull Context context, @Nullable CharSequence title, @Nullable CharSequence body) {
        LinearLayout box = box(context);
        if (title != null) box.addView(text(context, title, 19, color(context, DIALOG_TITLE), true));
        if (body != null) {
            TextView bodyView = text(context, body, 14, color(context, DIALOG_TEXT), false);
            bodyView.setPadding(0, title != null ? dp(context, 10) : 0, 0, 0);
            box.addView(bodyView);
        }
        return box;
    }

    @NonNull
    public static View divider(@NonNull Context context, int topGapDp) {
        View v = new View(context);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(context, 1)));
        lp.topMargin = dp(context, topGapDp);
        v.setLayoutParams(lp);
        v.setBackgroundColor(color(context, DIALOG_BORDER_COLOR));
        v.setAlpha(0.4f);
        return v;
    }

    /** An ArcaneChat-style round pill: dialog fill, thin stroke and text in the button colour, ripple. */
    @NonNull
    public static Button pill(@NonNull Context context, @Nullable CharSequence label, @Nullable View.OnClickListener onClick) {
        return pill(context, label, false, onClick);
    }

    /** The main action of a dialog: the same pill, told apart by weight only — 3 dp frame, bold. */
    @NonNull
    public static Button mainPill(@NonNull Context context, @Nullable CharSequence label, @Nullable View.OnClickListener onClick) {
        return pill(context, label, true, onClick);
    }

    /** A dialog action that removes something: the same pill, frame and label in the delete red. */
    @NonNull
    public static Button dangerPill(@NonNull Context context, @Nullable CharSequence label, boolean main, @Nullable View.OnClickListener onClick) {
        Button b = pill(context, label, main, onClick);
        stylePill(b, main, color(context, MENU_DELETE), color(context, MENU_DELETE));
        return b;
    }

    @NonNull
    private static Button pill(@NonNull Context context, @Nullable CharSequence label, boolean main, @Nullable View.OnClickListener onClick) {
        Button b = new Button(context);
        b.setText(label);
        stylePill(b, main, color(context, DIALOG_BUTTON), color(context, DIALOG_BUTTON_TEXT));
        b.setPadding(dp(context, 20), dp(context, 8), dp(context, 20), dp(context, 8));
        b.setOnClickListener(onClick);
        b.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return b;
    }

    /** Turns any button into an outlined pill: 3 dp and bold when {@code main}, else 1.25 dp; never filled. */
    public static void stylePill(@NonNull Button b, boolean main, int frame, int label) {
        Context context = b.getContext();
        b.setAllCaps(false);
        b.setTextColor(new ColorStateList(new int[][]{{-android.R.attr.state_enabled}, {}}, new int[]{disabled(label), label}));
        b.setTypeface(Typeface.DEFAULT, main ? Typeface.BOLD : Typeface.NORMAL);
        b.setBackground(ShiroikumaRows.pill(context, frame, main));
        b.setStateListAnimator(null);
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setMinHeight(0);
        b.setMinimumHeight(0);
    }

    /** A selection mark in the dialog colours (「Never show again」). */
    @NonNull
    public static CheckBox checkBox(@NonNull Context context, @Nullable CharSequence label) {
        CheckBox cb = new CheckBox(context);
        cb.setText(label);
        cb.setTextColor(color(context, DIALOG_TEXT));
        cb.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        cb.setButtonTintList(new ColorStateList(new int[][]{{android.R.attr.state_checked}, {}}, new int[]{color(context, CHECK_ON), color(context, CHECK_OFF)}));
        cb.setPadding(dp(context, 8), dp(context, 7), 0, dp(context, 7));
        return cb;
    }

    /** A right-aligned button row (16 dp above) — add pills to it in order. */
    @NonNull
    public static LinearLayout buttonRow(@NonNull Context context) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(context, 16), 0, 0);
        return row;
    }

    /** 8 dp gap between pills. */
    public static void addPill(@NonNull LinearLayout row, @NonNull Button pill) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        if (row.getChildCount() > 0) lp.setMarginStart(dp(row.getContext(), 8));
        row.addView(pill, lp);
    }

    // ---- dialogs -------------------------------------------------------------------------------

    /**
     * A transparent-window dialog around {@code content} (which carries its own panel background),
     * scrollable, 10 dp off the window edge. Not yet shown.
     */
    @NonNull
    public static AlertDialog panel(@NonNull Activity activity, @NonNull View content, boolean cancelable) {
        ScrollView scroll = new ScrollView(activity);
        int m = dp(activity, 10);
        scroll.setPadding(m, m, m, m);
        scroll.setClipToPadding(false);
        scroll.addView(content, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        AlertDialog dialog = new AlertDialog.Builder(activity).setView(scroll).create();
        dialog.setCancelable(cancelable);
        dialog.setCanceledOnTouchOutside(cancelable);
        transparentWindow(dialog);
        return dialog;
    }

    public static void transparentWindow(@NonNull AlertDialog dialog) {
        Window window = dialog.getWindow();
        if (window != null) window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
    }

    /** Title, body, one OK pill right-aligned; {@code onOk} runs after dismissal (may be null). */
    @NonNull
    public static AlertDialog infoDialog(@NonNull Activity activity, @Nullable CharSequence title, @Nullable CharSequence body,
                                         boolean cancelable, @Nullable Runnable onOk) {
        LinearLayout box = infoBox(activity, title, body);
        final AlertDialog dialog = panel(activity, box, cancelable);
        LinearLayout buttons = buttonRow(activity);
        addPill(buttons, mainPill(activity, activity.getString(android.R.string.ok), v -> {
            dialog.dismiss();
            if (onOk != null) onOk.run();
        }));
        box.addView(buttons);
        dialog.show();
        return dialog;
    }

    /** Title, body, Cancel + one action pill; {@code onConfirm} runs after dismissal. */
    @NonNull
    public static AlertDialog confirmDialog(@NonNull Activity activity, @Nullable CharSequence title, @Nullable CharSequence body,
                                            @NonNull CharSequence action, @NonNull Runnable onConfirm) {
        LinearLayout box = infoBox(activity, title, body);
        final AlertDialog dialog = panel(activity, box, true);
        LinearLayout buttons = buttonRow(activity);
        addPill(buttons, pill(activity, activity.getString(android.R.string.cancel), v -> dialog.dismiss()));
        addPill(buttons, mainPill(activity, action, v -> {
            dialog.dismiss();
            onConfirm.run();
        }));
        box.addView(buttons);
        dialog.show();
        return dialog;
    }

    public interface Callback<T> {
        void call(T value);
    }
}
