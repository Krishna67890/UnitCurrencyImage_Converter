package com.krishna.unitconverter;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import android.widget.TextView;

public class CurrencyConverterFragment extends Fragment {

    private TextInputEditText etAmount;
    private TextView tvFromCurrency, tvToCurrency, tvResultCurrency, tvResultCode;
    private MaterialCardView cardFromCurrency, cardToCurrency;
    private MaterialButton btnConvertCurrency;
    private View btnSwapCurrency;
    
    private String fromCurrency = "USD";
    private String toCurrency = "INR";
    private Map<String, Double> exchangeRates;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_currency_converter, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        initializeViews(view);
        setupExchangeRates();
        setupListeners();
    }

    private void initializeViews(View view) {
        etAmount = view.findViewById(R.id.etAmount);
        tvFromCurrency = view.findViewById(R.id.tvFromCurrency);
        tvToCurrency = view.findViewById(R.id.tvToCurrency);
        tvResultCurrency = view.findViewById(R.id.tvResultCurrency);
        tvResultCode = view.findViewById(R.id.tvResultCode);
        cardFromCurrency = view.findViewById(R.id.cardFromCurrency);
        cardToCurrency = view.findViewById(R.id.cardToCurrency);
        btnConvertCurrency = view.findViewById(R.id.btnConvertCurrency);
        btnSwapCurrency = view.findViewById(R.id.btnSwapCurrency);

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
            Toast.makeText(getContext(), "Please enter an amount", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double amount = Double.parseDouble(amountStr);
            double result = convertCurrency(amount, fromCurrency, toCurrency);
            tvResultCurrency.setText(String.format("%.2f", result));
        } catch (NumberFormatException e) {
            Toast.makeText(getContext(), "Invalid number format", Toast.LENGTH_SHORT).show();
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
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        View view = getLayoutInflater().inflate(R.layout.dialog_unit_selection, null);
        dialog.setContentView(view);

        androidx.appcompat.widget.AppCompatSpinner spinner = view.findViewById(R.id.spinnerUnits);
        MaterialButton btnConfirm = view.findViewById(R.id.btnConfirm);

        List<String> currencies = new ArrayList<>(exchangeRates.keySet());
        java.util.Collections.sort(currencies);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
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