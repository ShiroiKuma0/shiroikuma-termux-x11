#!/usr/bin/env python3
"""shiroikuma-termux-x11: the fork's own strings, English and Japanese, from ONE table.

Writes lorie/src/main/res/values/shiroikuma_strings.xml, values-ja/shiroikuma_strings.xml,
values/shiroikuma_arrays.xml and values-ja/shiroikuma_arrays.xml. A string without a Japanese
text stops the run, so the two files cannot drift apart. Run from the repository root:

    python3 tools/shiroikuma/gen_strings.py

Upstream's own strings are translated by hand in values-ja/strings.xml and values-ja/arrays.xml;
tools/shiroikuma/check_ja.py compares every key set.
"""
import sys
from xml.sax.saxutils import escape

RES = 'lorie/src/main/res'
NAME = '白い熊 Termux X11'

# (key, English, Japanese) — Japanese None = not translatable (a brand name, a format)
S = [
    ('#', 'The page', None),
    ('shiroikuma_ui_title', NAME + ' UI', None),
    ('shiroikuma_ui_shortcut_short', NAME + ' UI', None),
    ('shiroikuma_ui_shortcut_long', NAME + ' UI — Export / Import', NAME + ' UI — エクスポート／インポート'),
    ('shiroikuma_ui_app_settings', 'App settings', 'アプリの設定'),
    ('shiroikuma_ui_app_settings_desc', 'Display, pointer, keyboard and extra keys — the app’s own preferences.', '画面、ポインター、キーボード、追加キーなど、アプリ本体の設定です。'),
    ('shiroikuma_ui_section_language', 'App language', 'アプリの言語'),
    ('shiroikuma_ui_section_eim', 'Export / Import', 'エクスポート／インポート'),
    ('shiroikuma_ui_section_screen', 'Not-connected screen', '未接続の画面'),
    ('shiroikuma_ui_section_buttons', 'Buttons', 'ボタン'),
    ('shiroikuma_ui_section_prefs', 'Preferences screen', '設定画面'),
    ('shiroikuma_ui_section_dialogs', 'Dialogs', 'ダイアログ'),
    ('shiroikuma_ui_section_switches', 'Switches and marks', 'スイッチと選択の印'),
    ('shiroikuma_ui_section_keys', 'Extra keys and overlays', '追加キーと重ね表示'),
    ('shiroikuma_ui_section_toasts', 'Toasts', 'トースト'),
    ('shiroikuma_ui_section_bars', 'Bars', 'バー'),
    ('shiroikuma_ui_section_page', 'This page', 'このページ'),
    ('shiroikuma_ui_section_maintenance', 'Maintenance', '保守'),

    ('#', 'App language', None),
    ('shiroikuma_lang_row', 'Language: %1$s', '言語: %1$s'),
    ('shiroikuma_lang_row_desc', 'The language of this app only. Termux and the X applications keep theirs.', 'このアプリだけの言語です。Termux と X のアプリケーションの言語は変わりません。'),
    ('shiroikuma_lang_system', 'System default', 'システムの既定'),

    ('#', 'Colour rows, the picker, Maintenance', None),
    ('shiroikuma_ui_pick_colour', 'Pick a colour', '色を選ぶ'),
    ('shiroikuma_ui_colour_reset_done', 'Back to the default colour.', '既定の色に戻しました。'),
    ('shiroikuma_ui_reset_order', 'Reset section order', 'セクションの並びを元に戻す'),
    ('shiroikuma_ui_reset_order_desc', 'Puts the sections of this page back in their original order. Which ones are open stays as it is.', 'このページのセクションを元の順番に戻します。開いているセクションはそのままです。'),
    ('shiroikuma_ui_reset_colors', 'Reset all colours', 'すべての色を元に戻す'),
    ('shiroikuma_ui_reset_colors_desc', 'Every colour on this page goes back to its default. The language, the section order and the app’s own preferences are left alone.', 'このページのすべての色を既定に戻します。言語、セクションの並び、アプリ本体の設定は変わりません。'),
    ('shiroikuma_ui_reset_colors_title', 'Reset all colours?', 'すべての色を元に戻しますか？'),
    ('shiroikuma_ui_reset_colors_msg', 'Every colour you have set here is discarded. This cannot be undone.', 'ここで設定した色はすべて破棄されます。元に戻すことはできません。'),
    ('shiroikuma_ui_reset_colors_action', 'Reset', '元に戻す'),
    ('shiroikuma_ui_reset_colors_done', 'All colours are back to their defaults.', 'すべての色を既定に戻しました。'),
    ('shiroikuma_ui_reset_hint', 'Long-press a colour row to put that one colour back to its default.', '色の行を長押しすると、その色だけを既定に戻せます。'),

    ('#', 'Sub-headings inside the colour sections', None),
    ('shiroikuma_group_stall', '“X server stalled” notice', '「Xサーバー停止中」の表示'),
    ('shiroikuma_group_marks', 'Check boxes and radio buttons', 'チェックボックスとラジオボタン'),
    ('shiroikuma_group_sliders', 'Sliders', 'スライダー'),
    ('shiroikuma_group_input', 'Text-input page of the bar', 'バーの文字入力ページ'),
    ('shiroikuma_group_mouse', 'Mouse buttons over the picture', '画面上のマウスボタン'),
    ('shiroikuma_group_row_icons', 'Row icons, by what the row does', '行のアイコン（行の働きごと）'),
    ('shiroikuma_group_section_icons', 'Section icons of this page', 'このページのセクションアイコン'),

    ('#', 'Colour roles', None),
    ('shiroikuma_role_screen_bg', 'Ground', '背景'),
    ('shiroikuma_role_screen_text', '“Not connected” text', '「未接続」の文字'),
    ('shiroikuma_role_screen_logo', 'X mark', 'X のマーク'),
    ('shiroikuma_role_screen_button_frame', 'Button ring', 'ボタンの輪'),
    ('shiroikuma_role_screen_button_icon', 'Button glyph', 'ボタンの記号'),
    ('shiroikuma_role_stall_bg', 'Ground', '背景'),
    ('shiroikuma_role_stall_frame', 'Frame', '枠'),
    ('shiroikuma_role_stall_text', 'Text', '文字'),
    ('shiroikuma_role_pill_frame', 'Button frame', 'ボタンの枠'),
    ('shiroikuma_role_pill_text', 'Button label', 'ボタンの文字'),
    ('shiroikuma_role_delete', 'A button that deletes or resets', '削除・リセットのボタン'),
    ('shiroikuma_role_prefs_bg', 'Ground', '背景'),
    ('shiroikuma_role_prefs_label', 'Row label', '行の見出し'),
    ('shiroikuma_role_prefs_note', 'Row description', '行の説明'),
    ('shiroikuma_role_prefs_warning', 'Warning', '警告'),
    ('shiroikuma_role_prefs_divider', 'Dividers', '区切り線'),
    ('shiroikuma_role_dialog_bg', 'Ground', '背景'),
    ('shiroikuma_role_dialog_frame', 'Frame', '枠'),
    ('shiroikuma_role_dialog_title', 'Title', 'タイトル'),
    ('shiroikuma_role_dialog_text', 'Text', '本文'),
    ('shiroikuma_role_dialog_button', 'Button frame', 'ボタンの枠'),
    ('shiroikuma_role_dialog_button_text', 'Button label', 'ボタンの文字'),
    ('shiroikuma_role_dialog_field_text', 'Text field, text', '入力欄の文字'),
    ('shiroikuma_role_dialog_field_line', 'Text field, line', '入力欄の線'),
    ('shiroikuma_role_dialog_row_frame', 'Frame of a list row', '一覧の行の枠'),
    ('shiroikuma_role_switch_on', 'Switch, on', 'スイッチ（オン）'),
    ('shiroikuma_role_switch_off', 'Switch, off', 'スイッチ（オフ）'),
    ('shiroikuma_role_check_on', 'Mark, chosen', '印（選択）'),
    ('shiroikuma_role_check_off', 'Mark, not chosen', '印（未選択）'),
    ('shiroikuma_role_slider', 'Slider', 'スライダー'),
    ('shiroikuma_role_slider_track', 'Slider track', 'スライダーの軌道'),
    ('shiroikuma_role_keys_bg', 'Key ground', 'キーの背景'),
    ('shiroikuma_role_keys_text', 'Key label', 'キーの文字'),
    ('shiroikuma_role_keys_active_bg', 'Pressed key, ground', '押したキーの背景'),
    ('shiroikuma_role_keys_active_text', 'Active key, label', '有効なキーの文字'),
    ('shiroikuma_role_input_text', 'Text', '文字'),
    ('shiroikuma_role_input_line', 'Line and selection', '線と選択範囲'),
    ('shiroikuma_role_mouse_bg', 'Ground', '背景'),
    ('shiroikuma_role_mouse_text', 'Frame and label', '枠と文字'),
    ('shiroikuma_role_toast_bg', 'Ground', '背景'),
    ('shiroikuma_role_toast_frame', 'Frame', '枠'),
    ('shiroikuma_role_toast_text', 'Text', '文字'),
    ('shiroikuma_role_toolbar_bg', 'Top bar, ground', '上部バーの背景'),
    ('shiroikuma_role_toolbar_text', 'Top bar, title', '上部バーのタイトル'),
    ('shiroikuma_role_toolbar_icon', 'Top bar, back arrow', '上部バーの戻る矢印'),
    ('shiroikuma_role_statusbar_bg', 'Status bar', 'ステータスバー'),
    ('shiroikuma_role_navbar_bg', 'Navigation bar', 'ナビゲーションバー'),
    ('shiroikuma_role_page_bg', 'Ground', '背景'),
    ('shiroikuma_role_page_heading', 'Section heading', 'セクションの見出し'),
    ('shiroikuma_role_page_label', 'Row label', '行の見出し'),
    ('shiroikuma_role_page_note', 'Description and left rule', '説明と左の線'),
    ('shiroikuma_role_page_value', 'Value', '値'),
    ('shiroikuma_role_page_divider', 'Line between sections', 'セクションの間の線'),
    ('shiroikuma_role_page_warning', 'Warning', '警告'),
    ('shiroikuma_role_chip_frame', 'Chip frame', 'チップの枠'),
    ('shiroikuma_role_chip_text', 'Chip label', 'チップの文字'),
    ('shiroikuma_role_swatch_frame', 'Swatch frame', '色見本の枠'),
    ('shiroikuma_role_icon_view', 'Opens, shows, sets', '開く・表示・設定'),
    ('shiroikuma_role_icon_connect', 'Connects, runs, resets', '接続・実行・リセット'),
    ('shiroikuma_role_icon_share', 'Copies, shares, exports', 'コピー・共有・エクスポート'),
    ('shiroikuma_role_icon_contact', 'About a person', '人に関するもの'),
    ('shiroikuma_role_icon_block', 'Blocks, locks, keeps secret', '遮断・ロック・秘密'),
    ('shiroikuma_role_section_base', 'The base: the app and its settings', '基本（アプリとその設定）'),
    ('shiroikuma_role_section_controls', 'Controls: what you operate', '操作するもの'),
    ('shiroikuma_role_section_words', 'Words, written and read', '言葉（書く・読む）'),
    ('shiroikuma_role_section_frame', 'The frame and its boxes', '枠組みとその箱'),
    ('shiroikuma_role_section_reach', 'Reaching out: asks, offers, hands over', '働きかけ（尋ねる・渡す）'),
    ('shiroikuma_role_section_warning', 'Warning', '警告'),
    ('shiroikuma_role_section_flash', 'A brief flash', '一瞬の表示'),

    ('#', 'Texts upstream wrote as literals in its code, shown through ShiroikumaSkin.localized', None),
    ('shiroikuma_x_permission_denied', 'Permission denied', '権限がありません'),
    ('shiroikuma_x_secure_settings', 'Android requires WRITE_SECURE_SETTINGS permission to start accessibility service automatically.\\nPlease, launch this command using ADB:\\nadb shell pm grant %1$s android.permission.WRITE_SECURE_SETTINGS', 'ユーザー補助サービスを自動で開始するには、Android の WRITE_SECURE_SETTINGS 権限が必要です。\\nADB で次のコマンドを実行してください:\\nadb shell pm grant %1$s android.permission.WRITE_SECURE_SETTINGS'),
    ('shiroikuma_x_reset', 'Reset', 'リセット'),
    ('shiroikuma_x_copied', 'Copied to clipboard', 'クリップボードにコピーしました'),
    ('shiroikuma_x_wrong_resolution', 'Wrong resolution format', '解像度の書式が正しくありません'),
    ('shiroikuma_x_no_default_keys', 'Can\\\'t create default extra keys', '既定の追加キーを作成できません'),
    ('shiroikuma_x_bad_keys', 'Could not load and set the \\"extra-keys\\" property from the properties file: %1$s', '設定ファイルの「extra-keys」を読み込めませんでした: %1$s'),

    ('#', 'Export / Import section', None),
    ('shiroikuma_eim_entry', 'Export / Import…', 'エクスポート／インポート…'),
    ('shiroikuma_eim_entry_desc', 'Back up every preference of this app to one .zip, and restore it.', 'このアプリのすべての設定を一つの .zip に保存し、そこから復元します。'),
    ('shiroikuma_eim_dir', 'Export directory', 'エクスポート先ディレクトリ'),
    ('shiroikuma_eim_dir_unset', 'not set', '未設定'),
    ('shiroikuma_eim_dir_unset_long', 'Not set — tap to choose a directory', '未設定 — タップしてディレクトリを選択'),
    ('shiroikuma_eim_dir_regrant', 'Access lost with the install — tap to choose it again', 'インストールでアクセス権が失われました — タップして選び直してください'),
    ('shiroikuma_eim_last', 'Last export', '前回のエクスポート'),
    ('shiroikuma_eim_last_none', 'none', 'なし'),
    ('shiroikuma_eim_last_nodir', 'no directory', 'ディレクトリなし'),
    ('shiroikuma_eim_last_value', '%1$s · %2$s', None),

    ('#', 'The panel', None),
    ('shiroikuma_eim_title', 'Export / Import', 'エクスポート／インポート'),
    ('shiroikuma_eim_desc', 'Tick what to carry, then export it as a single .zip — or import one and restore just those parts.', '対象を選んで一つの .zip にエクスポートするか、.zip をインポートして選んだ部分だけを復元します。'),
    ('shiroikuma_eim_dir_caption', 'Export directory (tap to choose)', 'エクスポート先ディレクトリ（タップして選択）'),
    ('shiroikuma_eim_warn_nodir', 'No export directory set.', 'エクスポート先ディレクトリが設定されていません。'),
    ('shiroikuma_eim_warn_regrant', 'The export directory has to be chosen again.', 'エクスポート先ディレクトリを選び直す必要があります。'),
    ('shiroikuma_eim_warn_none', 'No export in this directory yet.', 'このディレクトリにはまだエクスポートがありません。'),
    ('shiroikuma_eim_last_line', 'Last export: %1$s', '前回のエクスポート: %1$s'),
    ('shiroikuma_eim_select_all', '全選択', None),  # the panel's own term, the same in both languages
    ('shiroikuma_eim_export', 'Export', 'エクスポート'),
    ('shiroikuma_eim_import', 'Import', 'インポート'),
    ('shiroikuma_eim_none_selected', 'No categories selected.', '項目が選択されていません。'),
    ('shiroikuma_eim_pick_backup', 'Choose a backup', 'バックアップを選択'),
    ('shiroikuma_eim_browse', 'Browse…', '参照…'),
    ('shiroikuma_eim_export_done_title', 'Export finished', 'エクスポート完了'),
    ('shiroikuma_eim_export_done_body', 'Written to:\\n%1$s\\n\\n%2$s · %3$d categories', '保存先:\\n%1$s\\n\\n%2$s · %3$d 項目'),
    ('shiroikuma_eim_export_fail_title', 'Export failed', 'エクスポート失敗'),
    ('shiroikuma_eim_export_fail', 'Export failed: %1$s', 'エクスポートに失敗しました: %1$s'),
    ('shiroikuma_eim_import_done_title', 'Import finished', 'インポート完了'),
    ('shiroikuma_eim_import_fail_title', 'Import failed', 'インポート失敗'),
    ('shiroikuma_eim_import_fail', 'Import failed: %1$s', 'インポートに失敗しました: %1$s'),
    ('shiroikuma_eim_import_none', 'Not a ' + NAME + ' export.', NAME + ' のエクスポートではありません。'),
    ('shiroikuma_eim_import_nothing', 'Nothing to restore.', '復元するものがありません。'),
    ('shiroikuma_eim_restart_hint', 'Restart the X window to apply every restored preference.', '復元した設定をすべて反映するには、X のウィンドウを再起動してください。'),
    ('shiroikuma_eim_restart_later', 'Later', 'あとで'),
    ('shiroikuma_eim_restart_now', 'Restart now', '今すぐ再起動'),
    ('shiroikuma_eim_cat_settings', 'Preferences (display · pointer · keyboard · extra keys · colours)', '設定（画面・ポインター・キーボード・追加キー・色）'),
    ('shiroikuma_eim_settings_result', '%1$d keys in %2$d files', '%2$d 個のファイル、%1$d 件の設定'),

    ('#', '保存復元 automation contract v2', None),
    ('shiroikuma_auto_switch', 'Automation export', '自動エクスポート'),
    ('shiroikuma_auto_switch_desc', 'Let sister apps (白い熊 応用管理, 白い熊 自由作業盤) run this export headlessly and back its data up. On by default.', '姉妹アプリ（白い熊 応用管理、白い熊 自由作業盤）が画面なしでこのエクスポートを実行し、データをバックアップできるようにします。既定でオンです。'),
    ('shiroikuma_auto_require_token', 'Use authorization token?', '認証トークンを使いますか？'),
    ('shiroikuma_auto_require_token_desc', 'Off: any sister app may drive the automation. On: a caller must also present the token below. Either way the data door checks the caller’s package name and signature.', 'オフ: どの姉妹アプリも自動処理を実行できます。オン: 呼び出し側は下のトークンも示す必要があります。どちらの場合も、呼び出し側のパッケージ名と署名を確認します。'),
    ('shiroikuma_auto_token', 'Automation token', '自動処理のトークン'),
    ('shiroikuma_auto_token_desc', 'Tap to copy the full token · paste it into 自由作業盤「保存復元の設定」', 'タップでトークン全体をコピー · 自由作業盤「保存復元の設定」に貼り付けます'),
    ('shiroikuma_auto_regenerate', 'Regenerate', '再生成'),
    ('shiroikuma_auto_token_copied', 'Token copied to the clipboard.', 'トークンをクリップボードにコピーしました。'),
    ('shiroikuma_auto_token_regen_title', 'Regenerate the token?', 'トークンを再生成しますか？'),
    ('shiroikuma_auto_token_regen_msg', 'The old token stops working at once. Every copy already pasted into 白い熊 自由作業盤 must be updated.', '古いトークンはすぐに使えなくなります。白い熊 自由作業盤に貼り付けたものはすべて更新してください。'),
    ('shiroikuma_auto_token_regenerated', 'New token generated — update the pasted copies.', '新しいトークンを生成しました — 貼り付けたものを更新してください。'),
    ('shiroikuma_auto_notif_channel', 'Automation data', '自動処理のデータ'),
    ('shiroikuma_auto_notif_export', 'Writing preferences out…', '設定を書き出しています…'),
    ('shiroikuma_auto_notif_import', 'Restoring preferences…', '設定を復元しています…'),
    ('shiroikuma_auto_notif_spooling', 'Reading the backup…', 'バックアップを読み込んでいます…'),
]

