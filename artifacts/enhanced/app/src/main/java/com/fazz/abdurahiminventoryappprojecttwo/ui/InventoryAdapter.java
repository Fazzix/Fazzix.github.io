package com.fazz.abdurahiminventoryappprojecttwo.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.fazz.abdurahiminventoryappprojecttwo.R;
import com.fazz.abdurahiminventoryappprojecttwo.alerts.AlertPolicy;
import com.fazz.abdurahiminventoryappprojecttwo.data.InventoryItem;

/**
 * Shows inventory items as cards. {@link DiffUtil} (Myers' difference algorithm) updates only
 * the rows that changed instead of redrawing the whole grid.
 */
public class InventoryAdapter extends ListAdapter<InventoryItem, InventoryAdapter.InventoryViewHolder> {

    public interface InventoryClickListener {
        void onItemSelected(InventoryItem item);

        void onDeleteClicked(InventoryItem item);
    }

    private static final DiffUtil.ItemCallback<InventoryItem> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<InventoryItem>() {
                @Override
                public boolean areItemsTheSame(@NonNull InventoryItem oldItem,
                                               @NonNull InventoryItem newItem) {
                    return oldItem.getId() == newItem.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull InventoryItem oldItem,
                                                  @NonNull InventoryItem newItem) {
                    return oldItem.equals(newItem);
                }
            };

    private final InventoryClickListener clickListener;
    private int threshold;

    public InventoryAdapter(InventoryClickListener clickListener) {
        super(DIFF_CALLBACK);
        this.clickListener = clickListener;
    }

    @NonNull
    @Override
    public InventoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_inventory, parent, false);
        return new InventoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull InventoryViewHolder holder, int position) {
        InventoryItem item = getItem(position);
        Context context = holder.itemView.getContext();
        holder.itemNameTextView.setText(item.getItemName());
        holder.quantityTextView.setText(context.getString(R.string.quantity_label, item.getQuantity()));

        // Prefer the item's own reorder threshold from the Room schema.
        boolean lowStock = AlertPolicy.isLowStock(item);
        if (lowStock) {
            holder.statusTextView.setText(item.getQuantity() == 0
                    ? R.string.out_of_stock_label
                    : R.string.low_stock_label);
        }
        holder.statusTextView.setVisibility(lowStock ? View.VISIBLE : View.GONE);
        holder.quantityTextView.setTextColor(context.getColor(lowStock
                ? R.color.inventory_danger
                : R.color.inventory_text_secondary));

        holder.itemView.setOnClickListener(view -> clickListener.onItemSelected(item));
        holder.editButton.setOnClickListener(view -> clickListener.onItemSelected(item));
        holder.deleteButton.setOnClickListener(view -> clickListener.onDeleteClicked(item));
    }

    public void setThreshold(int threshold) {
        if (this.threshold != threshold) {
            this.threshold = threshold;
            notifyItemRangeChanged(0, getItemCount());
        }
    }

    static class InventoryViewHolder extends RecyclerView.ViewHolder {

        final TextView itemNameTextView;
        final TextView quantityTextView;
        final TextView statusTextView;
        final Button editButton;
        final Button deleteButton;

        InventoryViewHolder(@NonNull View itemView) {
            super(itemView);
            itemNameTextView = itemView.findViewById(R.id.textItemName);
            quantityTextView = itemView.findViewById(R.id.textItemQuantity);
            statusTextView = itemView.findViewById(R.id.textItemStatus);
            editButton = itemView.findViewById(R.id.buttonSelectItem);
            deleteButton = itemView.findViewById(R.id.buttonDeleteItem);
        }
    }
}
