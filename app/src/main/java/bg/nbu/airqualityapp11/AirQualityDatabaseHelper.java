package bg.nbu.airqualityapp11;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.content.ContentValues;
import android.database.Cursor;
import android.util.Log;

public class AirQualityDatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "airquality.db";
    private static final int DB_VERSION = 1;
    private static final String TAG = "AirQualityDB";

    public AirQualityDatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE results (_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "city TEXT, result TEXT);");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
    }

    public boolean saveResult(String city, String result) {
        if (city == null || city.trim().isEmpty()) {
            Log.e(TAG, "Cannot save: city is null or empty");
            return false;
        }

        if (result == null || result.trim().isEmpty()) {
            Log.e(TAG, "Cannot save: result is null or empty");
            return false;
        }

        if (isErrorResult(result)) {
            Log.e(TAG, "Cannot save: result contains error - " + result);
            return false;
        }

        if (!containsValidAirQualityData(result)) {
            Log.e(TAG, "Cannot save: result does not contain valid air quality data - " + result);
            return false;
        }

        try {
            SQLiteDatabase db = getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put("city", city.trim());
            values.put("result", result.trim());

            long rowId = db.insert("results", null, values);
            db.close();

            if (rowId != -1) {
                Log.d(TAG, "Successfully saved data for city: " + city);
                return true;
            } else {
                Log.e(TAG, "Failed to insert data into database");
                return false;
            }
        } catch (Exception e) {
            Log.e(TAG, "Exception while saving to database", e);
            return false;
        }
    }

    private boolean isErrorResult(String result) {
        if (result == null) return true;
        String lowerResult = result.toLowerCase().trim();

        return lowerResult.contains("error") ||
                lowerResult.contains("exception") ||
                lowerResult.contains("not found") ||
                lowerResult.contains("invalid") ||
                lowerResult.contains("failed") ||
                lowerResult.contains("city not found") ||
                lowerResult.contains("no data") ||
                lowerResult.contains("unable to fetch") ||
                lowerResult.contains("connection") ||
                lowerResult.startsWith("error code:") ||
                lowerResult.startsWith("exception:") ||
                lowerResult.matches(".*error\\s*code\\s*:\\s*\\d+.*") ||
                lowerResult.matches(".*http\\s*error.*");
    }

    private boolean containsValidAirQualityData(String result) {
        if (result == null || result.trim().isEmpty()) {
            return false;
        }

        String data = result.trim();
        boolean hasAQI = data.contains("AQI:") || data.matches(".*AQI\\s*:\\s*\\d+.*");
        boolean hasPollutants = data.contains("PM2.5") ||
                data.contains("PM10") ||
                data.contains("CO:") ||
                data.contains("NO₂:") ||
                data.contains("O₃:") ||
                data.contains("SO₂:");

        return hasAQI && hasPollutants;
    }

    public int getCityResultCount(String cityName) {
        if (cityName == null || cityName.trim().isEmpty()) {
            return 0;
        }

        int count = 0;
        try {
            SQLiteDatabase db = getReadableDatabase();
            Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM results WHERE city = ?",
                    new String[]{cityName.trim()});

            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }

            cursor.close();
            db.close();
        } catch (Exception e) {
            Log.e(TAG, "Exception while getting city result count", e);
        }

        return count;
    }

    public boolean deleteCity(String cityName) {
        if (cityName == null || cityName.trim().isEmpty()) {
            return false;
        }

        try {
            SQLiteDatabase db = getWritableDatabase();
            int deletedRows = db.delete("results", "city = ?", new String[]{cityName.trim()});
            db.close();

            Log.d(TAG, "Deleted " + deletedRows + " rows for city: " + cityName);
            return deletedRows > 0;
        } catch (Exception e) {
            Log.e(TAG, "Exception while deleting city", e);
            return false;
        }
    }

    public String getCityDetails(String cityName) {
        if (cityName == null || cityName.trim().isEmpty()) {
            return null;
        }

        try {
            SQLiteDatabase db = getReadableDatabase();
            Cursor cursor = db.rawQuery("SELECT result FROM results WHERE city = ? LIMIT 1",
                    new String[]{cityName.trim()});

            if (cursor.moveToFirst()) {
                String result = cursor.getString(0);
                cursor.close();
                db.close();
                return result;
            }

            cursor.close();
            db.close();
        } catch (Exception e) {
            Log.e(TAG, "Exception while getting city details", e);
        }

        return null;
    }
}