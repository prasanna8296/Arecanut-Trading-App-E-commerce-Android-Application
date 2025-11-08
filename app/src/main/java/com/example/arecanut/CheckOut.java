package com.example.arecanut;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Map;

public class CheckOut extends AppCompatActivity {

    private TextView deliveryDetailsTextView;
    private ImageView locationImageView;
    private TextView totalPriceTextView;
    private TextView additionalChargeTextView;
    private TextView finalPriceTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.checkout);

        deliveryDetailsTextView = findViewById(R.id.txtdeliverydetails);
        locationImageView = findViewById(R.id.txtlocationview);
        totalPriceTextView = findViewById(R.id.pricetxt1);
        additionalChargeTextView = findViewById(R.id.pricetxt2);
        finalPriceTextView = findViewById(R.id.pricetxt3);
        Button placeOrderButton = findViewById(R.id.payNow);

        // Retrieve the total price value from the intent
        double totalPrice = getIntent().getDoubleExtra("totalPrice", 0.0);

        // Display the total price in the TextView
        totalPriceTextView.setText(String.format("%.2f", totalPrice));

        // Calculate additional charge and update the corresponding TextView
        double additionalCharge = 100.0;
        additionalChargeTextView.setText(String.format("%.2f", additionalCharge));

        // Calculate the final price by adding the total price and additional charge
        double finalPrice = totalPrice + additionalCharge;

        // Display the final price in the TextView
        finalPriceTextView.setText(String.format("%.2f", finalPrice));

        deliveryDetailsTextView = findViewById(R.id.txtdeliverydetails);
        locationImageView = findViewById(R.id.txtlocationview);

        // Retrieve the selected user address from BuyerAddress activity
        Map<String, Object> selectedUserAddress = (Map<String, Object>) getIntent().getSerializableExtra("selectedUserAddress");

        // Check if a user address is selected
        if (selectedUserAddress != null) {
            updateDeliveryDetails(selectedUserAddress);
        } else {
            // If no user address is selected, initialize the UI with default values or handle accordingly
            deliveryDetailsTextView.setText("No delivery details available");
        }

        // Set a click listener for the locationImageView
        locationImageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Open BuyerAddress activity to choose a saved address
                Intent intent = new Intent(CheckOut.this, BuyerAddress.class);
                startActivityForResult(intent, 1); // Using startActivityForResult to get the selected address
            }
        });

        // Button click listener for placing the order
        placeOrderButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Retrieve the selected user address from the TextView
                String selectedAddress = deliveryDetailsTextView.getText().toString();

                // Retrieve the total price from the TextView
                double totalPrice = Double.parseDouble(totalPriceTextView.getText().toString());

                // Create an Order object to represent the order details
                Order order = new Order(selectedAddress, finalPrice, selectedUserAddress); // Use finalPrice instead of totalPrice

                // Save the order to Firebase (modify this part as needed)
                saveOrderToFirebase(order);

                // Redirect to MainActivity
                Intent intent = new Intent(CheckOut.this, BuyerHome.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP); // Clear the back stack
                startActivity(intent);
            }
        });

        // Rest of your code...
    }

    // Override onActivityResult to handle the result from BuyerAddress activity
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == RESULT_OK) {
            // Retrieve the selected address from the result intent
            Map<String, Object> selectedAddress = (Map<String, Object>) data.getSerializableExtra("selectedUserAddress");

            // Update the UI with the selected address
            updateDeliveryDetails(selectedAddress);
        }
    }

    private void updateDeliveryDetails(Map<String, Object> userAddress) {
        if (userAddress != null) {
            // Retrieve address and address1
            String txtAddress = userAddress.get("address").toString();
            String txtAddress1 = userAddress.get("address1").toString();

            // Concatenate address and address1
            String fullAddress = txtAddress + " " + txtAddress1;

            // Set the selected address to the TextView
            deliveryDetailsTextView.setText(fullAddress);

            // If needed, you can save the selected user address or perform other actions.
        } else {
            deliveryDetailsTextView.setText("No delivery details available");
        }
    }

    private void saveOrderToFirebase(Order order) {
        // Reference to the "MyOrders" node
        DatabaseReference ordersRef = FirebaseDatabase.getInstance().getReference().child("MyOrders");

        ordersRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    // Retrieve the existing order's unique ID
                    String orderId = snapshot.getKey();

                    // Update the existing order with the new data
                    DatabaseReference orderItemRef = ordersRef.child(orderId);
                    orderItemRef.child("selectedAddress").setValue(order.getSelectedAddress());
                    orderItemRef.child("finalPrice").setValue(order.getFinalPrice());
                    // Add more fields if needed
                }

                // Redirect to MainActivity
                Intent intent = new Intent(CheckOut.this, BuyerHome.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP); // Clear the back stack
                startActivity(intent);
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                // Handle error
            }
        });
    }




    // Rest of your code...
}
