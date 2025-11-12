package com.example.working_db;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashMap;

public class DBHelper extends SQLiteOpenHelper {
    private static String DB_NAME = "products.db";
    private static String DB_LOCATION;
    private static final int DB_VERSION = 1;
    private final Context myContext;
    private SQLiteDatabase myDataBase;

    private static final String TAG = "DBHelper";

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
        this.myContext = context;
        DB_LOCATION = context.getApplicationInfo().dataDir + "/databases/";
        Log.d(TAG, "DB location: " + DB_LOCATION);

        // Проверяем существует ли база данных
        if (!checkDB()) {
            // Создаем папку databases если её нет
            File dbFolder = new File(DB_LOCATION);
            if (!dbFolder.exists()) {
                boolean created = dbFolder.mkdir();
                Log.d(TAG, "Database folder created: " + created);
            }
            // Копируем базу данных из assets
            copyDB();
        } else {
            Log.d(TAG, "Database already exists");
        }
    }

    private boolean checkDB() {
        File fileDB = new File(DB_LOCATION + DB_NAME);
        boolean exists = fileDB.exists();
        Log.d(TAG, "Database exists: " + exists);
        return exists;
    }

    private void copyDB() {
        try {
            Log.d(TAG, "Starting database copy...");

            // Проверяем существует ли файл в assets
            InputStream inputStream = myContext.getAssets().open(DB_NAME);
            Log.d(TAG, "Database found in assets");

            OutputStream outputStream = new FileOutputStream(DB_LOCATION + DB_NAME);

            byte[] buffer = new byte[1024];
            int length;
            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }

            outputStream.flush();
            outputStream.close();
            inputStream.close();

            Log.d(TAG, "Database copied successfully");

        } catch (IOException e) {
            Log.e(TAG, "Error copying database: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void openDB() {
        try {
            String path = DB_LOCATION + DB_NAME;
            Log.d(TAG, "Opening database: " + path);

            myDataBase = SQLiteDatabase.openDatabase(path, null, SQLiteDatabase.OPEN_READONLY);
            Log.d(TAG, "Database opened successfully");

        } catch (Exception e) {
            Log.e(TAG, "Error opening database: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void closeDB() {
        if (myDataBase != null && myDataBase.isOpen()) {
            myDataBase.close();
            Log.d(TAG, "Database closed");
        }
    }

    public ArrayList<HashMap<String, String>> getProductsByCategory(String categoryName) {
        ArrayList<HashMap<String, String>> products = new ArrayList<>();

        if (myDataBase == null || !myDataBase.isOpen()) {
            Log.e(TAG, "Database is not open!");
            return products;
        }

        try {
            String sql = "SELECT p.name, p.description, p.price " +
                    "FROM products p " +
                    "JOIN categories c ON p.category_id = c.id " +
                    "WHERE c.name = ?";

            Log.d(TAG, "Executing query for category: " + categoryName);
            Cursor cursor = myDataBase.rawQuery(sql, new String[]{categoryName});

            if (cursor != null) {
                if (cursor.moveToFirst()) {
                    do {
                        HashMap<String, String> product = new HashMap<>();
                        product.put("name", cursor.getString(0));
                        product.put("description", cursor.getString(1));
                        product.put("price", String.format("%.2f руб.", cursor.getDouble(2)));
                        products.add(product);
                        Log.d(TAG, "Product found: " + product.get("name"));
                    } while (cursor.moveToNext());
                } else {
                    Log.d(TAG, "No products found for category: " + categoryName);
                }
                cursor.close();
            }

        } catch (Exception e) {
            Log.e(TAG, "Error getting products: " + e.getMessage());
            e.printStackTrace();
        }

        return products;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Не используется, так как база копируется из assets
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Не используется в данной реализации
    }
}