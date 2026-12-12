package cs360.inventoryapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import cs360.inventoryapp.database.InventoryDatabase;

public class UsersAdapter extends RecyclerView.Adapter<UsersAdapter.ViewHolder>{
    // Initialize users list
    private List<InventoryDatabase.InventoryUser> userList;
    // Define listener for options button click
    private UsersAdapter.OnOptionsClickListener optionsListener;

    // Constructor for users adapter
    public UsersAdapter(List<InventoryDatabase.InventoryUser> userList) {
        this.userList = userList;
    }

    // ViewHolder class for each user in list
    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView userName, userInfo;
        ImageButton optionsButton;

        // Constructor for ViewHolder
        public ViewHolder(View itemView) {
            super(itemView);

            // Initialize views for each user
            userName = itemView.findViewById(R.id.user_name);
            userInfo = itemView.findViewById(R.id.user_info);
            optionsButton = itemView.findViewById(R.id.item_options_button);
        }
    }

    // Create ViewHolder for each user
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        // Inflate layout for each user
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.users_list_item_row, parent, false);
        return new ViewHolder(view);
    }

    // Bind data to each item card
    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        InventoryDatabase.InventoryUser user = userList.get(position);
        // Set name and info for each user list item
        holder.userName.setText(user.getName());
        String userInfoText = user.getId() + " | " + user.getStatus() + " | " + user.getRole();
        holder.userInfo.setText(userInfoText);

        // Handle options button click
        holder.optionsButton.setVisibility(View.VISIBLE);
        // Invoke the options listener when the options icon is clicked
        holder.optionsButton.setOnClickListener(v -> {
            if (optionsListener != null) {
                optionsListener.onOptionsClick(v, user);
            }
        });
    }

    // Get the number of users in the list
    @Override
    public int getItemCount() {
        return userList.size();
    }

    // Set users list
    public void setUsers(List<InventoryDatabase.InventoryUser> newUsers) {
        this.userList.clear();
        this.userList.addAll(newUsers);
        notifyDataSetChanged();
    }

    // Update the recycler view with new users list
    public void updateList(List<InventoryDatabase.InventoryUser> newList) {
        userList = newList;
        notifyDataSetChanged();
    }

    // Listener interface for options button click
    public interface OnOptionsClickListener {
        void onOptionsClick(View view, InventoryDatabase.InventoryUser user);
    }

    // Set listener for options button click
    public void setOnOptionsClickListener(OnOptionsClickListener listener) {
        this.optionsListener = listener;
    }
}
