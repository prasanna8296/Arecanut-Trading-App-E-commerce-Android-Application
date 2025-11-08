package com.example.arecanut;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class ManageSeller extends AppCompatActivity {
    private RecyclerView recyclerView;
    private ManageCartAdapter cartAdapter;
    private List<CartItem> cartItemList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.manageseller);

        recyclerView = findViewById(R.id.rv);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        cartItemList = new ArrayList<>();
        cartAdapter = new ManageCartAdapter(cartItemList);
        recyclerView.setAdapter(cartAdapter);

        // Retrieve data from Firebase and update the adapter
        fetchDataFromFirebase();

    }

    private void fetchDataFromFirebase() {
        DatabaseReference databaseReference = FirebaseDatabase.getInstance().getReference().child("MyOrders");

        // Add a listener to read the data
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                // Clear the existing data
                cartItemList.clear();

                // Loop through each order in dataSnapshot
                for (DataSnapshot orderSnapshot : dataSnapshot.getChildren()) {
                    // Extract order details
                    String category = orderSnapshot.child("category").getValue(String.class);
                    String sp1 = orderSnapshot.child("sp1").getValue(String.class);
                    String quantity = orderSnapshot.child("quantity").getValue(String.class);
                    String sp2 = orderSnapshot.child("sp2").getValue(String.class);
                    String price = orderSnapshot.child("price").getValue(String.class);
                    String imageUrl = orderSnapshot.child("imageUrl").getValue(String.class);
                    String selectedAddress = orderSnapshot.child("selectedAddress").getValue(String.class);

                    // Create a CartItem object and add it to the list
                    CartItem cartItem = new CartItem(category, sp1, quantity, sp2, price, imageUrl);
                    cartItem.setSelectedAddress(selectedAddress);
                    cartItemList.add(cartItem);
                }

                // Notify the adapter about the data change
                cartAdapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Handle errors
            }
        });
    }
}
