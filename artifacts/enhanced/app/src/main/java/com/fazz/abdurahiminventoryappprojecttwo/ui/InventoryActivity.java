package com.fazz.abdurahiminventoryappprojecttwo.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.fazz.abdurahiminventoryappprojecttwo.R;
import com.fazz.abdurahiminventoryappprojecttwo.algorithms.InventorySorter;
import com.fazz.abdurahiminventoryappprojecttwo.data.InventoryItem;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * Inventory dashboard. Displays state from {@link InventoryViewModel} and forwards user actions
 * to it; it does not touch the database or send alerts itself.
 */
public class InventoryActivity extends AuthenticatedActivity {

    private static final String STATE_BOUND_ITEM_ID = "boundItemId";
    private static final int NO_ITEM = -1;

    private EditText itemNameEditText;
    private EditText quantityEditText;
    private EditText reorderThresholdEditText;
    private TextView formHeading;
    private TextView needsReorderEmpty;
    private Button updateItemButton;
    private Spinner sortSpinner;
    private InventoryAdapter inventoryAdapter;
    private NeedsReorderAdapter needsReorderAdapter;
    private InventoryViewModel viewModel;
    private boolean suppressSortCallback;

    /** Item whose values are currently in the form, so rotation does not overwrite unsaved edits. */
    private int boundItemId = NO_ITEM;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_inventory);
        InsetsHelper.applySystemBarPadding(findViewById(R.id.inventoryMain));
        if (savedInstanceState != null) {
            boundItemId = savedInstanceState.getInt(STATE_BOUND_ITEM_ID, NO_ITEM);
        }

        itemNameEditText = findViewById(R.id.editTextItemName);
        quantityEditText = findViewById(R.id.editTextQuantity);
        reorderThresholdEditText = findViewById(R.id.editTextReorderThreshold);
        formHeading = findViewById(R.id.textAddItemHeading);
        updateItemButton = findViewById(R.id.buttonUpdateItem);
        needsReorderEmpty = findViewById(R.id.textNeedsReorderEmpty);
        sortSpinner = findViewById(R.id.spinnerSort);
        EditText searchEditText = findViewById(R.id.editTextSearch);
        TextView signedInTextView = findViewById(R.id.textSignedInAs);
        Button addItemButton = findViewById(R.id.buttonAddItem);
        Button clearSelectionButton = findViewById(R.id.buttonClearSelection);
        Button reportsButton = findViewById(R.id.buttonReports);
        Button exportCsvButton = findViewById(R.id.buttonExportCsv);
        Button settingsButton = findViewById(R.id.buttonSettings);
        RecyclerView inventoryRecyclerView = findViewById(R.id.recyclerViewInventory);
        RecyclerView needsReorderRecyclerView = findViewById(R.id.recyclerViewNeedsReorder);

        signedInTextView.setText(getString(R.string.signed_in_as, container.sessionManager.getUsername()));

        viewModel = new ViewModelProvider(this, new AppViewModelFactory(container))
                .get(InventoryViewModel.class);

        inventoryAdapter = new InventoryAdapter(new InventoryAdapter.InventoryClickListener() {
            @Override
            public void onItemSelected(InventoryItem item) {
                viewModel.select(item);
            }

            @Override
            public void onDeleteClicked(InventoryItem item) {
                confirmDelete(item);
            }
        });
        inventoryRecyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        inventoryRecyclerView.setAdapter(inventoryAdapter);

        needsReorderAdapter = new NeedsReorderAdapter(item -> viewModel.select(item));
        needsReorderRecyclerView.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        needsReorderRecyclerView.setAdapter(needsReorderAdapter);

        ArrayAdapter<CharSequence> sortAdapter = ArrayAdapter.createFromResource(
                this, R.array.sort_options, android.R.layout.simple_spinner_item);
        sortAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sortSpinner.setAdapter(sortAdapter);
        sortSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (suppressSortCallback) {
                    return;
                }
                viewModel.setSortField(fieldForPosition(position));
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                viewModel.setSearchQuery(s == null ? "" : s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        addItemButton.setOnClickListener(view -> viewModel.addItem(
                itemNameEditText.getText().toString(),
                quantityEditText.getText().toString(),
                reorderThresholdEditText.getText().toString()));
        updateItemButton.setOnClickListener(view -> viewModel.updateSelectedItem(
                itemNameEditText.getText().toString(),
                quantityEditText.getText().toString(),
                reorderThresholdEditText.getText().toString()));
        clearSelectionButton.setOnClickListener(view -> viewModel.clearSelection());
        reportsButton.setOnClickListener(view ->
                startActivity(new Intent(this, ReportsActivity.class)));
        exportCsvButton.setOnClickListener(view -> viewModel.exportCsv());
        settingsButton.setOnClickListener(view ->
                startActivity(new Intent(this, SettingsActivity.class)));

        observeViewModel();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!isFinishing()) {
            viewModel.refresh();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_BOUND_ITEM_ID, boundItemId);
    }

    private void observeViewModel() {
        viewModel.getVisibleItems().observe(this, inventoryAdapter::submitList);
        viewModel.getNeedsReorder().observe(this, items -> {
            needsReorderAdapter.submitList(items);
            needsReorderEmpty.setVisibility(items == null || items.isEmpty() ? View.VISIBLE : View.GONE);
        });
        viewModel.getThreshold().observe(this, inventoryAdapter::setThreshold);
        viewModel.getSortField().observe(this, field -> {
            int position = positionForField(field);
            if (sortSpinner.getSelectedItemPosition() != position) {
                suppressSortCallback = true;
                sortSpinner.setSelection(position);
                suppressSortCallback = false;
            }
        });

        viewModel.getSelectedItem().observe(this, item -> {
            boolean editing = item != null;
            formHeading.setText(editing ? R.string.edit_item_heading : R.string.add_item_heading);
            updateItemButton.setEnabled(editing);

            int itemId = editing ? item.getId() : NO_ITEM;
            if (itemId == boundItemId) {
                return;
            }
            boundItemId = itemId;
            if (editing) {
                itemNameEditText.setText(item.getItemName());
                quantityEditText.setText(String.valueOf(item.getQuantity()));
                reorderThresholdEditText.setText(String.valueOf(item.getReorderThreshold()));
            } else {
                clearForm();
            }
        });

        viewModel.getFormErrors().observe(this, errors -> {
            itemNameEditText.setError(ValidationMessages.forError(
                    this, errors.nameError, ValidationMessages.Field.ITEM_NAME));
            quantityEditText.setError(ValidationMessages.forError(
                    this, errors.quantityError, ValidationMessages.Field.QUANTITY));
            reorderThresholdEditText.setError(ValidationMessages.forError(
                    this, errors.thresholdError, ValidationMessages.Field.THRESHOLD));
        });

        viewModel.getFormSaved().observe(this, event -> {
            if (event.getContentIfNotHandled() != null) {
                boundItemId = NO_ITEM;
                clearForm();
            }
        });

        viewModel.getMessages().observe(this, event -> {
            UiMessage message = event.getContentIfNotHandled();
            if (message != null) {
                Toast.makeText(this, message.resolve(this), Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getCsvExport().observe(this, event -> {
            String csv = event.getContentIfNotHandled();
            if (csv != null) {
                shareCsv(csv);
            }
        });
    }

    private void shareCsv(String csv) {
        Intent share = new Intent(Intent.ACTION_SEND)
                .setType("text/csv")
                .putExtra(Intent.EXTRA_SUBJECT, getString(R.string.csv_share_title))
                .putExtra(Intent.EXTRA_TEXT, csv);
        startActivity(Intent.createChooser(share, getString(R.string.csv_share_title)));
        Toast.makeText(this, R.string.csv_exported, Toast.LENGTH_SHORT).show();
    }

    private static InventorySorter.Field fieldForPosition(int position) {
        switch (position) {
            case 1:
                return InventorySorter.Field.QUANTITY_ASC;
            case 2:
                return InventorySorter.Field.STOCK_RATIO_ASC;
            case 0:
            default:
                return InventorySorter.Field.NAME;
        }
    }

    private static int positionForField(InventorySorter.Field field) {
        if (field == InventorySorter.Field.QUANTITY_ASC) {
            return 1;
        }
        if (field == InventorySorter.Field.STOCK_RATIO_ASC) {
            return 2;
        }
        return 0;
    }

    private void confirmDelete(InventoryItem item) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(getString(R.string.delete_confirm_title, item.getItemName()))
                .setMessage(R.string.delete_confirm_message)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.delete_button, (dialog, which) -> viewModel.deleteItem(item))
                .show();
    }

    private void clearForm() {
        itemNameEditText.setText("");
        quantityEditText.setText("");
        reorderThresholdEditText.setText("");
        itemNameEditText.setError(null);
        quantityEditText.setError(null);
        reorderThresholdEditText.setError(null);
        itemNameEditText.clearFocus();
        quantityEditText.clearFocus();
        reorderThresholdEditText.clearFocus();
    }
}
