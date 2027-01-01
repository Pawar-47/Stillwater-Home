package app.tabletlauncher.data;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * Optional, cache-backed weather for the Home weather widget. One HTTPS lookup on start when the
 * cache is stale; every failure is silent and falls back to cached or placeholder values.
 */
public final class WeatherRepository {
    private static final long MAX_AGE_MS = 30L * 60L * 1000L;
    private static final String FILE = "stillwater_weather";

    public static final class Weather {
        public final String city;
        public final float temperatureC;
        public final float highC;
        public final float lowC;
        public final int code;
        public final String condition;
        public final long fetchedAt;

        Weather(String city, float temperatureC, float highC, float lowC, int code,
                String condition, long fetchedAt) {
            this.city = city;
            this.temperatureC = temperatureC;
            this.highC = highC;
            this.lowC = lowC;
            this.code = code;
            this.condition = condition;
            this.fetchedAt = fetchedAt;
        }

        JSONObject toJson() throws Exception {
            JSONObject object = new JSONObject();
            object.put("city", city);
            object.put("temp", temperatureC);
            object.put("high", highC);
            object.put("low", lowC);
            object.put("code", code);
            object.put("condition", condition);
            object.put("fetchedAt", fetchedAt);
            return object;
        }

        static Weather fromJson(JSONObject object) {
            return new Weather(
                    object.optString("city", "Weather"),
                    (float) object.optDouble("temp", 0),
                    (float) object.optDouble("high", 0),
                    (float) object.optDouble("low", 0),
                    object.optInt("code", 0),
                    object.optString("condition", ""),
                    object.optLong("fetchedAt", 0));
        }
    }

    private WeatherRepository() {
    }

    public static Weather cached(Context context) {
        SharedPreferences preferences = context.getApplicationContext()
                .getSharedPreferences(FILE, Context.MODE_PRIVATE);
        String raw = preferences.getString("weather", null);
        if (raw == null) {
            return null;
        }
        try {
            return Weather.fromJson(new JSONObject(raw));
        } catch (Exception e) {
            return null;
        }
    }

    public static boolean isStale(Weather weather) {
        return weather == null || System.currentTimeMillis() - weather.fetchedAt > MAX_AGE_MS;
    }

    public static void save(Context context, Weather weather) {
        try {
            context.getApplicationContext().getSharedPreferences(FILE, Context.MODE_PRIVATE)
                    .edit().putString("weather", weather.toJson().toString()).apply();
        } catch (Exception ignored) {
            // Cache save is best effort.
        }
    }

    /** Blocking network call; invoke from a background thread. Returns null on any failure. */
    public static Weather fetch() {
        try {
            JSONObject geo = null;
            try {
                geo = new JSONObject(get("https://ipapi.co/json/", 6000));
            } catch (Exception ignored) {
                // Try secondary provider.
            }
            if (geo == null) {
                try {
                    geo = new JSONObject(get("https://ipwho.is/", 6000));
                } catch (Exception ignored) {
                    // Offline.
                }
            }
            if (geo == null) {
                return null;
            }
            String city = geo.optString("city", "");
            if (city.isEmpty()) {
                city = geo.optString("region", "Local");
            }
            double latitude = geo.optDouble("latitude", Double.NaN);
            double longitude = geo.optDouble("longitude", Double.NaN);
            if (Double.isNaN(latitude) || Double.isNaN(longitude)) {
                return null;
            }
            String url = "https://api.open-meteo.com/v1/forecast?latitude=" + latitude
                    + "&longitude=" + longitude
                    + "&current=temperature_2m,weather_code"
                    + "&daily=temperature_2m_max,temperature_2m_min"
                    + "&timezone=auto&forecast_days=1";
            JSONObject forecast = new JSONObject(get(url, 8000));
            JSONObject current = forecast.optJSONObject("current");
            JSONObject daily = forecast.optJSONObject("daily");
            if (current == null) {
                return null;
            }
            float temp = (float) current.optDouble("temperature_2m", 0);
            int code = current.optInt("weather_code", 0);
            float high = temp;
            float low = temp;
            if (daily != null) {
                JSONArray highs = daily.optJSONArray("temperature_2m_max");
                JSONArray lows = daily.optJSONArray("temperature_2m_min");
                if (highs != null && highs.length() > 0) {
                    high = (float) highs.optDouble(0, temp);
                }
                if (lows != null && lows.length() > 0) {
                    low = (float) lows.optDouble(0, temp);
                }
            }
            return new Weather(city, temp, high, low, code, conditionFor(code), System.currentTimeMillis());
        } catch (Exception | OutOfMemoryError e) {
            return null;
        }
    }

    private static String get(String urlString, int timeoutMs) throws Exception {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) new URL(urlString).openConnection();
            connection.setConnectTimeout(timeoutMs);
            connection.setReadTimeout(timeoutMs);
            connection.setRequestProperty("User-Agent", "StillwaterHome/1.0 (Android launcher weather widget)");
            connection.setRequestProperty("Accept", "application/json");
            connection.setInstanceFollowRedirects(true);
            int code = connection.getResponseCode();
            if (code < 200 || code >= 300) {
                throw new IllegalStateException("HTTP " + code);
            }
            try (InputStream in = connection.getInputStream()) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buffer = new byte[4096];
                int total = 0;
                int read;
                while ((read = in.read(buffer)) != -1) {
                    total += read;
                    if (total > 256 * 1024) {
                        throw new IllegalStateException("Response too large");
                    }
                    out.write(buffer, 0, read);
                }
                return out.toString(StandardCharsets.UTF_8.name());
            }
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    public static String conditionFor(int code) {
        if (code == 0) {
            return "Clear";
        }
        if (code == 1) {
            return "Mainly Clear";
        }
        if (code == 2) {
            return "Partly Cloudy";
        }
        if (code == 3) {
            return "Overcast";
        }
        if (code == 45 || code == 48) {
            return "Fog";
        }
        if (code >= 51 && code <= 57) {
            return "Drizzle";
        }
        if (code >= 61 && code <= 67) {
            return "Rain";
        }
        if (code >= 71 && code <= 77) {
            return "Snow";
        }
        if (code >= 80 && code <= 82) {
            return "Showers";
        }
        if (code == 85 || code == 86) {
            return "Snow Showers";
        }
        if (code >= 95) {
            return "Thunderstorm";
        }
        return "Local Weather";
    }
}
