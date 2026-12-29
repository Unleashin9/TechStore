package com.example.techstore;

import android.app.Application;

import androidx.appcompat.app.AppCompatDelegate;

import com.example.techstore.util.SessionManager;

/** Класс приложения: применяет сохранённую тему (светлая/тёмная/системная) при запуске. */
public class TechStoreApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        AppCompatDelegate.setDefaultNightMode(new SessionManager(this).getNightMode());
    }
}
