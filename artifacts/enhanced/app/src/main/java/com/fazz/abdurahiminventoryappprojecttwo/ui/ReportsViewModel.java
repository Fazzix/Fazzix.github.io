package com.fazz.abdurahiminventoryappprojecttwo.ui;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.fazz.abdurahiminventoryappprojecttwo.data.CategoryTotal;
import com.fazz.abdurahiminventoryappprojecttwo.data.InventoryItem;
import com.fazz.abdurahiminventoryappprojecttwo.data.InventoryRepository;
import com.fazz.abdurahiminventoryappprojecttwo.data.MovementSummary;
import com.fazz.abdurahiminventoryappprojecttwo.security.SessionManager;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;

/**
 * Loads aggregate Room queries for the Reports screen: totals by category, low-stock items, and
 * the most-moved items in the last 30 days.
 */
public class ReportsViewModel extends ViewModel {

    private static final String TAG = "ReportsViewModel";
    private static final long THIRTY_DAYS_MILLIS = TimeUnit.DAYS.toMillis(30);
    private static final int TOP_MOVED_LIMIT = 10;

    private final InventoryRepository repository;
    private final SessionManager sessionManager;
    private final Executor executor;

    private final MutableLiveData<List<CategoryTotal>> categoryTotals =
            new MutableLiveData<>(Collections.emptyList());
    private final MutableLiveData<List<InventoryItem>> lowStock =
            new MutableLiveData<>(Collections.emptyList());
    private final MutableLiveData<List<MovementSummary>> topMoved =
            new MutableLiveData<>(Collections.emptyList());

    ReportsViewModel(InventoryRepository repository, SessionManager sessionManager,
                     Executor executor) {
        this.repository = repository;
        this.sessionManager = sessionManager;
        this.executor = executor;
    }

    public LiveData<List<CategoryTotal>> getCategoryTotals() {
        return categoryTotals;
    }

    public LiveData<List<InventoryItem>> getLowStock() {
        return lowStock;
    }

    public LiveData<List<MovementSummary>> getTopMoved() {
        return topMoved;
    }

    public void refresh() {
        executor.execute(() -> {
            long userId = sessionManager.getUserId();
            try {
                categoryTotals.postValue(repository.totalsByCategory(userId));
                lowStock.postValue(repository.getLowStockItems(userId));
                long since = System.currentTimeMillis() - THIRTY_DAYS_MILLIS;
                topMoved.postValue(repository.topMovementsSince(userId, since, TOP_MOVED_LIMIT));
            } catch (RuntimeException exception) {
                Log.e(TAG, "Failed to load reports", exception);
            }
        });
    }
}
