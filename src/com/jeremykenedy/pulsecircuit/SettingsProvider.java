package com.jeremykenedy.pulsecircuit;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.preference.PreferenceManager;

public final class SettingsProvider extends ContentProvider {
    public static final String AUTHORITY = "com.jeremykenedy.pulsecircuit.settings";
    private static final int SCHEMA = 1;
    private static final int SETTINGS = 2;
    private static final UriMatcher URI_MATCHER = new UriMatcher(UriMatcher.NO_MATCH);

    static {
        URI_MATCHER.addURI(AUTHORITY, "schema", SCHEMA);
        URI_MATCHER.addURI(AUTHORITY, "settings", SETTINGS);
    }

    @Override public boolean onCreate() { return true; }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
        int match = URI_MATCHER.match(uri);
        if (match == SCHEMA) return schemaCursor();
        if (match == SETTINGS) return settingsCursor();
        throw new IllegalArgumentException("Unknown settings URI");
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        if (URI_MATCHER.match(uri) != SETTINGS || values == null) throw new IllegalArgumentException("Unknown settings URI");
        String key = values.getAsString("key");
        String value = values.getAsString("value");
        if (!SettingsValues.isSupported(key, value)) throw new IllegalArgumentException("Unsupported setting value");
        Context context = getContext();
        if (context == null) return 0;
        SharedPreferences.Editor editor = PreferenceManager.getDefaultSharedPreferences(context).edit();
        if ("randomize_all".equals(key)) editor.putBoolean(key, Boolean.parseBoolean(value));
        else editor.putString(key, value);
        editor.apply();
        return 1;
    }

    private Cursor schemaCursor() {
        MatrixCursor cursor = new MatrixCursor(new String[] {"key", "title", "type", "default", "choices", "randomAllowed"});
        cursor.addRow(new Object[] {"arena", "Arena", "choice", "midnight", "midnight|violet|ember|random", true});
        cursor.addRow(new Object[] {"density", "Shape density", "choice", "many", "few|handful|many|ton|schools|random", true});
        cursor.addRow(new Object[] {"geometry", "Geometry", "choice", "mixed", "mixed|triangles|diamonds|hexagons|random", true});
        cursor.addRow(new Object[] {"motion", "Motion speed", "choice", "steady", "slow|steady|fast|random", true});
        cursor.addRow(new Object[] {"palette", "Neon palette", "choice", "cyan", "cyan|magenta|lime|amber|random", true});
        cursor.addRow(new Object[] {"pulse", "Pulse rhythm", "choice", "balanced", "calm|balanced|rapid|random", true});
        cursor.addRow(new Object[] {"brightness", "Light intensity", "choice", "bright", "dim|balanced|bright|random", true});
        cursor.addRow(new Object[] {"randomize_all", "Randomize all settings each start", "boolean", "false", "true|false", false});
        for (int k = 0; k < RenderOptions.KEYS.length; k++) {
        cursor.addRow(new Object[] {RenderOptions.KEYS[k], RenderOptions.TITLES[k], "choice",
            RenderOptions.DEFAULTS[k], android.text.TextUtils.join("|", RenderOptions.VALUES[k]), false});
    }
    return cursor;
    }

    private Cursor settingsCursor() {
        MatrixCursor cursor = new MatrixCursor(new String[] {"key", "value"});
        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(getContext());
        cursor.addRow(new Object[] {"arena", preferences.getString("arena", "midnight")});
        cursor.addRow(new Object[] {"density", preferences.getString("density", "many")});
        cursor.addRow(new Object[] {"geometry", preferences.getString("geometry", "mixed")});
        cursor.addRow(new Object[] {"motion", preferences.getString("motion", "steady")});
        cursor.addRow(new Object[] {"palette", preferences.getString("palette", "cyan")});
        cursor.addRow(new Object[] {"pulse", preferences.getString("pulse", "balanced")});
        cursor.addRow(new Object[] {"brightness", preferences.getString("brightness", "bright")});
        cursor.addRow(new Object[] {"randomize_all", Boolean.toString(preferences.getBoolean("randomize_all", false))});
        for (int k = 0; k < RenderOptions.KEYS.length; k++) {
        cursor.addRow(new Object[] {RenderOptions.KEYS[k], preferences.getString(RenderOptions.KEYS[k], RenderOptions.DEFAULTS[k])});
    }
    return cursor;
    }

    @Override
    public String getType(Uri uri) {
        int match = URI_MATCHER.match(uri);
        if (match == SCHEMA) return "vnd.android.cursor.dir/vnd.pulsecircuit.setting-schema.v1";
        if (match == SETTINGS) return "vnd.android.cursor.dir/vnd.pulsecircuit.setting.v1";
        return null;
    }

    @Override public Uri insert(Uri uri, ContentValues values) { throw new UnsupportedOperationException("Insert is not supported"); }
    @Override public int delete(Uri uri, String selection, String[] selectionArgs) { throw new UnsupportedOperationException("Delete is not supported"); }
}
