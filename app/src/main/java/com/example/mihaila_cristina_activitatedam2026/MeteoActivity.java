package com.example.mihaila_cristina_activitatedam2026;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class MeteoActivity extends AppCompatActivity {
    private static final String API_KEY = "valoare";
    private EditText editOras;
    private Spinner spinnerZile;
    private TextView rezultatTV;
    Button buttonCauta;

    private final Executor executor = Executors.newSingleThreadExecutor();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private String citesteDeLaUrl(String link) throws IOException {
        HttpURLConnection conn = (HttpURLConnection) new URL(link).openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(10000);
        try {
            int cod = conn.getResponseCode();
            if (cod != 200) {
                throw new IOException("Cod HTTP: " + cod);
            }
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream()));
            StringBuilder builder = new StringBuilder();
            String linie;
            while ((linie = reader.readLine()) != null) {
                builder.append(linie);
            }
            reader.close();
            return builder.toString();
        } finally {
            conn.disconnect();
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_meteo);

        editOras= findViewById(R.id.editOras);
        spinnerZile = findViewById(R.id.spinnerZile);
        rezultatTV = findViewById(R.id.rezultatMeteoTV);
        buttonCauta = findViewById(R.id.buttonCauta);

        String[] optiuni = getResources().getStringArray(R.array.zile_array);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, optiuni);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerZile.setAdapter(adapter);

        buttonCauta.setOnClickListener(v -> {
            String nume = editOras.getText().toString().trim();
            if(nume.isEmpty()){
                Toast.makeText(this, "Introduceti un oras", Toast.LENGTH_SHORT).show();
                return;
            }

            String metoda = (spinnerZile.getSelectedItemPosition() == 0) ? "1day" : "5day";

            executor.execute(() -> {
                try{
                    String link = "https://dataservice.accuweather.com/locations/v1/cities/search"
                            + "?apikey=" + API_KEY
                            + "&q=" + URLEncoder.encode(nume, "UTF-8");
                    String raspuns = citesteDeLaUrl(link);

                    JSONArray vector = new JSONArray(raspuns);
                    if(vector.length() == 0){
                        handler.post(() -> rezultatTV.setText("Oras negasit"));
                        return;
                    }
                    JSONObject obiect = vector.getJSONObject(0);
                    String cheieOras = obiect.getString("Key");
                    Log.d("METEO", "Cheia orasului: "+ cheieOras);

                    //aflam vremea
                    String linkVreme = "https://dataservice.accuweather.com/forecasts/v1/daily/"
                            + metoda + "/" + cheieOras
                            + "?apikey=" + API_KEY
                            + "&metric=true";
                    String raspunsVreme = citesteDeLaUrl(linkVreme);

                    //parsare
                    JSONObject radacina = new JSONObject(raspunsVreme);
                    JSONArray zile = radacina.getJSONArray("DailyForecasts");

                    StringBuilder text = new StringBuilder();
                    for (int i = 0; i < zile.length(); i++) {
                        JSONObject zi = zile.getJSONObject(i);
                        String data = zi.getString("Date").substring(0, 10);

                        JSONObject temperatura = zi.getJSONObject("Temperature");
                        double min = temperatura.getJSONObject("Minimum").getDouble("Value");
                        double max = temperatura.getJSONObject("Maximum").getDouble("Value");

                        text.append(data)
                                .append("\nMin: ").append(min).append(" °C")
                                .append("\nMax: ").append(max).append(" °C\n\n");
                    }

                    String rezultatFinal = text.toString();
                    handler.post(() -> rezultatTV.setText(rezultatFinal));
                } catch(Exception e){
                    Log.e("METEO", "Eroare", e);
                    handler.post(() -> rezultatTV.setText("Eroare: "+e.getMessage()));
                }
            });
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}