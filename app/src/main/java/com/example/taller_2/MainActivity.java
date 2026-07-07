package com.example.taller_2;

import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private SurveyDbHelper dbHelper;
    private LinearLayout layoutPreguntas;
    private List<EditText> listaRespuestas = new ArrayList<>();
    private List<Long> listaIdPreguntas = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new SurveyDbHelper(this);
        layoutPreguntas = findViewById(R.id.layoutPreguntas);

        Button btnGuardar = findViewById(R.id.btnGuardar);
        Button btnHistorial = findViewById(R.id.btnHistorial);

        cargarPreguntasDesdeBD();

        btnGuardar.setOnClickListener(v -> guardarEncuesta());
        btnHistorial.setOnClickListener(v ->
            startActivity(new Intent(this, HistorialActivity.class))
        );
    }

    /**
     * Lee las preguntas de la base de datos y genera dinámicamente
     * un TextView y un EditText por cada pregunta encontrada.
     */
    private void cargarPreguntasDesdeBD() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.query(
            SurveyContract.PreguntasEntry.TABLE_NAME,
            null,
            null,
            null,
            null,
            null,
            SurveyContract.PreguntasEntry.COLUMN_ID_PREG + " ASC"
        );

        listaRespuestas.clear();
        listaIdPreguntas.clear();
        layoutPreguntas.removeAllViews();

        int numeroPregunta = 1;

        while (cursor.moveToNext()) {
            long idPregunta = cursor.getLong(
                cursor.getColumnIndexOrThrow(SurveyContract.PreguntasEntry.COLUMN_ID_PREG)
            );
            String textoPregunta = cursor.getString(
                cursor.getColumnIndexOrThrow(SurveyContract.PreguntasEntry.COLUMN_TEXTO)
            );

            // --- Crear TextView para mostrar la pregunta ---
            TextView tvPregunta = new TextView(this);
            tvPregunta.setText(numeroPregunta + ". " + textoPregunta);
            tvPregunta.setTextSize(16f);
            tvPregunta.setTypeface(null, Typeface.BOLD);
            tvPregunta.setTextColor(Color.parseColor("#1A237E"));
            tvPregunta.setPadding(0, 32, 0, 8);

            // --- Crear EditText para capturar la respuesta ---
            EditText etRespuesta = new EditText(this);
            etRespuesta.setHint("Escribe tu respuesta aquí...");
            etRespuesta.setTextSize(14f);
            etRespuesta.setPadding(12, 12, 12, 12);
            etRespuesta.setBackgroundColor(Color.parseColor("#FFFFFF"));

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(0, 0, 0, 16);
            etRespuesta.setLayoutParams(params);

            // Agregar vistas al layout dinámicamente
            layoutPreguntas.addView(tvPregunta);
            layoutPreguntas.addView(etRespuesta);

            listaIdPreguntas.add(idPregunta);
            listaRespuestas.add(etRespuesta);

            numeroPregunta++;
        }

        cursor.close();
        db.close();
    }

    /**
     * Valida que todas las preguntas tengan respuesta y
     * guarda la encuesta en la base de datos.
     */
    private void guardarEncuesta() {
        // Validar que no haya campos vacíos
        for (int i = 0; i < listaRespuestas.size(); i++) {
            if (listaRespuestas.get(i).getText().toString().trim().isEmpty()) {
                Toast.makeText(this,
                    "Por favor responde la pregunta " + (i + 1),
                    Toast.LENGTH_SHORT).show();
                return;
            }
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        // Generar timestamp único para agrupar todas las respuestas de esta encuesta
        String fechaActual = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            .format(new Date());

        db.beginTransaction();
        try {
            for (int i = 0; i < listaRespuestas.size(); i++) {
                ContentValues values = new ContentValues();
                values.put(SurveyContract.RespuestasEntry.COLUMN_ID_PREG_FK, listaIdPreguntas.get(i));
                values.put(SurveyContract.RespuestasEntry.COLUMN_RESPUESTA,
                    listaRespuestas.get(i).getText().toString().trim());
                values.put(SurveyContract.RespuestasEntry.COLUMN_FECHA, fechaActual);
                db.insert(SurveyContract.RespuestasEntry.TABLE_NAME, null, values);
            }
            db.setTransactionSuccessful();
            Toast.makeText(this, "✓ ¡Encuesta guardada exitosamente!", Toast.LENGTH_LONG).show();
            limpiarFormulario();

        } finally {
            db.endTransaction();
            db.close();
        }
    }

    private void limpiarFormulario() {
        for (EditText et : listaRespuestas) {
            et.setText("");
        }
    }
}
