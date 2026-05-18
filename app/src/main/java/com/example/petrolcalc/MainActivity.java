package com.example.petrolcalc;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    Spinner spinnerPetrolType;
    EditText etPrice, etUsage;
    RadioGroup rgBudi;
    Button btnCalculate, btnReset;
    View layoutResult;
    TextView tvTotalCost, tvBudiRebate, tvTotalSaving;
    DecimalFormat df = new DecimalFormat("0.00");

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

        // Set up Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setTitleTextColor(getResources().getColor(R.color.colorOnPrimary));
        toolbar.setBackgroundColor(ContextCompat.getColor(this, R.color.colorPrimary));

        // Connect UI elements to variables
        spinnerPetrolType = findViewById(R.id.spinnerPetrolType);
        etPrice = findViewById(R.id.etPrice);
        etUsage = findViewById(R.id.etUsage);
        rgBudi = findViewById(R.id.rgBudi);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnReset = findViewById(R.id.btnReset);
        layoutResult = findViewById(R.id.layoutResult);
        tvTotalCost = findViewById(R.id.tvTotalCost);
        tvBudiRebate = findViewById(R.id.tvBudiRebate);
        tvTotalSaving = findViewById(R.id.tvTotalSaving);

        // Set up Spinner
        String[] petrolTypes = {"RON95", "RON97", "Diesel"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, petrolTypes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPetrolType.setAdapter(adapter);

        // Button click events
        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculate();
            }
        });

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                reset();
            }
        });
    }

    private void calculate() {
        String priceStr = etPrice.getText().toString();
        String usageStr = etUsage.getText().toString();

        if (priceStr.isEmpty() || usageStr.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double price = Double.parseDouble(priceStr);
            double usage = Double.parseDouble(usageStr);

            if (price <= 0 || usage <= 0) {
                Toast.makeText(this, "Values must be greater than zero", Toast.LENGTH_SHORT).show();
                return;
            }

            String petrolType = spinnerPetrolType.getSelectedItem().toString();
            boolean isBudiEligible = rgBudi.getCheckedRadioButtonId() == R.id.rbYes;

            // Step 1: Total petrol cost = fuel usage x petrol price per litre
            double totalCost = usage * price;

            // Step 2: BUDI rebate = fuel usage x subsidy rate (RM1.99/l) for RON95 only
            double budiRebate = 0.0;
            if (isBudiEligible && petrolType.equals("RON95")) {
                budiRebate = usage * 1.99;
            }

            // Step 3: Total saving = Total petrol cost - BUDI rebate
            double totalSaving = totalCost - budiRebate;

            tvTotalCost.setText("RM " + df.format(totalCost));
            if (isBudiEligible && petrolType.equals("RON95")) {
                tvBudiRebate.setText("RM " + df.format(budiRebate));
            } else {
                tvBudiRebate.setText("RM 0.00 (Not eligible)");
            }
            tvTotalSaving.setText("RM " + df.format(totalSaving));
            layoutResult.setVisibility(View.VISIBLE);

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers", Toast.LENGTH_SHORT).show();
        }
    }

    private void reset() {
        etPrice.setText("");
        etUsage.setText("");
        spinnerPetrolType.setSelection(0);
        rgBudi.check(R.id.rbNo);
        layoutResult.setVisibility(View.GONE);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_home) {
            Toast.makeText(this, "You are on Home", Toast.LENGTH_SHORT).show();
            return true;
        } else if (id == R.id.action_about) {
            Intent intent = new Intent(this, AboutActivity.class);
            startActivity(intent);
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}