# Choice lists whose entries are also their stored values: the stored value, its English label, its Japanese label.
VALUES = [
    ('native', '本来の解像度'), ('scaled', '拡大縮小'), ('exact', '指定'), ('custom', 'カスタム'),
    ('bilinear', 'バイリニア'), ('nearest', '最近傍'),
    ('no action', '何もしない'), ('toggle soft keyboard', 'ソフトキーボードの切り替え'),
    ('toggle additional key bar', '追加キーバーの切り替え'), ('open preferences', '設定を開く'),
    ('release pointer and keyboard capture', 'ポインターとキーボードの占有を解除'),
    ('toggle fullscreen', '全画面の切り替え'), ('restart activity', '画面を再起動'), ('exit', '終了'),
    ('send volume down', '音量を下げる操作を送る'), ('send volume up', '音量を上げる操作を送る'),
    ('send media action', 'メディア操作を送る'),
    ('auto', '自動'), ('portrait', '縦'), ('landscape', '横'), ('reverse portrait', '縦（逆）'), ('reverse landscape', '横（逆）'),
    ('top', '上'), ('bottom', '下'), ('left', '左'), ('right', '右'),
]


def strings(lang):
    out = ['<?xml version="1.0" encoding="utf-8"?>',
           '<!-- shiroikuma-termux-x11 fork: every string of the fork. GENERATED by tools/shiroikuma/gen_strings.py',
           '     from one table that holds English and Japanese — edit the table, never this file. -->',
           '<resources>']
    for key, en, ja in S:
        if key == '#':
            out += ['', '    <!-- %s -->' % en]
        elif ja is None:
            if lang == 'en':
                out.append('    <string name="%s" translatable="false">%s</string>' % (key, escape(en)))
        else:
            out.append('    <string name="%s">%s</string>' % (key, escape(en if lang == 'en' else ja)))
    return '\n'.join(out + ['</resources>', ''])


