package com.example.working_db;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.HashMap;

public class MainActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private ListView listViewProducts;
    private static final String TAG = "MainActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Log.d(TAG, "onCreate started");

        // Инициализация базы данных
        try {
            dbHelper = new DBHelper(this);
            dbHelper.openDB();
            Log.d(TAG, "Database initialized successfully");
        } catch (Exception e) {
            Log.e(TAG, "Error initializing database: " + e.getMessage());
            Toast.makeText(this, "Ошибка инициализации базы данных", Toast.LENGTH_LONG).show();
            return;
        }

        // Находим элементы интерфейса
        listViewProducts = findViewById(R.id.listViewProducts);
        Button btnFood = findViewById(R.id.btnFood);
        Button btnClothes = findViewById(R.id.btnClothes);
        Button btnToys = findViewById(R.id.btnToys);

        // Обработчики нажатий на кнопки
        btnFood.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showProductsByCategory("Еда");
            }
        });

        btnClothes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showProductsByCategory("Одежда");
            }
        });

        btnToys.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showProductsByCategory("Игрушки");
            }
        });

        Log.d(TAG, "onCreate completed");
    }

    private void showProductsByCategory(String category) {
        Log.d(TAG, "Showing products for category: " + category);

        try {
            ArrayList<HashMap<String, String>> products = dbHelper.getProductsByCategory(category);

            if (products.isEmpty()) {
                Toast.makeText(this, "Товары не найдены для категории: " + category, Toast.LENGTH_SHORT).show();
                Log.d(TAG, "No products found for category: " + category);
            }

            // Создаем адаптер для отображения данных
            SimpleAdapter adapter = new SimpleAdapter(
                    this,
                    products,
                    R.layout.list_item_product,
                    new String[]{"name", "description", "price"},
                    new int[]{R.id.textProductName, R.id.textProductDescription, R.id.textProductPrice}
            );

            listViewProducts.setAdapter(adapter);
            Log.d(TAG, "Adapter set successfully for " + products.size() + " products");

        } catch (Exception e) {
            Log.e(TAG, "Error showing products: " + e.getMessage());
            Toast.makeText(this, "Ошибка при загрузке товаров", Toast.LENGTH_LONG).show();
            e.printStackTrace();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (dbHelper != null) {
            dbHelper.closeDB();
        }
    }
}