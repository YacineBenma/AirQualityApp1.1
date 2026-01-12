package bg.nbu.airqualityapp11;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SearchActivity extends AppCompatActivity {

    EditText editTextCity;
    Button buttonSearch;
    LinearLayout savedCitiesContainer;
    TextView savedCitiesTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        editTextCity = findViewById(R.id.editTextCity);
        buttonSearch = findViewById(R.id.buttonSearch);
        savedCitiesContainer = findViewById(R.id.savedCitiesContainer);
        savedCitiesTitle = findViewById(R.id.savedCitiesTitle);

        buttonSearch.setOnClickListener(view -> {
            String cityName = editTextCity.getText().toString().trim();

            if (!cityName.isEmpty()) {
                Intent intent = new Intent(SearchActivity.this, ResultActivity.class);
                intent.putExtra("CITY_NAME", cityName);
                startActivity(intent);
            } else {
                editTextCity.setError("Please enter a city");
            }
        });

        loadSavedCities();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadSavedCities();
    }

    private void loadSavedCities() {
        AirQualityDatabaseHelper dbHelper = new AirQualityDatabaseHelper(this);
        List<String> savedCities = getSavedCities(dbHelper);

        savedCitiesContainer.removeAllViews();

        if (savedCities.isEmpty()) {
            savedCitiesTitle.setVisibility(View.GONE);
        } else {
            savedCitiesTitle.setVisibility(View.VISIBLE);

            for (String city : savedCities) {
                LinearLayout cityLayout = new LinearLayout(this);
                cityLayout.setOrientation(LinearLayout.HORIZONTAL);
                cityLayout.setLayoutParams(new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                ));

                Button cityButton = new Button(this);
                cityButton.setText(city);
                LinearLayout.LayoutParams cityButtonParams = new LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1.0f
                );
                cityButtonParams.setMargins(0, 8, 8, 8);
                cityButton.setLayoutParams(cityButtonParams);

                cityButton.setOnClickListener(v -> {
                    Intent intent = new Intent(SearchActivity.this, ResultActivity.class);
                    intent.putExtra("CITY_NAME", city);
                    startActivity(intent);
                });

                Button deleteButton = new Button(this);
                deleteButton.setText("✕");
                deleteButton.setBackgroundColor(getResources().getColor(android.R.color.holo_red_light));
                deleteButton.setTextColor(getResources().getColor(android.R.color.white));
                LinearLayout.LayoutParams deleteButtonParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );
                deleteButtonParams.setMargins(0, 8, 0, 8);
                deleteButton.setLayoutParams(deleteButtonParams);

                deleteButton.setOnClickListener(v -> showDeleteConfirmationDialog(city));

                cityLayout.addView(cityButton);
                cityLayout.addView(deleteButton);

                savedCitiesContainer.addView(cityLayout);
            }
        }
    }

    private void showDeleteConfirmationDialog(String cityName) {
        AirQualityDatabaseHelper dbHelper = new AirQualityDatabaseHelper(this);
        int resultCount = dbHelper.getCityResultCount(cityName);

        String message = "Are you sure you want to delete \"" + cityName + "\"?";

        new AlertDialog.Builder(this)
                .setTitle("Delete City")
                .setMessage(message)
                .setPositiveButton("Delete", (dialog, which) -> deleteCity(cityName))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteCity(String cityName) {
        AirQualityDatabaseHelper dbHelper = new AirQualityDatabaseHelper(this);
        boolean deleted = dbHelper.deleteCity(cityName);

        if (deleted) {
            Toast.makeText(this, "\"" + cityName + "\" deleted successfully", Toast.LENGTH_SHORT).show();
            loadSavedCities();
        } else {
            Toast.makeText(this, "Failed to delete \"" + cityName + "\"", Toast.LENGTH_SHORT).show();
        }
    }

    private List<String> getSavedCities(AirQualityDatabaseHelper dbHelper) {
        List<String> cities = new ArrayList<>();
        Set<String> uniqueCities = new HashSet<>();

        try {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            Cursor cursor = db.rawQuery("SELECT DISTINCT city FROM results ORDER BY city", null);

            if (cursor.moveToFirst()) {
                do {
                    String city = cursor.getString(0);
                    if (city != null && !city.trim().isEmpty()) {
                        uniqueCities.add(city.trim());
                    }
                } while (cursor.moveToNext());
            }

            cursor.close();
            db.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        cities.addAll(uniqueCities);
        return cities;
    }
}