def arrays(lang):
    out = ['<?xml version="1.0" encoding="utf-8"?>',
           '<!-- shiroikuma-termux-x11 fork: labels for the choice lists whose entries are also their stored',
           '     values (ShiroikumaSkin.localizeEntries). GENERATED by tools/shiroikuma/gen_strings.py. -->',
           '<resources>']
    if lang == 'en':
        out.append('    <string-array name="shiroikuma_value_keys" translatable="false">')
        out += ['        <item>%s</item>' % escape(k) for k, _ in VALUES]
        out.append('    </string-array>')
    out.append('    <string-array name="shiroikuma_value_labels">')
    out += ['        <item>%s</item>' % escape(k if lang == 'en' else j) for k, j in VALUES]
    out.append('    </string-array>')
    return '\n'.join(out + ['</resources>', ''])


keys = [k for k, _, _ in S if k != '#']
if len(keys) != len(set(keys)):
    sys.exit('duplicate key: %s' % sorted(k for k in set(keys) if keys.count(k) > 1))
for key, en, ja in S:
    if key != '#' and ja is not None and not ja.strip():
        sys.exit('no Japanese for %s' % key)
open(RES + '/values/shiroikuma_strings.xml', 'w').write(strings('en'))
open(RES + '/values-ja/shiroikuma_strings.xml', 'w').write(strings('ja'))
open(RES + '/values/shiroikuma_arrays.xml', 'w').write(arrays('en'))
open(RES + '/values-ja/shiroikuma_arrays.xml', 'w').write(arrays('ja'))
print('%d strings, %d value labels' % (len(keys), len(VALUES)))
