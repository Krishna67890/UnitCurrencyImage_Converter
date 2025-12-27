package com.krishna.unitconverter;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textview.MaterialTextView;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import android.widget.TextView;

public class CurrencyConverterActivity extends AppCompatActivity {

    private TextInputEditText etAmount;
    private TextView tvFromCurrency, tvToCurrency, tvResultCurrency, tvResultCode;
    private MaterialCardView cardFromCurrency, cardToCurrency;
    private MaterialButton btnConvertCurrency;
    private View btnSwapCurrency;
    
    private String fromCurrency = "USD";
    private String toCurrency = "INR";
    private Map<String, Double> exchangeRates;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_currency_converter);

        setupToolbar();
        initializeViews();
        setupExchangeRates();
        setupListeners();
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void initializeViews() {
        etAmount = findViewById(R.id.etAmount);
        tvFromCurrency = findViewById(R.id.tvFromCurrency);
        tvToCurrency = findViewById(R.id.tvToCurrency);
        tvResultCurrency = findViewById(R.id.tvResultCurrency);
        tvResultCode = findViewById(R.id.tvResultCode);
        cardFromCurrency = findViewById(R.id.cardFromCurrency);
        cardToCurrency = findViewById(R.id.cardToCurrency);
        btnConvertCurrency = findViewById(R.id.btnConvertCurrency);
        btnSwapCurrency = findViewById(R.id.btnSwapCurrency);

        // Initial update
        updateUI();
    }

    private void setupExchangeRates() {
        // Base currency is USD
        exchangeRates = new HashMap<>();
        exchangeRates.put("USD", 1.0);
        exchangeRates.put("INR", 83.35);
        exchangeRates.put("EUR", 0.92);
        exchangeRates.put("GBP", 0.79);
        exchangeRates.put("JPY", 151.60);
        exchangeRates.put("CAD", 1.36);
        exchangeRates.put("AUD", 1.53);
        exchangeRates.put("CNY", 7.23);
        exchangeRates.put("AED", 3.67);
        exchangeRates.put("SGD", 1.35);
    }

    private void setupListeners() {
        cardFromCurrency.setOnClickListener(v -> showCurrencySelectionDialog(true));
        cardToCurrency.setOnClickListener(v -> showCurrencySelectionDialog(false));
        
        btnSwapCurrency.setOnClickListener(v -> {
            String temp = fromCurrency;
            fromCurrency = toCurrency;
            toCurrency = temp;
            updateUI();
            performConversion();
        });

        btnConvertCurrency.setOnClickListener(v -> performConversion());
    }

    private void updateUI() {
        tvFromCurrency.setText(fromCurrency);
        tvToCurrency.setText(toCurrency);
        tvResultCode.setText(toCurrency);
    }

    private void performConversion() {
        String amountStr = etAmount.getText().toString().trim();
        if (amountStr.isEmpty()) {
            Toast.makeText(this, "Please enter an amount", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double amount = Double.parseDouble(amountStr);
            double result = convertCurrency(amount, fromCurrency, toCurrency);
            tvResultCurrency.setText(String.format("%.2f", result));
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid number format", Toast.LENGTH_SHORT).show();
        }
    }

    private double convertCurrency(double amount, String from, String to) {
        Double fromRate = exchangeRates.get(from);
        Double toRate = exchangeRates.get(to);

        if (fromRate == null || toRate == null) return 0;

        // Convert to USD first (Base)
        double inUSD = amount / fromRate;
        
        // Convert from USD to target
        return inUSD * toRate;
    }

    private void showCurrencySelectionDialog(boolean isFrom) {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_unit_selection, null); // Reusing existing dialog layout
        dialog.setContentView(view);

        // Customize dialog title if needed (assuming dialog layout is generic)
        // ...

        androidx.appcompat.widget.AppCompatSpinner spinner = view.findViewById(R.id.spinnerUnits);
        MaterialButton btnConfirm = view.findViewById(R.id.btnConfirm);

        List<String> currencies = new ArrayList<>(exchangeRates.keySet());
        java.util.Collections.sort(currencies);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, currencies);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);

        String currentSelection = isFrom ? fromCurrency : toCurrency;
        int position = currencies.indexOf(currentSelection);
        if (position >= 0) {
            spinner.setSelection(position);
        }

        btnConfirm.setOnClickListener(v -> {
            String selected = spinner.getSelectedItem().toString();
            if (isFrom) {
                fromCurrency = selected;
            } else {
                toCurrency = selected;
            }
            updateUI();
            performConversion();
            dialog.dismiss();
        });

        dialog.show();
    }
}