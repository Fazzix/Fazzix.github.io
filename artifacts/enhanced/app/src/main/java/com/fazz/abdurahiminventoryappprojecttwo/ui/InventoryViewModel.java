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
 */
public class InventoryViewModel extends ViewModel {

    private static final String TAG = "InventoryViewModel";
    private static final int NEEDS_REORDER_LIMIT = 5;

    /** Field errors for the add/edit form; a null entry means that field is valid. */
    public static final class FormErrors {
        static final FormErrors NONE = new FormErrors(null, null);

        public final ValidationError nameError;
        public final ValidationError quantityError;

        FormErrors(ValidationError nameError, ValidationError quantityError) {
            this.nameError = nameError;
            this.quantityError = quantityError;
        }
    }

    private final InventoryRepository repository;
    private final AlertService alertService;
    private final AlertPreferences alertPreferences;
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

    private String searchQuery = "";

    InventoryViewModel(InventoryRepository repository, AlertService alertService,
                       AlertPreferences alertPreferences, InputValidator validator, Executor executor) {
        this.repository = repository;
        this.alertService = alertService;
        this.alertPreferences = alertPreferences;
        this.validator = validator;
        this.executor = executor;
    }

    /** Filtered and sorted items for the main grid. */
    public LiveData<List<InventoryItem>> getVisibleItems() {
        return visibleItems;
    }

    /** Top low-stock items ranked by urgency for the Needs Reorder panel. */
    public LiveData<List<InventoryItem>> getNeedsReorder() {
        return needsReorder;
    }

    public LiveData<Integer> getThreshold() {
        return threshold;
    }

    public LiveData<InventorySorter.Field> getSortField() {
        return sortField;
    }

    /** The item being edited, or null when the form adds a new item. */
    public LiveData<InventoryItem> getSelectedItem() {
        return selectedItem;
    }

    public LiveData<FormErrors> getFormErrors() {
        return formErrors;
    }

    public LiveData<Event<UiMessage>> getMessages() {
        return messages;
    }

    /** Fires after a successful save or delete so the screen can clear the form. */
    public LiveData<Event<Boolean>> getFormSaved() {
        return formSaved;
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

    public void addItem(String rawName, String rawQuantity) {
        save(null, rawName, rawQuantity);
    }

    public void updateSelectedItem(String rawName, String rawQuantity) {
        InventoryItem selected = selectedItem.getValue();
        if (selected == null) {
            messages.setValue(new Event<>(new UiMessage(R.string.select_item_first)));
            return;
        }
        save(selected.getId(), rawName, rawQuantity);
    }

    public void deleteItem(InventoryItem item) {
        executor.execute(() -> {
            try {
                if (repository.deleteItem(item.getId())) {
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

    private void save(Integer itemId, String rawName, String rawQuantity) {
        ValidationResult<String> name = validator.validateItemName(rawName);
        ValidationResult<Integer> quantity = validator.validateQuantity(rawQuantity);
        if (!name.isValid() || !quantity.isValid()) {
            formErrors.setValue(new FormErrors(name.getError(), quantity.getError()));
            return;
        }
        formErrors.setValue(FormErrors.NONE);

        executor.execute(() -> {
            try {
                boolean saved = itemId == null
                        ? repository.addItem(name.getValue(), quantity.getValue())
                        : repository.updateItem(itemId, name.getValue(), quantity.getValue());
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

    /** Must run on the background executor. */
    private void reloadAndAlert() {
        List<InventoryItem> current;
        try {
            current = repository.getAllItems();
        } catch (SQLException exception) {
            Log.e(TAG, "Loading inventory failed", exception);
            postMessage(new UiMessage(R.string.database_error));
            return;
        }
        int currentThreshold = alertPreferences.getThreshold();
        index.rebuild(current, currentThreshold);
        threshold.postValue(currentThreshold);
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

    /**
     * Delivers each message individually. LiveData.postValue would drop all but the last value
     * when several messages are posted before the main thread runs.
     */
    private void postMessage(UiMessage message) {
        mainHandler.post(() -> messages.setValue(new Event<>(message)));
    }
}
