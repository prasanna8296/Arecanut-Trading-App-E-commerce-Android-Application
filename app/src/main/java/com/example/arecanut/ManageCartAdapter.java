package com.example.arecanut;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;
import com.squareup.picasso.Picasso;

import java.util.List;

public class ManageCartAdapter extends RecyclerView.Adapter<ManageCartAdapter.CartViewHolder> {

    private List<CartItem> cartItemList;
    private DatabaseReference databaseReference;

    public ManageCartAdapter(List<CartItem> cartItemList) {
        this.cartItemList = cartItemList;
        // Initialize Firebase database reference
        databaseReference = FirebaseDatabase.getInstance().getReference().child("MyOrders");
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.mangagecartadapter, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartItem currentItem = cartItemList.get(position);

        // Bind data to the ViewHolder
        holder.categoryTextView.setText(currentItem.getCategory());
        holder.qualityTextView.setText(currentItem.getSp1());
        holder.quantityTextView.setText(currentItem.getQuantity());
        holder.spinner2TextView.setText(currentItem.getSp2());
        holder.priceTextView.setText(currentItem.getPrice());
        holder.deliveryDetailsTextView.setText(currentItem.getSelectedAddress());

        // Load image using Picasso or Glide
        Picasso.get().load(currentItem.getImageUrl()).into(holder.imageView);

        // Fetch additional data from Firebase based on orderId

    }

    private void fetchAdditionalDataFromFirebase(String orderId, CartViewHolder holder) {
        Query query = databaseReference.child(orderId);

        // Attach a listener to read the data
        query.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    // Get additional data from dataSnapshot
                    String additionalField = dataSnapshot.child("additionalField").getValue(String.class);
                    // Update your ViewHolder with additional data
                    holder.additionalFieldTextView.setText(additionalField);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Handle errors
            }
        });
    }

    @Override
    public int getItemCount() {
        return cartItemList.size();
    }

    public static class CartViewHolder extends RecyclerView.ViewHolder {
        TextView categoryTextView;
        TextView qualityTextView;
        TextView quantityTextView;
        TextView spinner2TextView;
        TextView priceTextView;
        ImageView imageView;
        TextView deliveryDetailsTextView;
        TextView additionalFieldTextView; // Add this field for additional data

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            // Initialize views
            categoryTextView = itemView.findViewById(R.id.categorytext);
            qualityTextView = itemView.findViewById(R.id.qualitytext);
            quantityTextView = itemView.findViewById(R.id.quantitytext);
            spinner2TextView = itemView.findViewById(R.id.spinner2txt);
            priceTextView = itemView.findViewById(R.id.pricetext);
            imageView = itemView.findViewById(R.id.img1);
            deliveryDetailsTextView = itemView.findViewById(R.id.txtdeliverydetails);
        }
    }
}
