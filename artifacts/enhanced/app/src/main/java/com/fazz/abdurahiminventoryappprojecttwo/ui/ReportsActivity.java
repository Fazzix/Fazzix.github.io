package com.fazz.abdurahiminventoryappprojecttwo.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.lifecycle.ViewModelProvider;

import com.fazz.abdurahiminventoryappprojecttwo.R;
import com.fazz.abdurahiminventoryappprojecttwo.data.CategoryTotal;
import com.fazz.abdurahiminventoryappprojecttwo.data.InventoryItem;
import com.fazz.abdurahiminventoryappprojecttwo.data.MovementSummary;

import java.util.List;

/**
 * Shows aggregate Room reports for the signed-in user: stock by category, low-stock items, and
 * the most-moved SKUs from the stock_movements audit table.
 */
public class ReportsActivity extends AuthenticatedActivity {

    private TextView categoryTotalsView;
    private TextView lowStockView;
    private TextView topMovedView;
    private ReportsViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_reports);
        InsetsHelper.applySystemBarPadding(findViewById(R.id.reportsMain));

        categoryTotalsView = findViewById(R.id.textCategoryTotals);
        lowStockView = findViewById(R.id.textLowStock);
        topMovedView = findViewById(R.id.textTopMoved);
        Button backButton = findViewById(R.id.buttonBackToInventory);
        backButton.setOnClickListener(view -> finish());

        viewModel = new ViewModelProvider(this, new AppViewModelFactory(container))
                .get(ReportsViewModel.class);
        viewModel.getCategoryTotals().observe(this, this::renderCategoryTotals);
        viewModel.getLowStock().observe(this, this::renderLowStock);
        viewModel.getTopMoved().observe(this, this::renderTopMoved);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!isFinishing()) {
            viewModel.refresh();
        }
    }

    private void renderCategoryTotals(List<CategoryTotal> totals) {
        if (totals == null || totals.isEmpty()) {
            categoryTotalsView.setText(R.string.reports_empty);
            return;
        }
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < totals.size(); i++) {
            CategoryTotal total = totals.get(i);
            if (i > 0) {
                builder.append('\n');
            }
            builder.append(getString(R.string.reports_category_line,
                    total.getCategoryName(), total.getItemCount(), total.getTotalQuantity()));
        }
        categoryTotalsView.setText(builder.toString());
    }

    private void renderLowStock(List<InventoryItem> items) {
        if (items == null || items.isEmpty()) {
            lowStockView.setText(R.string.reports_empty);
            return;
        }
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            InventoryItem item = items.get(i);
            if (i > 0) {
                builder.append('\n');
            }
            builder.append(getString(R.string.reports_low_stock_line,
                    item.getItemName(), item.getQuantity(), item.getReorderThreshold()));
        }
        lowStockView.setText(builder.toString());
    }

    private void renderTopMoved(List<MovementSummary> movements) {
        if (movements == null || movements.isEmpty()) {
            topMovedView.setText(R.string.reports_empty);
            return;
        }
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < movements.size(); i++) {
            MovementSummary movement = movements.get(i);
            if (i > 0) {
                builder.append('\n');
            }
            builder.append(getString(R.string.reports_movement_line,
                    movement.getItemName(), movement.getMovementCount(), movement.getNetDelta()));
        }
        topMovedView.setText(builder.toString());
    }
}
