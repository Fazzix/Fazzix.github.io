package com.fazz.abdurahiminventoryappprojecttwo.ui;

import android.database.SQLException;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.fazz.abdurahiminventoryappprojecttwo.R;
import com.fazz.abdurahiminventoryappprojecttwo.alerts.AlertPreferences;
import com.fazz.abdurahiminventoryappprojecttwo.alerts.AlertService;
import com.fazz.abdurahiminventoryappprojecttwo.algorithms.InventoryIndex;
import com.fazz.abdurahiminventoryappprojecttwo.algorithms.InventorySorter;
import com.fazz.abdurahiminventoryappprojecttwo.data.InventoryItem;
import com.fazz.abdurahiminventoryappprojecttwo.data.InventoryRepository;
import com.fazz.abdurahiminventoryappprojecttwo.security.SessionManager;
import com.fazz.abdurahiminventoryappprojecttwo.validation.InputValidator;
import com.fazz.abdurahiminventoryappprojecttwo.validation.ValidationError;
import com.fazz.abdurahiminventoryappprojecttwo.validation.ValidationResult;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.Executor;

/**
 * State and actions for the inventory screen. Holds the item list and the current selection so
 * both survive rotation, validates the form, runs every database call on the background
 * executor, and applies the in-memory {@link InventoryIndex} for search, sort, and reorder.
 *
 * <p>All repository calls pass {@link SessionManager#getUserId()} so the Room layer can enforce
 * per-user ownership.</p>
 */
public class InventoryViewModel extends ViewModel {

    private static final String TAG = "InventoryViewModel";
    private static final int NEEDS_REORDER_LIMIT = 5;

    /** Field errors for the add/edit form; a null entry means that field is valid. */
    public static final class FormErrors {
        static final FormErrors NONE = new FormErrors(null, null, null);

        public final ValidationError nameError;
        public final ValidationError quantityError;
        public final ValidationError thresholdError;

        FormErrors(ValidationError nameError, ValidationError quantityError,
                   ValidationError thresholdError) {
            this.nameError = nameError;
            this.quantityError = quantityError;
            this.thresholdError = thresholdError;
        }
    }

    private final InventoryRepository repository;
    private final AlertService alertService;
    private final AlertPreferences alertPreferences;
    private final SessionManager sessionManager;
    private final InputValidator validator;
    private final Executor executor;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final InventoryIndex index = new InventoryIndex();

    private final MutableLiveData<List<InventoryItem>> visibleItems =
            new MutableLiveData<>(Collections.emptyList());
    private final MutableLiveData<List<InventoryItem>> needsReorder =
            new MutableLiveData<>(Collections.emptyList());
    private final MutableLiveData<Integer> threshold =
            new MutableLiveData<>(AlertPreferences.DEFAULT_THRESHOLD);
    private final MutableLiveData<InventoryItem> selectedItem = new MutableLiveData<>(null);
    private final MutableLiveData<FormErrors> formErrors = new MutableLiveData<>(FormErrors.NONE);
    private final MutableLiveData<Event<UiMessage>> messages = new MutableLiveData<>();
    private final MutableLiveData<Event<Boolean>> formSaved = new MutableLiveData<>();
    private final MutableLiveData<InventorySorter.Field> sortField =
            new MutableLiveData<>(InventorySorter.Field.NAME);
    private final MutableLiveData<Event<String>> csvExport = new MutableLiveData<>();

    private String searchQuery = "";

    InventoryViewModel(InventoryRepository repository, AlertService alertService,
                       AlertPreferences alertPreferences, SessionManager sessionManager,
                       InputValidator validator, Executor executor) {
        this.repository = repository;
        this.alertService = alertService;
        this.alertPreferences = alertPreferences;
        this.sessionManager = sessionManager;
        this.validator = validator;
        this.executor = executor;
    }

    public LiveData<List<InventoryItem>> getVisibleItems() {
        return visibleItems;
    }

    public LiveData<List<InventoryItem>> getNeedsReorder() {
        return needsReorder;
    }

    public LiveData<Integer> getThreshold() {
        return threshold;
    }

    public LiveData<InventorySorter.Field> getSortField() {
        return sortField;
    }

    public LiveData<InventoryItem> getSelectedItem() {
        return selectedItem;
    }

    public LiveData<FormErrors> getFormErrors() {
        return formErrors;
    }

    public LiveData<Event<UiMessage>> getMessages() {
        return messages;
    }

    public LiveData<Event<Boolean>> getFormSaved() {
        return formSaved;
    }

    /** One-shot CSV payload for the share sheet. */
    public LiveData<Event<String>> getCsvExport() {
        return csvExport;
    }

    public void refresh() {
        executor.execute(this::reloadAndAlert);
    }

    public void setSearchQuery(String query) {
        searchQuery = query == null ? "" : query;
        publishDerivedLists();
    }

    public void setSortField(InventorySorter.Field field) {
        if (field == null) {
            field = InventorySorter.Field.NAME;
        }
        sortField.setValue(field);
        publishDerivedLists();
    }

    public void select(InventoryItem item) {
        selectedItem.setValue(item);
        formErrors.setValue(FormErrors.NONE);
        messages.setValue(new Event<>(new UiMessage(R.string.item_selected, item.getItemName())));
    }

