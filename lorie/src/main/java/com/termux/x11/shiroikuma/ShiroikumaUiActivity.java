package com.termux.x11.shiroikuma;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.termux.x11.R;

/**
 * Host of the 白い熊 Termux X11 UI page: a toolbar over {@link ShiroikumaUiFragment}. Reached from
 * the launcher's static shortcut, from a long-press on the PREFERENCES key (the extra-keys bar's
 * gear and the not-connected screen's button), and from the first row of upstream's Preferences
 * screen.
 *
 * <p>Neither its layout nor its theme carries a colour: ground, toolbar and system bars are painted
 * here from their roles, the rows by {@link ShiroikumaRows}. In the sharedUid flavour this activity
 * runs in Termux's process like every other component, which is what lets an import's committed
 * preferences be seen at once by the X window.
 */
public class ShiroikumaUiActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shiroikuma_ui);

        Toolbar toolbar = findViewById(R.id.shiroikuma_toolbar);
        setSupportActionBar(toolbar);
        ActionBar bar = getSupportActionBar();
        if (bar != null) {
            bar.setDisplayHomeAsUpEnabled(true);
            bar.setTitle(R.string.shiroikuma_ui_title);
        }
        applyPageColors();

        if (savedInstanceState == null)
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.shiroikuma_fragment, new ShiroikumaUiFragment())
                    .commit();
    }

    /** Ground, toolbar and system bars from their roles; called again whenever a colour changes. */
    public void applyPageColors() {
        View root = findViewById(R.id.shiroikuma_root);
        if (root != null)
            root.setBackgroundColor(ShiroikumaTheme.color(this, ShiroikumaTheme.PAGE_BG));
        getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(ShiroikumaTheme.color(this, ShiroikumaTheme.PAGE_BG)));
        Toolbar toolbar = findViewById(R.id.shiroikuma_toolbar);
        if (toolbar != null)
            ShiroikumaSkin.toolbar(toolbar);
        ShiroikumaSkin.bars(getWindow());
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
