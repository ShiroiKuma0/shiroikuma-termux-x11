package com.termux.x11.shiroikuma;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import static com.termux.x11.shiroikuma.ShiroikumaTheme.*;

/**
 * shiroikuma-termux-x11: a drop-in for {@link Toast#makeText} in the family look — a framed panel
 * in the toast ground with the toast text inside, from the three toast roles. The toast is made by
 * the platform call and then given a view drawn in code; the sharedUid flavour targets SDK 28, so
 * the platform shows a toast with a view of its own wherever the app is. A text upstream wrote as
 * a literal is shown in the app's language ({@link ShiroikumaSkin#localized}).
 */
public final class ShiroikumaToast {

    private ShiroikumaToast() {
    }

    @NonNull
    public static Toast makeText(@NonNull Context context, int resId, int duration) {
        return makeText(context, context.getText(resId), duration);
    }

    @NonNull
    @SuppressWarnings("deprecation") // setView: allowed for an app that targets SDK 28
    public static Toast makeText(@NonNull Context context, @Nullable CharSequence text, int duration) {
        CharSequence shown = ShiroikumaSkin.localized(context, text);
        Toast toast = Toast.makeText(context, shown, duration);
        try {
            float d = context.getResources().getDisplayMetrics().density;
            TextView view = new TextView(context);
            view.setText(shown);
            view.setTextColor(color(context, TOAST_TEXT));
            view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            view.setGravity(Gravity.CENTER);
            view.setPadding(Math.round(20 * d), Math.round(10 * d), Math.round(20 * d), Math.round(10 * d));
            GradientDrawable panel = new GradientDrawable();
            panel.setColor(color(context, TOAST_BG));
            panel.setStroke(Math.max(1, Math.round(1.25f * d)), color(context, TOAST_FRAME));
            panel.setCornerRadius(22 * d);
            view.setBackground(panel);
            toast.setView(view);
        } catch (RuntimeException e) {
            // the stock toast, already carrying the text
        }
        return toast;
    }
}
