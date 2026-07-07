package com.example.taller_2;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class SurveyDbHelper extends SQLiteOpenHelper {

    public static final int DATABASE_VERSION = 1;
    public static final String DATABASE_NAME = "Encuestas.db";

    public SurveyDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Crear las tablas
        db.execSQL(SurveyContract.SQL_CREATE_PREGUNTAS);
        db.execSQL(SurveyContract.SQL_CREATE_RESPUESTAS);

        // Insertar preguntas automáticamente (NO desde la UI)
        db.execSQL("INSERT INTO " + SurveyContract.PreguntasEntry.TABLE_NAME +
            " (" + SurveyContract.PreguntasEntry.COLUMN_ID_PREG + ", " +
            SurveyContract.PreguntasEntry.COLUMN_TEXTO + ") VALUES (1, '¿Cómo califica la atención recibida?')");

        db.execSQL("INSERT INTO " + SurveyContract.PreguntasEntry.TABLE_NAME +
            " (" + SurveyContract.PreguntasEntry.COLUMN_ID_PREG + ", " +
            SurveyContract.PreguntasEntry.COLUMN_TEXTO + ") VALUES (2, '¿Recomendaría nuestro servicio a otras personas?')");

        db.execSQL("INSERT INTO " + SurveyContract.PreguntasEntry.TABLE_NAME +
            " (" + SurveyContract.PreguntasEntry.COLUMN_ID_PREG + ", " +
            SurveyContract.PreguntasEntry.COLUMN_TEXTO + ") VALUES (3, '¿El tiempo de espera fue razonable?')");

        db.execSQL("INSERT INTO " + SurveyContract.PreguntasEntry.TABLE_NAME +
            " (" + SurveyContract.PreguntasEntry.COLUMN_ID_PREG + ", " +
            SurveyContract.PreguntasEntry.COLUMN_TEXTO + ") VALUES (4, '¿Las instalaciones estaban limpias y ordenadas?')");

        db.execSQL("INSERT INTO " + SurveyContract.PreguntasEntry.TABLE_NAME +
            " (" + SurveyContract.PreguntasEntry.COLUMN_ID_PREG + ", " +
            SurveyContract.PreguntasEntry.COLUMN_TEXTO + ") VALUES (5, '¿Volvería a utilizar nuestros servicios?')");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL(SurveyContract.SQL_DELETE_RESPUESTAS);
        db.execSQL(SurveyContract.SQL_DELETE_PREGUNTAS);
        onCreate(db);
    }

    @Override
    public void onDowngrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        onUpgrade(db, oldVersion, newVersion);
    }
}
