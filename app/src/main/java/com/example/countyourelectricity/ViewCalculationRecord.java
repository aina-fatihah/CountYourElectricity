package com.example.countyourelectricity;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class ViewCalculationRecord extends AppCompatActivity {

    protected Cursor cursor;
    DataHelper dbHelper;
    TextView textMonth, textUnit, textRebate, textTotal, textFinal;
    Button btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_calculation_record);

        dbHelper = new DataHelper(this);

        textMonth = findViewById(R.id.textViewMonth);
        textUnit = findViewById(R.id.textViewUnit);
        textRebate = findViewById(R.id.textViewRebate);
        textTotal = findViewById(R.id.textViewTotal);
        textFinal = findViewById(R.id.textViewFinal);
        btnBack = findViewById(R.id.buttonBack);

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        cursor = db.rawQuery("SELECT * FROM electricity WHERE month = '" +
                getIntent().getStringExtra("month") + "'", null);

        if (cursor.moveToFirst()) {
            textMonth.setText(cursor.getString(1));
            textUnit.setText(cursor.getString(2) + " kWh");
            textRebate.setText(cursor.getString(3) + " %");
            textTotal.setText("RM " + cursor.getString(4));
            textFinal.setText("RM " + cursor.getString(5));
        }
        cursor.close();

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
}