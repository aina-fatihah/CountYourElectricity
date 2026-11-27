package com.example.countyourelectricity;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class UpdateCalculationRecord extends AppCompatActivity {

    protected Cursor cursor;
    DataHelper dbHelper;
    Button buttonUpdate, buttonBack;
    EditText textMonth, textUnit, textRebate;
    String recordId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_calculation_record);

        dbHelper = new DataHelper(this);

        textMonth = findViewById(R.id.editTextMonth);
        textUnit = findViewById(R.id.editTextUnit);
        textRebate = findViewById(R.id.editTextRebate);
        buttonUpdate = findViewById(R.id.buttonUpdate);
        buttonBack = findViewById(R.id.buttonBack);

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        cursor = db.rawQuery("SELECT * FROM electricity WHERE month = '" +
                getIntent().getStringExtra("month") + "'", null);

        if (cursor.moveToFirst()) {
            recordId = cursor.getString(0);
            textMonth.setText(cursor.getString(1));
            textUnit.setText(cursor.getString(2));
            textRebate.setText(cursor.getString(3));
        }
        cursor.close();

        buttonUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View arg0) {
                String unitStr = textUnit.getText().toString().trim();
                String rebateStr = textRebate.getText().toString().trim();

                if (unitStr.isEmpty() || rebateStr.isEmpty()) {
                    Toast.makeText(getApplicationContext(), "Please fill in all fields", Toast.LENGTH_SHORT).show();
                    return;
                }

                double unit = Double.parseDouble(unitStr);
                double rebate = Double.parseDouble(rebateStr);

                if (unit < 1 || unit > 1000) {
                    textUnit.setError("Unit must be between 1 and 1000 kWh");
                    return;
                }
                if (rebate < 0 || rebate > 5) {
                    textRebate.setError("Rebate must be between 0% and 5%");
                    return;
                }

                double total = 0;
                if (unit <= 200) {
                    total = unit * 0.218;
                } else if (unit <= 300) {
                    total = (200 * 0.218) + ((unit - 200) * 0.334);
                } else if (unit <= 600) {
                    total = (200 * 0.218) + (100 * 0.334) + ((unit - 300) * 0.516);
                } else {
                    total = (200 * 0.218) + (100 * 0.334) + (300 * 0.516) + ((unit - 600) * 0.546);
                }

                double finalCost = total - (total * (rebate / 100.0));

                String totalStr = String.format("%.2f", total);
                String finalStr = String.format("%.2f", finalCost);

                SQLiteDatabase db = dbHelper.getWritableDatabase();
                db.execSQL("UPDATE electricity SET " +
                        "unit='" + unitStr + "', " +
                        "rebate='" + rebateStr + "', " +
                        "total='" + totalStr + "', " +
                        "finalcost='" + finalStr + "' " +
                        "WHERE no='" + recordId + "'");

                Toast.makeText(getApplicationContext(), "Data Successfully Updated", Toast.LENGTH_SHORT).show();
                CalculationRecord.ma.RefreshList();
                finish();
            }
        });

        buttonBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View arg0) {
                finish();
            }
        });
    }
}