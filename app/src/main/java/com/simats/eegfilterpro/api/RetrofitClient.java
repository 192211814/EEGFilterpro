package com.simats.eegfilterpro.api;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import java.util.concurrent.TimeUnit;

/**
 * Singleton Retrofit client for API communication
 */
public class RetrofitClient {
    
    // Base URL for Android emulator or physical device on the same Wi-Fi
    public static final String BASE_URL = "http://180.235.121.253:8155/";
    
    private static RetrofitClient instance;
    private final ApiService apiService;

    private static android.content.Context appContext;

    public static void init(android.content.Context context) {
        appContext = context.getApplicationContext();
    }

    private RetrofitClient() {
        // Create logging interceptor for debugging
        HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

        // Build OkHttp client with timeouts and token interceptor
        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .connectTimeout(60, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .addInterceptor(loggingInterceptor)
                .addInterceptor(chain -> {
                    okhttp3.Request original = chain.request();
                    if (appContext != null) {
                        String token = appContext.getSharedPreferences("AuthPrefs", android.content.Context.MODE_PRIVATE)
                                .getString("token", null);
                        if (token != null) {
                            okhttp3.Request request = original.newBuilder()
                                    .header("Authorization", "Bearer " + token)
                                    .build();
                            return chain.proceed(request);
                        }
                    }
                    return chain.proceed(original);
                })
                .build();

        // Build Retrofit instance
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        apiService = retrofit.create(ApiService.class);
    }

    public static synchronized RetrofitClient getInstance() {
        if (instance == null) {
            instance = new RetrofitClient();
        }
        return instance;
    }

    public ApiService getApiService() {
        return apiService;
    }

    /**
     * Update base URL for physical device testing
     * Call this before using the API if testing on a physical device
     */
    public static void updateBaseUrl(String newBaseUrl) {
        // This requires creating a new instance
        // For now, just log the recommendation
        android.util.Log.w("RetrofitClient", 
            "To use a different base URL (" + newBaseUrl + "), modify BASE_URL constant and rebuild");
    }

}
