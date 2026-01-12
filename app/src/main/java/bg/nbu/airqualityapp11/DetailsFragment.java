package bg.nbu.airqualityapp11;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DetailsFragment extends Fragment {
    private static final String TAG = "DetailsFragment";

    private TextView textDetails;
    private TextView textCityInfo;
    private TextView textAqiCategory;
    private View aqiColor;
    private Button btnSave;
    private Button btnBack;

    private String cityName;
    private String resultText = "";
    private String cityInfoText = "";
    private boolean hasValidData = false;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_details, container, false);
        TextView textViewDetails = view.findViewById(R.id.textDetails);

        if (getArguments() != null) {
            cityName = getArguments().getString("CITY");

            if (textViewDetails != null) {
                textViewDetails.setText("Loading air quality...");
            }

            fetchAirQualityData();
        }

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        textDetails = view.findViewById(R.id.textDetails);
        textCityInfo = view.findViewById(R.id.textCityInfo);
        aqiColor = view.findViewById(R.id.aqiColorIndicator);
        textAqiCategory = view.findViewById(R.id.textAqiCategory);
        btnSave = view.findViewById(R.id.btnSave);
        btnBack = view.findViewById(R.id.btnBack);

        setupButtonListeners();
    }

    private void fetchAirQualityData() {
        AirQualityFetcher.fetchData(cityName, new AirQualityFetcher.AirQualityCallback() {

            @Override
            public void onSuccess(String result, String cityInfo) {
                resultText = result;
                cityInfoText = cityInfo;
                hasValidData = true;

                Log.d(TAG, "Air quality data received: " + result);
                Log.d(TAG, "City info received: " + cityInfo);

                updateUI();
            }

            @Override
            public void onError(String error) {
                resultText = "Error: " + error;
                cityInfoText = "Location: Information not available";
                hasValidData = false;

                Log.e(TAG, "Error fetching air quality data: " + error);

                updateUI();
            }
        });
    }

    private void updateUI() {
        if (getActivity() != null) {
            getActivity().runOnUiThread(() -> {
                if (textDetails != null) {
                    textDetails.setText(resultText);

                    if (textCityInfo != null) {
                        textCityInfo.setText(cityInfoText);
                    }

                    int aqi = extractAQI(resultText);

                    if (aqiColor != null) {
                        aqiColor.setBackgroundColor(getColorForAQI(aqi));
                    }

                    if (textAqiCategory != null) {
                        String categoryText = getAQICategoryText(aqi);
                        textAqiCategory.setText(categoryText);
                        textAqiCategory.setTextColor(getColorForAQI(aqi));
                    }

                    updateSaveButtonState();
                }
            });
        }
    }

    private void updateSaveButtonState() {
        if (btnSave != null) {
            if (hasValidData && isValidAirQualityData(resultText)) {
                btnSave.setEnabled(true);
                btnSave.setText("Save City");
            } else {
                btnSave.setEnabled(false);
                btnSave.setText("No Data to Save");
            }
        }
    }

    private boolean isValidAirQualityData(String data) {
        if (data == null || data.trim().isEmpty()) {
            return false;
        }

        String lowerData = data.toLowerCase();

        if (lowerData.contains("error") ||
                lowerData.contains("exception") ||
                lowerData.contains("not found") ||
                lowerData.contains("invalid") ||
                lowerData.contains("failed")) {
            return false;
        }

        return data.contains("AQI:") || extractAQI(data) != -1;
    }

    private void setupButtonListeners() {
        if (btnSave != null) {
            btnSave.setOnClickListener(v -> {
                Log.d(TAG, "Save button clicked");

                try {
                    String combinedData = cityInfoText + "\n\n" + resultText;
                    AirQualityDatabaseHelper db = new AirQualityDatabaseHelper(requireContext());
                    boolean success = db.saveResult(cityName, combinedData);

                    if (success) {
                        Toast.makeText(getContext(), "Data saved successfully!", Toast.LENGTH_SHORT).show();
                        Log.d(TAG, "Data saved successfully for city: " + cityName);
                    } else {
                        Toast.makeText(getContext(), "Failed to save - city may not exist or data is invalid", Toast.LENGTH_LONG).show();
                        Log.e(TAG, "Failed to save data to database");
                    }

                } catch (Exception e) {
                    Toast.makeText(getContext(), "Error saving data: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Exception while saving data", e);
                }
            });
        } else {
            Log.e(TAG, "Save button is null - check your layout file");
        }

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> {
                Log.d(TAG, "Back button clicked");
                requireActivity().finish();
            });
        } else {
            Log.e(TAG, "Back button is null - check your layout file");
        }
    }

    private int extractAQI(String text) {
        if (text == null || text.isEmpty()) {
            return -1;
        }

        Pattern pattern = Pattern.compile("AQI[:\\s]*(\\d+)", Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(text);

        if (matcher.find()) {
            try {
                return Integer.parseInt(matcher.group(1));
            } catch (NumberFormatException e) {
            }
        }

        pattern = Pattern.compile("\\b(\\d{1,3})\\b");
        matcher = pattern.matcher(text);
        if (matcher.find()) {
            try {
                int value = Integer.parseInt(matcher.group(1));
                if (value >= 0 && value <= 500) {
                    return value;
                }
            } catch (NumberFormatException e) {
                return -1;
            }
        }

        return -1;
    }

    private int getColorForAQI(int aqi) {
        if (aqi < 0) {
            return Color.GRAY;
        } else if (aqi <= 50) {
            return Color.parseColor("#00E400");
        } else if (aqi <= 100) {
            return Color.parseColor("#FFFF00");
        } else if (aqi <= 150) {
            return Color.parseColor("#FF8C00");
        } else if (aqi <= 200) {
            return Color.parseColor("#FF0000");
        } else if (aqi <= 300) {
            return Color.parseColor("#8B008B");
        } else {
            return Color.parseColor("#800000");
        }
    }

    private String getAQICategoryText(int aqi) {
        if (aqi < 0) {
            return "Unknown";
        } else if (aqi <= 50) {
            return "Good (AQI: " + aqi + ")";
        } else if (aqi <= 100) {
            return "Moderate (AQI: " + aqi + ")";
        } else if (aqi <= 150) {
            return "Unhealthy for Sensitive Groups (AQI: " + aqi + ")";
        } else if (aqi <= 200) {
            return "Unhealthy (AQI: " + aqi + ")";
        } else if (aqi <= 300) {
            return "Very Unhealthy (AQI: " + aqi + ")";
        } else {
            return "Hazardous (AQI: " + aqi + ")";
        }
    }
}