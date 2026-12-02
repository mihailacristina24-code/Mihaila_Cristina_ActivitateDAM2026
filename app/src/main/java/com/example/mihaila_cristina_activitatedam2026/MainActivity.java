package com.example.mihaila_cristina_activitatedam2026;

import java.util.ArrayList;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.view.Menu;
import android.view.MenuItem;
import androidx.appcompat.widget.Toolbar;

public class MainActivity extends AppCompatActivity {

    public static final String CHEIE_COMPUTER = "computer";

    public static final String CHEIE_LISTA = "lista_computere";

    private final ArrayList<Computer> listaComputere = new ArrayList<>();
    private TextView rezultatTV;
    private Toolbar toolbar;

    private final ActivityResultLauncher<Intent> launcherAdaugare =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Bundle bundle = result.getData().getExtras();
                    if (bundle != null) {
                        Computer computer = bundle.getParcelable(CHEIE_COMPUTER);
                        if (computer != null) {
                            listaComputere.add(computer);
                            rezultatTV.setText(computer.toString());
                            Toast.makeText(this, computer.toString(), Toast.LENGTH_LONG).show();
                        }
                    }
                }
            });

    private final ActivityResultLauncher<Intent> launcherLista =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    ArrayList<Computer> actualizata =
                            result.getData().getParcelableArrayListExtra(CHEIE_LISTA);
                    if (actualizata != null) {
                        listaComputere.clear();
                        listaComputere.addAll(actualizata);
                        if (listaComputere.isEmpty()) {
                            rezultatTV.setText("Niciun computer adaugat inca.");
                        }
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        rezultatTV = findViewById(R.id.rezultatTV);
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
    //2 metode pentru tool bar
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.meniu_principal, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.meniu_introducere) {
            deschidereActivitate(null);
            return true;
        } else if (id == R.id.meniu_introducere_ai) {
            deschidereActivitateAI(null);
            return true;
        } else if (id == R.id.meniu_lista) {
            deschideLista(null);
            return true;
        } else if (id == R.id.meniu_imagini) {
            deschideImagini(null);
            return true;
        } else if (id == R.id.meniu_meteo) {
            startActivity(new Intent(this, MeteoActivity.class));
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    // Activitatea de introducere date - varianta clasica (manuala)
    public void deschidereActivitate(View view) {
        launcherAdaugare.launch(new Intent(this, IntroducereDate.class));
    }

    // Activitatea de introducere date - varianta cu design realizat cu AI
    public void deschidereActivitateAI(View view) {
        launcherAdaugare.launch(new Intent(this, IntroducereDateAI.class));
    }

    public void deschideLista(View view) {
        Intent it = new Intent(this, ListaComputere.class);
        it.putParcelableArrayListExtra(CHEIE_LISTA, listaComputere);
        launcherLista.launch(it);
    }

    //deschide activitate cu lista de imagini
    public void deschideImagini(View view){
        startActivity(new Intent(this, ImaginiActivity.class));
    }

    //deschide activitatea meteo
    public void deschideMeteo(View view){
        startActivity(new Intent(this, MeteoActivity.class));
    }
}
