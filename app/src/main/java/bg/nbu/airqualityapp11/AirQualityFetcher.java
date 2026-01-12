package bg.nbu.airqualityapp11;

import android.os.Handler;
import android.os.Looper;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AirQualityFetcher {

    public interface AirQualityCallback {
        void onSuccess(String result, String cityInfo);
        void onError(String error);
    }

    public static void fetchData(final String cityName, final AirQualityCallback callback) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            try {
                String cityInfo = fetchCityInfo(cityName);

                String apiUrl = "https://api.api-ninjas.com/v1/airquality?city=" +
                        java.net.URLEncoder.encode(cityName, "UTF-8");

                URL url = new URL(apiUrl);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("X-Api-Key", Constants.API_NINJAS_KEY);

                int code = conn.getResponseCode();

                if (code == 200) {
                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(conn.getInputStream()));

                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) sb.append(line);
                    reader.close();

                    String responseText = sb.toString().trim();

                    if (responseText.isEmpty() || responseText.equals("{}") || responseText.equals("[]")) {
                        handler.post(() -> callback.onError("City not found - no air quality data available"));
                        return;
                    }

                    JSONObject json = new JSONObject(responseText);

                    if (!json.has("overall_aqi")) {
                        handler.post(() -> callback.onError("City not found - invalid response from server"));
                        return;
                    }

                    int overallAqi = json.getInt("overall_aqi");

                    if (!json.has("PM2.5") || !json.has("PM10") || !json.has("CO") ||
                            !json.has("NO2") || !json.has("O3") || !json.has("SO2")) {
                        handler.post(() -> callback.onError("City not found - incomplete air quality data"));
                        return;
                    }

                    JSONObject pm25 = json.getJSONObject("PM2.5");
                    JSONObject pm10 = json.getJSONObject("PM10");
                    JSONObject co = json.getJSONObject("CO");
                    JSONObject no2 = json.getJSONObject("NO2");
                    JSONObject o3 = json.getJSONObject("O3");
                    JSONObject so2 = json.getJSONObject("SO2");

                    String result =
                            "AQI: " + overallAqi + "\n" +
                                    "PM2.5: " + pm25.getDouble("concentration") + " (" + pm25.getInt("aqi") + ")\n" +
                                    "PM10: " + pm10.getDouble("concentration") + " (" + pm10.getInt("aqi") + ")\n" +
                                    "CO: " + co.getDouble("concentration") + " (" + co.getInt("aqi") + ")\n" +
                                    "NO₂: " + no2.getDouble("concentration") + " (" + no2.getInt("aqi") + ")\n" +
                                    "O₃: " + o3.getDouble("concentration") + " (" + o3.getInt("aqi") + ")\n" +
                                    "SO₂: " + so2.getDouble("concentration") + " (" + so2.getInt("aqi") + ")";

                    handler.post(() -> callback.onSuccess(result, cityInfo));

                } else if (code == 404) {
                    handler.post(() -> callback.onError("City not found - please check the city name"));
                } else if (code == 400) {
                    handler.post(() -> callback.onError("Invalid city name - please enter a valid city"));
                } else if (code == 401) {
                    handler.post(() -> callback.onError("API authentication failed"));
                } else if (code == 429) {
                    handler.post(() -> callback.onError("Too many requests - please try again later"));
                } else {
                    handler.post(() -> callback.onError("City not found - Error code: " + code));
                }

            } catch (org.json.JSONException e) {
                handler.post(() -> callback.onError("City not found - invalid data received"));
            } catch (java.io.IOException e) {
                handler.post(() -> callback.onError("Network error - please check your connection"));
            } catch (Exception e) {
                handler.post(() -> callback.onError("City not found - Exception: " + e.getMessage()));
            }
        });
    }

    private static String fetchCityInfo(String cityName) {
        try {
            String apiUrl = "https://api.api-ninjas.com/v1/city?name=" +
                    java.net.URLEncoder.encode(cityName, "UTF-8");

            URL url = new URL(apiUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("X-Api-Key", Constants.API_NINJAS_KEY);

            int code = conn.getResponseCode();

            if (code == 200) {
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(conn.getInputStream()));

                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) sb.append(line);
                reader.close();

                String responseText = sb.toString().trim();

                if (responseText.isEmpty() || responseText.equals("[]")) {
                    return "Location: Information not available";
                }

                JSONArray jsonArray = new JSONArray(responseText);

                if (jsonArray.length() > 0) {
                    JSONObject cityData = jsonArray.getJSONObject(0);
                    StringBuilder cityInfo = new StringBuilder();

                    if (cityData.has("name")) {
                        cityInfo.append("City: ").append(cityData.getString("name"));
                    }

                    if (cityData.has("country")) {
                        cityInfo.append("\nCountry: ").append(cityData.getString("country"));
                    }

                    if (cityData.has("population")) {
                        int population = cityData.getInt("population");
                        cityInfo.append("\nPopulation: ").append(String.format("%,d", population));
                    }

                    if (cityData.has("latitude") && cityData.has("longitude")) {
                        double lat = cityData.getDouble("latitude");
                        double lon = cityData.getDouble("longitude");
                        cityInfo.append("\nCoordinates: ").append(String.format("%.4f, %.4f", lat, lon));
                    }

                    if (cityData.has("timezone")) {
                        cityInfo.append("\nTimezone: ").append(cityData.getString("timezone"));
                    }

                    return cityInfo.toString();
                } else {
                    return "Location: Information not available";
                }
            } else {
                return "Location: Information not available";
            }
        } catch (Exception e) {
            return "Location: Information not available";
        }
    }
}