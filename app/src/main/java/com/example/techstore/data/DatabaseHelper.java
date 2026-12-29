package com.example.techstore.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.techstore.model.User;
import com.example.techstore.util.PasswordUtils;

/**
 * Управление локальной базой данных SQLite: создание схемы, обновление версий
 * и начальное наполнение (категории, товары, учётная запись администратора).
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "techstore.db";
    public static final int DB_VERSION = 2;

    // ---------- Таблица users ----------
    public static final String T_USERS = "users";
    public static final String U_ID = "_id";
    public static final String U_LOGIN = "login";
    public static final String U_PASSWORD = "password_hash";
    public static final String U_NAME = "name";
    public static final String U_PHONE = "phone";
    public static final String U_ADDRESS = "address";
    public static final String U_ROLE = "role";

    // ---------- Таблица categories ----------
    public static final String T_CATEGORIES = "categories";
    public static final String C_ID = "_id";
    public static final String C_NAME = "name";

    // ---------- Таблица products ----------
    public static final String T_PRODUCTS = "products";
    public static final String P_ID = "_id";
    public static final String P_CATEGORY_ID = "category_id";
    public static final String P_NAME = "name";
    public static final String P_BRAND = "brand";
    public static final String P_DESCRIPTION = "description";
    public static final String P_PRICE = "price";
    public static final String P_STOCK = "stock";

    // ---------- Таблица cart ----------
    public static final String T_CART = "cart";
    public static final String CA_ID = "_id";
    public static final String CA_USER_ID = "user_id";
    public static final String CA_PRODUCT_ID = "product_id";
    public static final String CA_QUANTITY = "quantity";

    // ---------- Таблица orders ----------
    public static final String T_ORDERS = "orders";
    public static final String O_ID = "_id";
    public static final String O_USER_ID = "user_id";
    public static final String O_CREATED_AT = "created_at";
    public static final String O_STATUS = "status";
    public static final String O_TOTAL = "total";
    public static final String O_ADDRESS = "address";
    public static final String O_PHONE = "phone";
    public static final String O_DELIVERY_DATE = "delivery_date";
    public static final String O_DELIVERY_TIME = "delivery_time";
    public static final String O_COMMENT = "comment";

    // ---------- Таблица order_items ----------
    public static final String T_ORDER_ITEMS = "order_items";
    public static final String OI_ID = "_id";
    public static final String OI_ORDER_ID = "order_id";
    public static final String OI_PRODUCT_ID = "product_id";
    public static final String OI_PRODUCT_NAME = "product_name";
    public static final String OI_QUANTITY = "quantity";
    public static final String OI_PRICE = "price";

    private static final String SQL_CREATE_USERS =
            "CREATE TABLE " + T_USERS + " ("
                    + U_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + U_LOGIN + " TEXT NOT NULL UNIQUE, "
                    + U_PASSWORD + " TEXT NOT NULL, "
                    + U_NAME + " TEXT NOT NULL, "
                    + U_PHONE + " TEXT, "
                    + U_ADDRESS + " TEXT, "
                    + U_ROLE + " TEXT NOT NULL DEFAULT '" + User.ROLE_CLIENT + "' "
                    + "CHECK (" + U_ROLE + " IN ('" + User.ROLE_CLIENT + "','" + User.ROLE_ADMIN + "')))";

    private static final String SQL_CREATE_CATEGORIES =
            "CREATE TABLE " + T_CATEGORIES + " ("
                    + C_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + C_NAME + " TEXT NOT NULL UNIQUE)";

    private static final String SQL_CREATE_PRODUCTS =
            "CREATE TABLE " + T_PRODUCTS + " ("
                    + P_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + P_CATEGORY_ID + " INTEGER NOT NULL, "
                    + P_NAME + " TEXT NOT NULL, "
                    + P_BRAND + " TEXT, "
                    + P_DESCRIPTION + " TEXT, "
                    + P_PRICE + " REAL NOT NULL CHECK (" + P_PRICE + " >= 0), "
                    + P_STOCK + " INTEGER NOT NULL DEFAULT 0 CHECK (" + P_STOCK + " >= 0), "
                    + "FOREIGN KEY (" + P_CATEGORY_ID + ") REFERENCES " + T_CATEGORIES + "(" + C_ID + ") "
                    + "ON UPDATE CASCADE ON DELETE RESTRICT)";

    private static final String SQL_CREATE_CART =
            "CREATE TABLE " + T_CART + " ("
                    + CA_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + CA_USER_ID + " INTEGER NOT NULL, "
                    + CA_PRODUCT_ID + " INTEGER NOT NULL, "
                    + CA_QUANTITY + " INTEGER NOT NULL DEFAULT 1 CHECK (" + CA_QUANTITY + " > 0), "
                    + "UNIQUE (" + CA_USER_ID + ", " + CA_PRODUCT_ID + "), "
                    + "FOREIGN KEY (" + CA_USER_ID + ") REFERENCES " + T_USERS + "(" + U_ID + ") ON DELETE CASCADE, "
                    + "FOREIGN KEY (" + CA_PRODUCT_ID + ") REFERENCES " + T_PRODUCTS + "(" + P_ID + ") ON DELETE CASCADE)";

    private static final String SQL_CREATE_ORDERS =
            "CREATE TABLE " + T_ORDERS + " ("
                    + O_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + O_USER_ID + " INTEGER NOT NULL, "
                    + O_CREATED_AT + " INTEGER NOT NULL, "
                    + O_STATUS + " TEXT NOT NULL DEFAULT 'NEW', "
                    + O_TOTAL + " REAL NOT NULL, "
                    + O_ADDRESS + " TEXT NOT NULL, "
                    + O_PHONE + " TEXT NOT NULL, "
                    + O_DELIVERY_DATE + " TEXT NOT NULL, "
                    + O_DELIVERY_TIME + " TEXT NOT NULL, "
                    + O_COMMENT + " TEXT, "
                    + "FOREIGN KEY (" + O_USER_ID + ") REFERENCES " + T_USERS + "(" + U_ID + ") ON DELETE CASCADE)";

    private static final String SQL_CREATE_ORDER_ITEMS =
            "CREATE TABLE " + T_ORDER_ITEMS + " ("
                    + OI_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + OI_ORDER_ID + " INTEGER NOT NULL, "
                    + OI_PRODUCT_ID + " INTEGER, "
                    + OI_PRODUCT_NAME + " TEXT NOT NULL, "
                    + OI_QUANTITY + " INTEGER NOT NULL CHECK (" + OI_QUANTITY + " > 0), "
                    + OI_PRICE + " REAL NOT NULL, "
                    + "FOREIGN KEY (" + OI_ORDER_ID + ") REFERENCES " + T_ORDERS + "(" + O_ID + ") ON DELETE CASCADE, "
                    + "FOREIGN KEY (" + OI_PRODUCT_ID + ") REFERENCES " + T_PRODUCTS + "(" + P_ID + ") ON DELETE SET NULL)";

    private static volatile DatabaseHelper instance;

    public static DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            synchronized (DatabaseHelper.class) {
                if (instance == null) {
                    instance = new DatabaseHelper(context.getApplicationContext());
                }
            }
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        // Без этого SQLite игнорирует FOREIGN KEY
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(SQL_CREATE_USERS);
        db.execSQL(SQL_CREATE_CATEGORIES);
        db.execSQL(SQL_CREATE_PRODUCTS);
        db.execSQL(SQL_CREATE_CART);
        db.execSQL(SQL_CREATE_ORDERS);
        db.execSQL(SQL_CREATE_ORDER_ITEMS);
        db.execSQL("CREATE INDEX idx_products_category ON " + T_PRODUCTS + "(" + P_CATEGORY_ID + ")");
        createOrderIndex(db);
        db.execSQL("CREATE INDEX idx_order_items_order ON " + T_ORDER_ITEMS + "(" + OI_ORDER_ID + ")");
        seed(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("DROP INDEX IF EXISTS idx_orders_user");
            createOrderIndex(db);
        }
    }

    // В истории сначала показываем последние заказы выбранного покупателя.
    private void createOrderIndex(SQLiteDatabase db) {
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_orders_user_date ON " + T_ORDERS
                + "(" + O_USER_ID + ", " + O_CREATED_AT + " DESC)");
    }

    /** Начальные данные: администратор, категории и товары. */
    private void seed(SQLiteDatabase db) {
        ContentValues admin = new ContentValues();
        admin.put(U_LOGIN, "admin");
        admin.put(U_PASSWORD, PasswordUtils.hash("admin123"));
        admin.put(U_NAME, "Администратор");
        admin.put(U_PHONE, "+7 900 000-00-00");
        admin.put(U_ADDRESS, "Склад магазина");
        admin.put(U_ROLE, User.ROLE_ADMIN);
        db.insert(T_USERS, null, admin);

        long phones = insertCategory(db, "Смартфоны");
        long laptops = insertCategory(db, "Ноутбуки");
        long tvs = insertCategory(db, "Телевизоры");
        long audio = insertCategory(db, "Аудио");
        long acc = insertCategory(db, "Аксессуары");

        insertProduct(db, phones, "Galaxy S24", "Samsung",
                "6.2\" Dynamic AMOLED 2X, 8/256 ГБ, тройная камера 50 Мп.", 79990, 12);
        insertProduct(db, phones, "iPhone 15", "Apple",
                "6.1\" Super Retina XDR, 128 ГБ, чип A16 Bionic.", 89990, 8);
        insertProduct(db, phones, "Redmi Note 13 Pro", "Xiaomi",
                "6.67\" AMOLED 120 Гц, 8/256 ГБ, камера 200 Мп.", 32990, 20);
        insertProduct(db, phones, "Pixel 8", "Google",
                "6.2\" OLED 120 Гц, 8/128 ГБ, процессор Tensor G3.", 64990, 5);

        insertProduct(db, laptops, "MacBook Air 13 M3", "Apple",
                "13.6\" Liquid Retina, 8/256 ГБ, до 18 часов автономной работы.", 129990, 6);
        insertProduct(db, laptops, "ThinkPad E14", "Lenovo",
                "14\" IPS, Intel Core i5, 16/512 ГБ, Windows 11 Pro.", 84990, 9);
        insertProduct(db, laptops, "VivoBook 15", "ASUS",
                "15.6\" Full HD, AMD Ryzen 5, 8/512 ГБ.", 49990, 14);

        insertProduct(db, tvs, "OLED55C3", "LG",
                "55\" OLED 4K, 120 Гц, webOS, Dolby Vision.", 119990, 4);
        insertProduct(db, tvs, "QE50Q60C", "Samsung",
                "50\" QLED 4K, Tizen, HDR10+.", 54990, 7);
        insertProduct(db, tvs, "Mi TV A2 43", "Xiaomi",
                "43\" LED 4K, Android TV, Dolby Audio.", 27990, 11);

        insertProduct(db, audio, "WH-1000XM5", "Sony",
                "Беспроводные наушники с активным шумоподавлением, до 30 ч.", 34990, 10);
        insertProduct(db, audio, "AirPods Pro 2", "Apple",
                "TWS-наушники, шумоподавление, кейс USB-C.", 24990, 15);
        insertProduct(db, audio, "Flip 6", "JBL",
                "Портативная колонка, 30 Вт, защита IP67.", 11990, 18);

        insertProduct(db, acc, "Зарядное устройство 65 Вт", "Anker",
                "GaN-зарядка, 2×USB-C + USB-A, быстрая зарядка PD.", 3990, 30);
        insertProduct(db, acc, "Powerbank 20000 мА·ч", "Xiaomi",
                "Внешний аккумулятор, 22.5 Вт, два выхода USB-A и USB-C.", 2790, 25);
        insertProduct(db, acc, "Мышь MX Master 3S", "Logitech",
                "Беспроводная мышь, 8000 DPI, тихие клики.", 9990, 12);
    }

    private long insertCategory(SQLiteDatabase db, String name) {
        ContentValues cv = new ContentValues();
        cv.put(C_NAME, name);
        return db.insert(T_CATEGORIES, null, cv);
    }

    private void insertProduct(SQLiteDatabase db, long categoryId, String name, String brand,
                               String description, double price, int stock) {
        ContentValues cv = new ContentValues();
        cv.put(P_CATEGORY_ID, categoryId);
        cv.put(P_NAME, name);
        cv.put(P_BRAND, brand);
        cv.put(P_DESCRIPTION, description);
        cv.put(P_PRICE, price);
        cv.put(P_STOCK, stock);
        db.insert(T_PRODUCTS, null, cv);
    }
}
