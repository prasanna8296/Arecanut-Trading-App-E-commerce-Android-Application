package com.example.arecanut;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.database.FirebaseDatabase;

import android.annotation.SuppressLint;
import android.content.ContentResolver;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.webkit.MimeTypeMap;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AddActivity extends AppCompatActivity {

    TextView category,quantity,price, description;
    Spinner spinner1, spinner2,spinner3,spinner4;
    ImageView imageView;
    Button btnadd, btnback;
    private DatabaseReference root=FirebaseDatabase.getInstance().getReference("Details");
    private StorageReference storageReference;
    private Uri imageUri;

    private ArrayAdapter<String> spinner1Adapter, spinner2Adapter;
    private List<String> spinner1Items, spinner2Items;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add);
        category = (TextView) findViewById(R.id.titleview);
        quantity = (TextView) findViewById(R.id.textquantity);
        price = (TextView) findViewById(R.id.pricetextview);
        description = (TextView) findViewById(R.id.textViewdescription);
        spinner1 = (Spinner) findViewById(R.id.spinner1);
        spinner2=(Spinner) findViewById(R.id.spinner2);
        imageView=findViewById(R.id.imageViewadd);
        btnadd = (Button) findViewById(R.id.productaddbutton);
        btnback = (Button) findViewById(R.id.backbutton);
        spinner3 = (Spinner) findViewById(R.id.spinner3);
        spinner4=(Spinner) findViewById(R.id.spinner4);
        storageReference = FirebaseStorage.getInstance().getReference();
        spinner1Items = Arrays.asList("New Variety", "Old Variety", "Rashi","Api","Bette","Kempugotu","Hale Chali","Hosa Chali","Coca","Bilegotu","Sippegotu","Kole","Tattibettee","Other");  // Replace with your actual items for spinner1
        spinner2Items = Arrays.asList("Gram","Kg", "Ton");  // Add "kg" and "ton" to items for spinner2

        // Create adapters for both spinners
        spinner1Adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, spinner1Items);
        spinner2Adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, spinner2Items);

        // Set adapters to spinners
        spinner1.setAdapter(spinner1Adapter);
        spinner2.setAdapter(spinner2Adapter);

        imageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Add logic to select an image from the device
                // You can use an Intent to open the image picker
                Intent intent = new Intent(Intent.ACTION_PICK);
                intent.setType("image/*");
                startActivityForResult(intent, 2);
            }
        });

        btnadd.setOnClickListener(v -> {
            insertData();
        });
        btnback.setOnClickListener(v -> finish());

    }
//

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 2 && resultCode == RESULT_OK && data != null && data.getData() != null) {
            imageUri = data.getData();
            imageView.setImageURI(imageUri);
        }
    }

    private String getFileExtension(Uri muri)
    {
        ContentResolver cr=getContentResolver();
        MimeTypeMap mime=MimeTypeMap.getSingleton();
        return mime.getExtensionFromMimeType(cr.getType(muri));
    }

    private void insertData() {
        String titleValue = category.getText().toString().trim();
        String quantityValue = quantity.getText().toString().trim();
        String priceValue = price.getText().toString().trim();
        String descriptionValue = description.getText().toString().trim();

        if (TextUtils.isEmpty(titleValue) || TextUtils.isEmpty(quantityValue) || TextUtils.isEmpty(priceValue) || TextUtils.isEmpty(descriptionValue)) {
            Toast.makeText(AddActivity.this, "All fields must be filled out.", Toast.LENGTH_SHORT).show();
            return; // Stop further execution if any field is empty
        }
        int quantityNumber;
        try {
            quantityNumber = Integer.parseInt(quantityValue);
        } catch (NumberFormatException e) {
            Toast.makeText(AddActivity.this, "Invalid quantity format.", Toast.LENGTH_SHORT).show();
            return; // Stop further execution if quantity is not a valid number
        }

        // Get the selected unit from spinner2
        String selectedUnit = spinner2.getSelectedItem().toString();

        // Validate quantity based on the selected unit
        if (("Ton".equals(selectedUnit) && quantityNumber > 1000)
                || ("Kg".equals(selectedUnit) && quantityNumber > 1000)
                || ("Gram".equals(selectedUnit) && quantityNumber > 1000)) {
            Toast.makeText(AddActivity.this, "Quantity cannot exceed 1000 for the selected unit.", Toast.LENGTH_SHORT).show();
            return; // Stop further execution if quantity exceeds the limit
        }
        double priceDouble;
        try {
            priceDouble = Double.parseDouble(priceValue);
        } catch (NumberFormatException e) {
            Toast.makeText(AddActivity.this, "Invalid price format.", Toast.LENGTH_SHORT).show();
            return; // Stop further execution if price format is invalid
        }

        // Validate price (not more than 10 lakh)
        if (priceDouble > 1000000) {
            Toast.makeText(AddActivity.this, "Price cannot exceed 10 lakh.", Toast.LENGTH_SHORT).show();
            return; // Stop further execution if price exceeds the limit
        }
//
         if (imageUri != null) {
                    // Use a unique key for each image to be stored in Firebase Storage
//                    String imageName = "image_" + System.currentTimeMillis() + ".jpg";
                    StorageReference imageRef = storageReference.child(System.currentTimeMillis()+"."+getFileExtension(imageUri));

                    // Upload image to Firebase Storage
                    imageRef.putFile(imageUri)
                            .addOnSuccessListener(taskSnapshot -> {
                                // Get the download URL of the uploaded image
                                imageRef.getDownloadUrl().addOnSuccessListener(uri -> {
                                    MainModel model=new MainModel(uri.toString());
                                    String modelId=root.push().getKey();
//                                    root.child(modelId).setValue(model);
                                         Map<String, Object> map = new HashMap<>();
                                         map.put("imageUrl", uri.toString());
                                         map.put("category",category.getText().toString());
                                         map.put("quantity", quantity.getText().toString());
                                         map.put("price", price.getText().toString());
                                         map.put("description", description.getText().toString());
                                    map.put("sp1", spinner1.getSelectedItem().toString());
                                    map.put("sp2", spinner2.getSelectedItem().toString());

                                         root.child(modelId)
                                                 .setValue(map)
                                                 .addOnSuccessListener(unused ->
                                                 {
                                                     Toast.makeText(AddActivity.this, "Data Inserted Successfully.", Toast.LENGTH_SHORT).show();
                                                     clearAll();
                                                 })
                                                 .addOnFailureListener(e -> {
                                                     Toast.makeText(AddActivity.this, "Error while insertion: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                                     Log.e("FirebaseDatabase", "Error during data insertion", e);
                                                 });

                                });
                            })
                            .addOnFailureListener(e -> {
                                Log.e("FirebaseStorage", "Error uploading image", e);
                                Toast.makeText(AddActivity.this, "Error uploading image.", Toast.LENGTH_SHORT).show();
                            });

         } else {
             Toast.makeText(AddActivity.this, "Please select an image.", Toast.LENGTH_SHORT).show();
         }
    }




    private void clearAll() {
        category.setText("");
        quantity.setText("");
        price.setText("");
        description.setText("");
        imageView.setImageDrawable(null);
//        spinner1.setTag("");
//        spinner2.setTag("");
    }
}