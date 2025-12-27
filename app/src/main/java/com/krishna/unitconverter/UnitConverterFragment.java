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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textview.MaterialTextView;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UnitConverterFragment extends Fragment {

    // UI Components
    private MaterialButtonToggleGroup categoryToggleGroup1, categoryToggleGroup2;
    private TextInputEditText etInput;
    private MaterialTextView tvInputUnit, tvOutputUnit, tvResult;
    private MaterialButton btnConvert, btnSwap, btnSelectFromUnit, btnSelectToUnit;
    private RecyclerView rvHistory;
    private HistoryAdapter historyAdapter;

    // Data
    private String currentCategory = "Length";
    private String fromUnit = "Meters";
    private String toUnit = "Feet";
    private List<ConversionHistory> historyList = new ArrayList<>();

    // Unit Maps
    private Map<String, Map<String, Double>> conversionFactors = new HashMap<>();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_unit_converter, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        initializeViews(view);
        setupConversionFactors();
        setupClickListeners(view);
        setupRecyclerView();
    }

    private void initializeViews(View view) {
        // Initialize toggle groups
        categoryToggleGroup1 = view.findViewById(R.id.categoryToggleGroup);
        categoryToggleGroup2 = view.findViewById(R.id.categoryToggleGroup2);

        // Initialize input/output views
        etInput = view.findViewById(R.id.etInput);
        tvInputUnit = view.findViewById(R.id.tvInputUnit);
        tvOutputUnit = view.findViewById(R.id.tvOutputUnit);
        tvResult = view.findViewById(R.id.tvResult);

        // Initialize buttons
        btnConvert = view.findViewById(R.id.btnConvert);
        btnSwap = view.findViewById(R.id.btnSwap);
        btnSelectFromUnit = view.findViewById(R.id.btnSelectFromUnit);
        btnSelectToUnit = view.findViewById(R.id.btnSelectToUnit);

        // Initialize recycler view
        rvHistory = view.findViewById(R.id.rvHistory);

        // Setup toggle groups
        setupCategoryToggleGroups();
    }

    private void setupCategoryToggleGroups() {
        // First toggle group
        categoryToggleGroup1.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                if (checkedId == R.id.btnLength) {
                    currentCategory = "Length";
                    updateUnitSelection("Meters", "Feet");
                } else if (checkedId == R.id.btnWeight) {
                    currentCategory = "Weight";
                    updateUnitSelection("Kilograms", "Pounds");
                } else if (checkedId == R.id.btnTemperature) {
                    currentCategory = "Temperature";
                    updateUnitSelection("Celsius", "Fahrenheit");
                }
            }
        });

        // Second toggle group
        categoryToggleGroup2.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (isChecked) {
                if (checkedId == R.id.btnVolume) {
                    currentCategory = "Volume";
                    updateUnitSelection("Liters", "Gallons");
                } else if (checkedId == R.id.btnArea) {
                    currentCategory = "Area";
                    updateUnitSelection("Square Meters", "Square Feet");
                } else if (checkedId == R.id.btnCurrency) {
                     // Since this button is now "Info" or removed from logic, we can ignore it or show info
                     // For now, let's just ignore it or default to something safe
                }
            }
        });
    }

    private void setupConversionFactors() {
        // Length conversion factors (to meters)
        Map<String, Double> lengthFactors = new HashMap<>();
        lengthFactors.put("Meters", 1.0);
        lengthFactors.put("Kilometers", 1000.0);
        lengthFactors.put("Centimeters", 0.01);
        lengthFactors.put("Millimeters", 0.001);
        lengthFactors.put("Miles", 1609.34);
        lengthFactors.put("Yards", 0.9144);
        lengthFactors.put("Feet", 0.3048);
        lengthFactors.put("Inches", 0.0254);
        conversionFactors.put("Length", lengthFactors);

        // Weight conversion factors (to kilograms)
        Map<String, Double> weightFactors = new HashMap<>();
        weightFactors.put("Kilograms", 1.0);
        weightFactors.put("Grams", 0.001);
        weightFactors.put("Milligrams", 0.000001);
        weightFactors.put("Pounds", 0.453592);
        weightFactors.put("Ounces", 0.0283495);
        weightFactors.put("Tons", 1000.0);
        conversionFactors.put("Weight", weightFactors);

        // Temperature conversion formulas
        Map<String, Double> tempFactors = new HashMap<>();
        tempFactors.put("Celsius", 1.0);
        tempFactors.put("Fahrenheit", 1.0);
        tempFactors.put("Kelvin", 1.0);
        conversionFactors.put("Temperature", tempFactors);

        // Volume conversion factors (to liters)
        Map<String, Double> volumeFactors = new HashMap<>();
        volumeFactors.put("Liters", 1.0);
        volumeFactors.put("Milliliters", 0.001);
        volumeFactors.put("Gallons", 3.78541);
        volumeFactors.put("Quarts", 0.946353);
        volumeFactors.put("Pints", 0.473176);
        volumeFactors.put("Cups", 0.236588);
        conversionFactors.put("Volume", volumeFactors);

        // Area conversion factors (to square meters)
        Map<String, Double> areaFactors = new HashMap<>();
        areaFactors.put("Square Meters", 1.0);
        areaFactors.put("Square Kilometers", 1000000.0);
        areaFactors.put("Square Feet", 0.092903);
        areaFactors.put("Square Miles", 2589990.0);
        areaFactors.put("Acres", 4046.86);
        areaFactors.put("Hectares", 10000.0);
        conversionFactors.put("Area", areaFactors);
    }

    private void setupClickListeners(View view) {
        // Convert button
        btnConvert.setOnClickListener(v -> performConversion());

        // Swap button
        btnSwap.setOnClickListener(v -> swapUnits());

        // Unit selection buttons
        btnSelectFromUnit.setOnClickListener(v -> showUnitSelectionDialog(true));
        btnSelectToUnit.setOnClickListener(v -> showUnitSelectionDialog(false));

        // Clear history button
        view.findViewById(R.id.btnClearHistory).setOnClickListener(v -> clearHistory());
    }

    private void setupRecyclerView() {
        rvHistory.setLayoutManager(new LinearLayoutManager(getContext()));
        historyAdapter = new HistoryAdapter(historyList);
        rvHistory.setAdapter(historyAdapter);
    }

    private void updateUnitSelection(String newFromUnit, String newToUnit) {
        fromUnit = newFromUnit;
        toUnit = newToUnit;
        tvInputUnit.setText(fromUnit);
        tvOutputUnit.setText(toUnit);
        performConversion(); // Auto-convert on category change
    }

    private void performConversion() {
        String inputStr = etInput.getText().toString().trim();

        if (inputStr.isEmpty()) {
            tvResult.setText("0.00");
            return;
        }

        try {
            double inputValue = Double.parseDouble(inputStr);
            double result = convertUnit(inputValue, fromUnit, toUnit);

            // Format result
            String formattedResult = String.format("%.4f", result);
            tvResult.setText(formattedResult);

            // Add to history
            addToHistory(inputValue, fromUnit, result, toUnit);

        } catch (NumberFormatException e) {
            Toast.makeText(getContext(), "Please enter a valid number", Toast.LENGTH_SHORT).show();
        }
    }

    private double convertUnit(double value, String from, String to) {
        if (currentCategory.equals("Temperature")) {
            return convertTemperature(value, from, to);
        }

        Map<String, Double> factors = conversionFactors.get(currentCategory);
        if (factors == null) return 0;

        // Convert to base unit first
        double baseValue = value * factors.get(from);
        // Convert from base to target
        return baseValue / factors.get(to);
    }

    private double convertTemperature(double value, String from, String to) {
        // Convert to Celsius first
        double celsius;
        switch (from) {
            case "Fahrenheit":
                celsius = (value - 32) * 5/9;
                break;
            case "Kelvin":
                celsius = value - 273.15;
                break;
            default: // Celsius
                celsius = value;
                break;
        }

        // Convert from Celsius to target
        switch (to) {
            case "Fahrenheit":
                return (celsius * 9/5) + 32;
            case "Kelvin":
                return celsius + 273.15;
            default: // Celsius
                return celsius;
        }
    }

    private void swapUnits() {
        String temp = fromUnit;
        fromUnit = toUnit;
        toUnit = temp;

        tvInputUnit.setText(fromUnit);
        tvOutputUnit.setText(toUnit);

        performConversion();
    }

    private void showUnitSelectionDialog(boolean isFromUnit) {
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        View view = getLayoutInflater().inflate(R.layout.dialog_unit_selection, null);
        dialog.setContentView(view);

        androidx.appcompat.widget.AppCompatSpinner spinner = view.findViewById(R.id.spinnerUnits);
        MaterialButton btnConfirm = view.findViewById(R.id.btnConfirm);

        // Get units for current category
        List<String> units = new ArrayList<>(conversionFactors.get(currentCategory).keySet());
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, units);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);

        // Set current selection
        String currentUnit = isFromUnit ? fromUnit : toUnit;
        int position = units.indexOf(currentUnit);
        if (position >= 0) {
            spinner.setSelection(position);
        }

        btnConfirm.setOnClickListener(v -> {
            String selectedUnit = spinner.getSelectedItem().toString();
            if (isFromUnit) {
                fromUnit = selectedUnit;
                tvInputUnit.setText(fromUnit);
            } else {
                toUnit = selectedUnit;
                tvOutputUnit.setText(toUnit);
            }
            dialog.dismiss();
            performConversion();
        });

        dialog.show();
    }

    private void addToHistory(double inputValue, String inputUnit,
                              double outputValue, String outputUnit) {
        ConversionHistory history = new ConversionHistory(
                currentCategory,
                String.format("%.2f %s = %.4f %s",
                        inputValue, inputUnit, outputValue, outputUnit),
                System.currentTimeMillis()
        );

        historyList.add(0, history); // Add to beginning
        if (historyList.size() > 10) {
            historyList.remove(historyList.size() - 1); // Keep only last 10
        }

        historyAdapter.notifyDataSetChanged();
    }

    private void clearHistory() {
        historyList.clear();
        historyAdapter.notifyDataSetChanged();
        Toast.makeText(getContext(), "History cleared", Toast.LENGTH_SHORT).show();
    }
}