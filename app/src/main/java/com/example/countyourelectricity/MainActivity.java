package com.example.countyourelectricity;

import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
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

public class MainActivity extends AppCompatActivity {

    DataHelper dbHelper;
    Spinner spinnerMonth;
    EditText editKWH, editREBATE;
    Button calculateBtn;
    TextView textView5, textView6;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DataHelper(this);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        editKWH = findViewById(R.id.editKWH);
        editREBATE = findViewById(R.id.editREBATE);
        calculateBtn = findViewById(R.id.calculateBtn);
        textView5 = findViewById(R.id.textView5);
        textView6 = findViewById(R.id.textView6);

        // Months List
        String[] months = {"Jan", "Feb", "Mar", "Apr", "May", "Jun",
                "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(adapter);

        // Input box will be emptied when user type the unit
        editKWH.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus && editKWH.getText().toString().equals("min 1 max 1000")) {
                editKWH.setText("");
            }
        });
        editREBATE.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus && editREBATE.getText().toString().equals("min 0 max 5")) {
                editREBATE.setText("");
            }
        });

        // When user click the calculate button, the system will calculate and save the data
        calculateBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateAndSave();
            }
        });
    }

    private void calculateAndSave() {
        String month = spinnerMonth.getSelectedItem().toString();
        String unitStr = editKWH.getText().toString().trim();
        String rebateStr = editREBATE.getText().toString().trim();

        // Input validation to ensure no empty fields
        if (unitStr.isEmpty() || unitStr.equals("min 1 max 1000")) {
            editKWH.setError("Please enter electricity unit (kWh)");
            editKWH.requestFocus();
            return;
        }
        if (rebateStr.isEmpty() || rebateStr.equals("min 0 max 5")) {
            editREBATE.setError("Please enter rebate percentage (0 - 5)");
            editREBATE.requestFocus();
            return;
        }

        double unit, rebate;
        try {
            unit = Double.parseDouble(unitStr);
            rebate = Double.parseDouble(rebateStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers only", Toast.LENGTH_SHORT).show();
            return;
        }

        // Input validation to ensure the value entered is correct
        if (unit < 1 || unit > 1000) {
            editKWH.setError("Unit must be between 1 and 1000 kWh");
            editKWH.requestFocus();
            return;
        }
        if (rebate < 0 || rebate > 5) {
            editREBATE.setError("Rebate must be between 0% and 5%");
            editREBATE.requestFocus();
            return;
        }

        // Electricity calculation (sen/kWh -> RM)
        double totalCharges = 0.0;
        if (unit <= 200) {
            totalCharges = unit * 0.218;
        } else if (unit <= 300) {
            totalCharges = (200 * 0.218) + ((unit - 200) * 0.334);
        } else if (unit <= 600) {
            totalCharges = (200 * 0.218) + (100 * 0.334) + ((unit - 300) * 0.516);
        } else {
            totalCharges = (200 * 0.218) + (100 * 0.334) + (300 * 0.516) + ((unit - 600) * 0.546);
        }

        // Final calculation after rebate calculation
        double finalCost = totalCharges - (totalCharges * (rebate / 100.0));

        String totalStr = String.format("%.2f", totalCharges);
        String finalStr = String.format("%.2f", finalCost);

        // Display result on the same page of the calculation
        textView5.setText("Total Charges (RM): " + totalStr);
        textView6.setText("Final Cost (RM): " + finalStr);

        // Save record in the database SQLite
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.execSQL("INSERT INTO electricity (month, unit, rebate, total, finalcost) VALUES ('" +
                month + "','" +
                unitStr + "','" +
                rebateStr + "','" +
                totalStr + "','" +
                finalStr + "')");

        Toast.makeText(getApplicationContext(), "Data Successfully Added", Toast.LENGTH_SHORT).show();

        // Update in CalculationRecord page
        if (CalculationRecord.ma != null) {
            CalculationRecord.ma.RefreshList();
        }
    }
}