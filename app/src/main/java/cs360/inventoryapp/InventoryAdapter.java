package cs360.inventoryapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import cs360.inventoryapp.authentication.SessionManager;
import cs360.inventoryapp.database.InventoryDatabase;
import cs360.inventoryapp.permissions.PermissionManager;

// Manages interactions with inventory grid items in recycler view
public class InventoryAdapter extends RecyclerView.Adapter<InventoryAdapter.ViewHolder> {
    // Initialize inventory grid list
    private List<InventoryDatabase.InventoryListItem> itemList;
    // Initialize listener for item card click
    private OnItemClickListener listener;
    // Define listener for delete button click
    private OnDeleteClickListener deleteListener;

    // Constructor for inventory adapter
    public InventoryAdapter(List<InventoryDatabase.InventoryListItem> itemList) {
        this.itemList = itemList;
    }

    // ViewHolder class for each item in the inventory grid
    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView title, overview;
        ImageView image;
        ImageButton deleteIcon;

        // Constructor for ViewHolder
        public ViewHolder(View itemView) {
            super(itemView);

            // Set listener for item card click
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    int position = getBindingAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        listener.onItemClick(itemList.get(position));
                    }
                }
            });

            // Initialize views for each item card
            image = itemView.findViewById(R.id.item_image);
            title = itemView.findViewById(R.id.item_title);
            overview = itemView.findViewById(R.id.item_overview);
            deleteIcon = itemView.findViewById(R.id.delete_button);
        }
    }

    // Create ViewHolder for each item card
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        // Inflate layout for each item card
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.grid_item, parent, false);
        return new ViewHolder(view);
    }

    // Bind data to each item card
    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        InventoryDatabase.InventoryListItem item = itemList.get(position);
        // Set image, title, and overview for each item card
        //TODO: Set item image for item card in grid view
        holder.title.setText(item.getTitle());
        String overviewText = item.getFormattedQuantity() + "\n" + item.getFormattedLocation();
        holder.overview.setText(overviewText);

        // Handle delete button click
        // Only show the delete icon if the user has permission
        if (PermissionManager.canDeleteItem(SessionManager.getRole())) {
            holder.deleteIcon.setVisibility(View.VISIBLE);
            // Invoke the delete listener when the delete icon is clicked
            holder.deleteIcon.setOnClickListener(v -> {
                if (deleteListener != null) {
                    deleteListener.onDeleteClick(item);
                }
            });
        } else {
            // Hide it and remove the listener so it's not clickable for unauthorized users
            holder.deleteIcon.setVisibility(View.GONE);
            holder.deleteIcon.setOnClickListener(null);
        }
    }

    // Set listener for item click
    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    // Enable selection of each item card
    public interface OnItemClickListener {
        void onItemClick(InventoryDatabase.InventoryListItem item);
    }

    // Get the number of items in the inventory grid
    @Override
    public int getItemCount() {
        return itemList.size();
    }

    // Set inventory grid items list
    public void setItems(List<InventoryDatabase.InventoryListItem> newItems) {
        this.itemList.clear();
        this.itemList.addAll(newItems);
        notifyDataSetChanged();
    }

    // Update the inventory grid with new items list
    public void updateList(List<InventoryDatabase.InventoryListItem> newList) {
        itemList = newList;
        notifyDataSetChanged();
    }

    // Listener interface for delete button click
    public interface OnDeleteClickListener {
        void onDeleteClick(InventoryDatabase.InventoryListItem item);
    }

    // Set listener for delete button click
    public void setOnDeleteClickListener(OnDeleteClickListener listener) {
        this.deleteListener = listener;
    }

}