    public void clearSelection() {
        selectedItem.setValue(null);
        formErrors.setValue(FormErrors.NONE);
    }

    public void addItem(String rawName, String rawQuantity, String rawThreshold) {
        save(null, rawName, rawQuantity, rawThreshold);
    }

    public void updateSelectedItem(String rawName, String rawQuantity, String rawThreshold) {
        InventoryItem selected = selectedItem.getValue();
        if (selected == null) {
            messages.setValue(new Event<>(new UiMessage(R.string.select_item_first)));
            return;
        }
        save(selected.getId(), rawName, rawQuantity, rawThreshold);
    }

    public void deleteItem(InventoryItem item) {
        long userId = sessionManager.getUserId();
        executor.execute(() -> {
            try {
                if (repository.deleteItem(userId, item.getId())) {
                    InventoryItem selected = selectedItem.getValue();
                    if (selected != null && selected.getId() == item.getId()) {
                        mainHandler.post(() -> {
                            selectedItem.setValue(null);
                            formSaved.setValue(new Event<>(true));
                        });
                    }
                    postMessage(new UiMessage(R.string.item_deleted, item.getItemName()));
                } else {
                    postMessage(new UiMessage(R.string.item_delete_failed));
                }
            } catch (SQLException exception) {
                Log.e(TAG, "Delete failed for item " + item.getId(), exception);
                postMessage(new UiMessage(R.string.database_error));
            }
            reloadAndAlert();
        });
    }

    public void exportCsv() {
        long userId = sessionManager.getUserId();
        executor.execute(() -> {
            try {
                String csv = repository.exportItemsCsv(userId);
                mainHandler.post(() -> csvExport.setValue(new Event<>(csv)));
            } catch (RuntimeException exception) {
                Log.e(TAG, "CSV export failed", exception);
                postMessage(new UiMessage(R.string.database_error));
            }
        });
    }

    private void save(Integer itemId, String rawName, String rawQuantity, String rawThreshold) {
        ValidationResult<String> name = validator.validateItemName(rawName);
        ValidationResult<Integer> quantity = validator.validateQuantity(rawQuantity);
        ValidationResult<Integer> reorderThreshold = validator.validateThreshold(
                rawThreshold == null || rawThreshold.trim().isEmpty()
                        ? String.valueOf(alertPreferences.getThreshold())
                        : rawThreshold);
        if (!name.isValid() || !quantity.isValid() || !reorderThreshold.isValid()) {
            formErrors.setValue(new FormErrors(
                    name.getError(), quantity.getError(), reorderThreshold.getError()));
            return;
        }
        formErrors.setValue(FormErrors.NONE);
        long userId = sessionManager.getUserId();

        executor.execute(() -> {
            try {
                boolean saved = itemId == null
                        ? repository.addItem(userId, name.getValue(), quantity.getValue(),
                        reorderThreshold.getValue(), null, "")
                        : repository.updateItem(userId, itemId, name.getValue(), quantity.getValue(),
                        reorderThreshold.getValue(), null, "");
                if (saved) {
                    mainHandler.post(() -> {
                        selectedItem.setValue(null);
                        formSaved.setValue(new Event<>(true));
                    });
                    postMessage(new UiMessage(
                            itemId == null ? R.string.item_added : R.string.item_updated, name.getValue()));
                } else {
                    postMessage(new UiMessage(R.string.item_save_failed));
                }
            } catch (SQLException exception) {
                Log.e(TAG, "Save failed", exception);
                postMessage(new UiMessage(R.string.database_error));
            }
            reloadAndAlert();
        });
    }

    private void reloadAndAlert() {
        long userId = sessionManager.getUserId();
        List<InventoryItem> current;
        try {
            current = repository.getAllItems(userId);
        } catch (SQLException exception) {
            Log.e(TAG, "Loading inventory failed", exception);
            postMessage(new UiMessage(R.string.database_error));
            return;
        }
        index.rebuild(current);
        threshold.postValue(alertPreferences.getThreshold());
        mainHandler.post(this::publishDerivedLists);

        List<InventoryItem> alerted = alertService.process(current);
        if (alerted.size() == 1) {
            postMessage(new UiMessage(R.string.alert_toast_single, alerted.get(0).getItemName()));
        } else if (alerted.size() > 1) {
            postMessage(UiMessage.plural(R.plurals.alert_toast_multiple, alerted.size(), alerted.size()));
        }
    }

    private void publishDerivedLists() {
        InventorySorter.Field field = sortField.getValue();
        if (field == null) {
            field = InventorySorter.Field.NAME;
        }
        int currentThreshold = threshold.getValue() == null
                ? AlertPreferences.DEFAULT_THRESHOLD
                : threshold.getValue();
        List<InventoryItem> matched = index.searchPrefix(searchQuery);
        List<InventoryItem> sorted = InventorySorter.mergeSort(
                matched, InventorySorter.comparatorFor(field, currentThreshold));
        visibleItems.setValue(sorted);
        needsReorder.setValue(index.topNeedsReorder(NEEDS_REORDER_LIMIT));
    }

    private void postMessage(UiMessage message) {
        mainHandler.post(() -> messages.setValue(new Event<>(message)));
    }
}
