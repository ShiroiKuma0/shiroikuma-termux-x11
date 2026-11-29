# shiroikuma-termux-x11 fork: keep rules for the fork's own code, applied to the release build type
# from shiroikuma.gradle next to upstream's proguard-rules.pro (which stays untouched).

# The Preference subclasses of the 白い熊 Termux X11 UI page. The page is built in code, but a
# Preference subclass R8 renames or drops is a crash at page open, on the one screen 白い熊 backs
# up from — keep them whole.
-keep class com.termux.x11.shiroikuma.** extends androidx.preference.Preference { <init>(...); }

# Named by a string in a style (viewInflaterClass of the ShiroikumaSkin overlay) and made by
# reflection: R8 cannot see that use.
-keep class com.termux.x11.shiroikuma.ShiroikumaViewInflater { <init>(); }
