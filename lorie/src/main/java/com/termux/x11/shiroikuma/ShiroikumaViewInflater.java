package com.termux.x11.shiroikuma;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Keep;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatViewInflater;
import androidx.appcompat.widget.AppCompatButton;
import androidx.appcompat.widget.AppCompatCheckedTextView;
import androidx.appcompat.widget.AppCompatEditText;
import androidx.appcompat.widget.AppCompatTextView;

/**
 * shiroikuma-termux-x11: the {@code viewInflaterClass} of the {@code ShiroikumaSkin} overlay, which
 * {@link ShiroikumaSkin} lays over the theme of upstream's activities. Every text view, button,
 * text field and choice row they inflate — in their own layouts and in every dialog they show,
 * AppCompat's and the platform's alike, since a dialog's inflater is cloned from its activity's —
 * is made here, and reports to {@link ShiroikumaSkin#attached} when it joins a window. That is the
 * one place a stock dialog can be dressed without touching the line that builds it.
 */
@Keep
public class ShiroikumaViewInflater extends AppCompatViewInflater {

    private static final View.OnAttachStateChangeListener WATCH = new View.OnAttachStateChangeListener() {
        @Override
        public void onViewAttachedToWindow(@NonNull View v) {
            try {
                ShiroikumaSkin.attached(v);
            } catch (RuntimeException e) {
                android.util.Log.e("ShiroikumaSkin", "dress", e);
            }
        }

        @Override
        public void onViewDetachedFromWindow(@NonNull View v) {
        }
    };

    private static <T extends View> T watch(T view) {
        view.addOnAttachStateChangeListener(WATCH);
        return view;
    }

    @NonNull
    @Override
    protected AppCompatTextView createTextView(Context context, AttributeSet attrs) {
        return watch(super.createTextView(context, attrs));
    }

    @NonNull
    @Override
    protected AppCompatButton createButton(Context context, AttributeSet attrs) {
        return watch(super.createButton(context, attrs));
    }

    @NonNull
    @Override
    protected AppCompatEditText createEditText(Context context, AttributeSet attrs) {
        return watch(super.createEditText(context, attrs));
    }

    @NonNull
    @Override
    protected AppCompatCheckedTextView createCheckedTextView(Context context, AttributeSet attrs) {
        return watch(super.createCheckedTextView(context, attrs));
    }
}
