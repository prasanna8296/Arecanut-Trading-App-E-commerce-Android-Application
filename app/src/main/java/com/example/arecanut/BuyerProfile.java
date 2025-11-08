package com.example.arecanut;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.squareup.picasso.Callback;
import com.squareup.picasso.Picasso;

public class BuyerProfile extends AppCompatActivity {

    private TextView cartTextView, myOrderTextView, addressTextView, paymentsTextView,
            notificationsTextView, logoutTextView, personalDetailsTextView, nameTextView;

    private ImageView profileImageView;

    private FirebaseAuth mAuth;
    private DatabaseReference userRef;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.profileactivity);

        mAuth = FirebaseAuth.getInstance();
        currentUser = mAuth.getCurrentUser();

        // Assuming "USERNAME" is the user's unique identifier
        String username = getIntent().getStringExtra("USERNAME");

        // Initialize your TextViews and ImageView
        cartTextView = findViewById(R.id.carttxt);
        myOrderTextView = findViewById(R.id.myordertxt);
        addressTextView = findViewById(R.id.adresstxt);
        paymentsTextView = findViewById(R.id.paymenttxt);
        notificationsTextView = findViewById(R.id.notificationtxt);
        logoutTextView = findViewById(R.id.logouttxt);
        personalDetailsTextView = findViewById(R.id.personeledittext);
        nameTextView = findViewById(R.id.txtname);
        profileImageView = findViewById(R.id.imageUser);

        // Fetch and display user information
        retrieveUserInfo(username);

        // Set click listeners for various TextViews
        setClickListeners(username);
    }

    private void retrieveUserInfo(String username) {
        userRef = FirebaseDatabase.getInstance().getReference().child("users").child(username);

        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String name = snapshot.child("name").getValue(String.class);
                    String profileImageUrl = snapshot.child("profileImageUrl").getValue(String.class);

                    // Update the nameTextView
                    nameTextView.setText(name);

                    // Load profile image using Picasso
                    if (profileImageUrl != null && !profileImageUrl.isEmpty()) {
                        Picasso.get().load(profileImageUrl).into(profileImageView, new Callback() {
                            @Override
                            public void onSuccess() {
                                // Handle successful image loading if needed
                            }

                            @Override
                            public void onError(Exception e) {
                                // Handle error if image loading fails
                            }
                        });
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Handle error
            }
        });
    }

    private void setClickListeners(String username) {
        cartTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Handle click on cart TextView, navigate to the Cart activity
                startActivity(new Intent(BuyerProfile.this, BuyerCart.class));
            }
        });

        myOrderTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Handle click on myOrder TextView, navigate to the MyOrder activity
                startActivity(new Intent(BuyerProfile.this, BuyerMyOrder.class));
            }
        });

        addressTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Handle click on address TextView, navigate to the Address activity
                startActivity(new Intent(BuyerProfile.this, BuyerAddress.class));
            }
        });

        paymentsTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Handle click on payments TextView, navigate to the Payments activity
                startActivity(new Intent(BuyerProfile.this, BuyerPayments.class));
            }
        });

        notificationsTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Handle click on notifications TextView, navigate to the Notification activity
                startActivity(new Intent(BuyerProfile.this, BuyerNotification.class));
            }
        });

        logoutTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Handle click on logout TextView, navigate to the selection activity
                startActivity(new Intent(BuyerProfile.this, selection.class));
            }
        });

        personalDetailsTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Handle click on personal details TextView, navigate to EditProfile activity
                Intent editProfileIntent = new Intent(BuyerProfile.this, BuyerEditProfile.class);
                editProfileIntent.putExtra("USERNAME", username);
                startActivity(editProfileIntent);
            }
        });
    }
}
