package com.example.arecanut;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.firebase.ui.database.FirebaseRecyclerOptions;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.FirebaseDatabase;

public class BuyerHome extends AppCompatActivity implements ProductAdapter.OnProductClickListener {

    private ProductAdapter mainProductAdapter;
    RecyclerView recyclerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.buyer_home);

        recyclerView = findViewById(R.id.rv);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        FirebaseRecyclerOptions<MainModel> options =
                new FirebaseRecyclerOptions.Builder<MainModel>()
                        .setQuery(FirebaseDatabase.getInstance().getReference().child("Details"), MainModel.class)
                        .build();

        mainProductAdapter = new ProductAdapter(this, options, this);
        recyclerView.setAdapter(mainProductAdapter);
        String username = getIntent().getStringExtra("USERNAME");
        FloatingActionButton fab1 = findViewById(R.id.homebutton);
        FloatingActionButton fab2 = findViewById(R.id.notificationbutton);
        FloatingActionButton fab3 = findViewById(R.id.cartbutton);
        FloatingActionButton fab4 = findViewById(R.id.profilebutton);

        // Example click listener for FAB1
        fab1.setOnClickListener(view -> {
            // Start the next activity (replace NextActivity.class with your actual next activity)
            Intent intent = new Intent(BuyerHome.this, BuyerHome.class);
            startActivity(intent);
        });

        // Example click listener for FAB2
        fab2.setOnClickListener(view -> {
            // Start the next activity (replace NextActivity.class with your actual next activity)
            Intent intent = new Intent(BuyerHome.this, BuyerNotification.class);
            startActivity(intent);
        });

        // Example click listener for FAB3
        fab3.setOnClickListener(view -> {
            // Start the next activity (replace NextActivity.class with your actual next activity)
            Intent intent = new Intent(BuyerHome.this, BuyerCart.class);
            startActivity(intent);
        });

        fab4.setOnClickListener(view -> {
            // Start the next activity (replace NextActivity.class with your actual next activity)
            Intent profileIntent = new Intent(BuyerHome.this, BuyerProfile.class);
            profileIntent.putExtra("USERNAME", username);
            startActivity(profileIntent);

        });
    }
    @Override
    public void onProductClick(String productId) {
        Intent intent = new Intent(BuyerHome.this, BuyerDetails.class);
        intent.putExtra("productId", productId);
        startActivity(intent);
    }
    @Override
    protected void onStart() {
        super.onStart();
        mainProductAdapter.startListening();
    }

}
