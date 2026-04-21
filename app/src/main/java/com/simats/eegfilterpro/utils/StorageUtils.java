package com.simats.eegfilterpro.utils;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class StorageUtils {
    private static final String PREF_NAME = "eeg_saved_files";
    private static final String KEY_FILES = "saved_filenames";

    public static void addSavedFile(Context context, String filename) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String savedFiles = prefs.getString(KEY_FILES, "");
        if (savedFiles.isEmpty()) {
            savedFiles = filename;
        } else {
            savedFiles = filename + "," + savedFiles;
        }
        prefs.edit().putString(KEY_FILES, savedFiles).apply();
    }

    public static List<String> getSavedFiles(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String savedFiles = prefs.getString(KEY_FILES, "");
        if (savedFiles.isEmpty()) {
            return new ArrayList<>();
        }
        return new ArrayList<>(Arrays.asList(savedFiles.split(",")));
    }

    public static void clearSavedFiles(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().clear().apply();
    }
}
