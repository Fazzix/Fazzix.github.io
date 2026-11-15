package com.fazz.abdurahiminventoryappprojecttwo.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.fazz.abdurahiminventoryappprojecttwo.R;
import com.fazz.abdurahiminventoryappprojecttwo.data.InventoryItem;

/** Compact rows for the Needs Reorder panel, ranked by stock urgency. */
final class NeedsReorderAdapter
        extends ListAdapter<InventoryItem, NeedsReorderAdapter.ReorderViewHolder> {

    interface Listener {
        void onItemSelected(InventoryItem item);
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

    private final Listener listener;

    NeedsReorderAdapter(Listener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    @NonNull
    @Override
    public ReorderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_needs_reorder, parent, false);
        return new ReorderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReorderViewHolder holder, int position) {
        InventoryItem item = getItem(position);
        holder.nameTextView.setText(item.getItemName());
        holder.quantityTextView.setText(holder.itemView.getContext()
                .getString(R.string.quantity_label, item.getQuantity()));
        holder.itemView.setOnClickListener(view -> listener.onItemSelected(item));
    }

    static final class ReorderViewHolder extends RecyclerView.ViewHolder {
        final TextView nameTextView;
        final TextView quantityTextView;

        ReorderViewHolder(@NonNull View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.textReorderName);
            quantityTextView = itemView.findViewById(R.id.textReorderQuantity);
        }
    }
}
