package com.example.taller_2;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.graphics.Color;
import android.graphics.Typeface;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class HistorialActivity extends AppCompatActivity {

    private SurveyDbHelper dbHelper;
    private LinearLayout layoutHistorial;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historial);

        dbHelper = new SurveyDbHelper(this);
        layoutHistorial = findViewById(R.id.layoutHistorial);

        Button btnRegresar = findViewById(R.id.btnRegresar);
        btnRegresar.setOnClickListener(v -> finish());

        cargarHistorial();
    }

    /**
     * Consulta la BD usando JOIN entre respuestas y preguntas,
     * agrupa por fecha y muestra cada encuesta como un bloque visual.
     */
    private void cargarHistorial() {
        layoutHistorial.removeAllViews();

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        // Consulta JOIN para obtener texto de pregunta y respuesta juntos
        String query =
            "SELECT r." + SurveyContract.RespuestasEntry.COLUMN_FECHA + ", " +
            "p." + SurveyContract.PreguntasEntry.COLUMN_TEXTO + ", " +
            "r." + SurveyContract.RespuestasEntry.COLUMN_RESPUESTA + ", " +
            "p." + SurveyContract.PreguntasEntry.COLUMN_ID_PREG +
            " FROM " + SurveyContract.RespuestasEntry.TABLE_NAME + " r " +
            " INNER JOIN " + SurveyContract.PreguntasEntry.TABLE_NAME + " p " +
            " ON r." + SurveyContract.RespuestasEntry.COLUMN_ID_PREG_FK +
            " = p." + SurveyContract.PreguntasEntry.COLUMN_ID_PREG +
            " ORDER BY r." + SurveyContract.RespuestasEntry.COLUMN_FECHA + " DESC, " +
            "p." + SurveyContract.PreguntasEntry.COLUMN_ID_PREG + " ASC";

        Cursor cursor = db.rawQuery(query, null);

        // Agrupar resultados por fecha en un LinkedHashMap (mantiene orden)
        LinkedHashMap<String, List<String[]>> encuestasPorFecha = new LinkedHashMap<>();

        while (cursor.moveToNext()) {
            String fecha = cursor.getString(0);
            String pregunta = cursor.getString(1);
            String respuesta = cursor.getString(2);

            if (!encuestasPorFecha.containsKey(fecha)) {
                encuestasPorFecha.put(fecha, new ArrayList<>());
            }
            encuestasPorFecha.get(fecha).add(new String[]{pregunta, respuesta});
        }
        cursor.close();
        db.close();

        if (encuestasPorFecha.isEmpty()) {
            TextView tvVacio = new TextView(this);
            tvVacio.setText("No hay encuestas guardadas aún.\nCompleta una encuesta para verla aquí.");
            tvVacio.setTextSize(16f);
            tvVacio.setTextColor(Color.GRAY);
            tvVacio.setPadding(32, 64, 32, 32);
            tvVacio.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            layoutHistorial.addView(tvVacio);
            return;
        }

        // Mostrar cada encuesta como un bloque
        int numeroEncuesta = encuestasPorFecha.size();
        for (Map.Entry<String, List<String[]>> entry : encuestasPorFecha.entrySet()) {
            String fecha = entry.getKey();
            List<String[]> respuestas = entry.getValue();

            // Contenedor de la encuesta
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackgroundColor(Color.WHITE);
            card.setPadding(24, 24, 24, 24);
            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            );
            cardParams.setMargins(0, 0, 0, 24);
            card.setLayoutParams(cardParams);

            // Título con número y fecha
            TextView tvFecha = new TextView(this);
            tvFecha.setText("Encuesta #" + numeroEncuesta + "  |  " + fecha);
            tvFecha.setTextSize(14f);
            tvFecha.setTypeface(null, Typeface.BOLD);
            tvFecha.setTextColor(Color.WHITE);
            tvFecha.setBackgroundColor(Color.parseColor("#1565C0"));
            tvFecha.setPadding(16, 12, 16, 12);
            card.addView(tvFecha);

            // Mostrar cada pregunta y su respuesta
            for (String[] par : respuestas) {
                TextView tvPregunta = new TextView(this);
                tvPregunta.setText("▸ " + par[0]);
                tvPregunta.setTextSize(13f);
                tvPregunta.setTypeface(null, Typeface.BOLD);
                tvPregunta.setTextColor(Color.parseColor("#37474F"));
                tvPregunta.setPadding(16, 16, 16, 4);
                card.addView(tvPregunta);

                TextView tvRespuesta = new TextView(this);
                tvRespuesta.setText("   " + par[1]);
                tvRespuesta.setTextSize(13f);
                tvRespuesta.setTextColor(Color.parseColor("#546E7A"));
                tvRespuesta.setPadding(16, 0, 16, 8);
                card.addView(tvRespuesta);
            }

            layoutHistorial.addView(card);
            numeroEncuesta--;
        }
    }
}
