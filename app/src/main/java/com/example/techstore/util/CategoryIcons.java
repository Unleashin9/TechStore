package com.example.techstore.util;

import androidx.annotation.DrawableRes;

import com.example.techstore.R;

import java.util.Locale;

/** Подбор иконки товара по названию категории (в учебном проекте фото не хранятся). */
public final class CategoryIcons {

    private CategoryIcons() { }

    @DrawableRes
    public static int forCategory(String categoryName) {
        if (categoryName == null) return R.drawable.ic_devices;
        String n = categoryName.toLowerCase(Locale.ROOT);
        if (n.contains("смартфон") || n.contains("телефон")) return R.drawable.ic_smartphone;
        if (n.contains("ноутбук") || n.contains("компьют")) return R.drawable.ic_laptop;
        if (n.contains("телевизор") || n.contains("тв")) return R.drawable.ic_tv;
        if (n.contains("аудио") || n.contains("наушник") || n.contains("колонк")) return R.drawable.ic_headphones;
        return R.drawable.ic_devices;
    }
}
