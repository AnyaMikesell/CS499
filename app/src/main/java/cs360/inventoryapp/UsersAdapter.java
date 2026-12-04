/*
 * FILE: UsersAdapter.java
 *
 * PURPOSE: This file implements the UsersAdapter class, which is responsible
 * for managing user list items in the recycler view.
 *
 * AUTHOR: Anya Mikesell
 * ORGANIZATION: Southern New Hampshire University
 * COURSE: CS499 - Computer Science Capstone
 * ORIGINAL COURSE: CS360 - Mobile Architecture and Programming
 *
 * INITIAL VERSION: 04/02/2026
 * LAST REVISED: 12/03/2026
 *
 * RESPONSIBILITIES:
 * - Manage user list items.
 * - Display user information.
 */

package cs360.inventoryapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import cs360.inventoryapp.database.entities.UserEntity;

public class UsersAdapter extends RecyclerView.Adapter<UsersAdapter.ViewHolder>{
    // Initialize users list
    private List<UserEntity> userList;
    // Define listener for options button click
    private UsersAdapter.OnOptionsClickListener optionsListener;

    // Constructor for users adapter
    public UsersAdapter() {
        this.userList = new ArrayList<>();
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
        UserEntity user = userList.get(position);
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
    public void setUsers(List<UserEntity> newUsers) {
        this.userList.clear();
        this.userList.addAll(newUsers);
        notifyDataSetChanged();
    }

    // Update the recycler view with new users list
    public void updateList(List<UserEntity> newList) {
        userList = newList;
        notifyDataSetChanged();
    }

    // Listener interface for options button click
    public interface OnOptionsClickListener {
        void onOptionsClick(View view, UserEntity user);
    }

    // Set listener for options button click
    public void setOnOptionsClickListener(OnOptionsClickListener listener) {
        this.optionsListener = listener;
    }
}
