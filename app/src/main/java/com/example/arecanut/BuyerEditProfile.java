package com.example.arecanut;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.squareup.picasso.Callback;
import com.squareup.picasso.Picasso;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.provider.MediaStore;
import android.content.Context;
import java.io.ByteArrayOutputStream;

public class BuyerEditProfile extends AppCompatActivity {

    private EditText usernameEditText, nameEditText, emailEditText, phoneNumberEditText, passwordEditText;
    private TextView saveButton, logoutButton;
    private ImageView profileImageView;

    private FirebaseAuth mAuth;
    private FirebaseUser currentUser;
    private DatabaseReference userRef;
    private Uri imageUri;

    private static final int GALLERY_REQUEST_CODE = 123;
    private static final String TAG = "BuyerEditProfile";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.buyer_editprofile);

        mAuth = FirebaseAuth.getInstance();
        currentUser = mAuth.getCurrentUser();

        usernameEditText = findViewById(R.id.textView);
        nameEditText = findViewById(R.id.textView1);
        emailEditText = findViewById(R.id.textView2);
        phoneNumberEditText = findViewById(R.id.textView3);
        passwordEditText = findViewById(R.id.textpassword);
        saveButton = findViewById(R.id.signup_button);
        logoutButton = findViewById(R.id.logout);
        profileImageView = findViewById(R.id.imageView2);

        Intent intent = getIntent();
        if (intent != null) {
            String username = intent.getStringExtra("USERNAME");
            if (username != null) {
                retrieveUserInfo(username);
            }
        }

        profileImageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openGallery();
            }
        });

        saveButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                try {
                    // Capture the current user before updating user info
                    currentUser = mAuth.getCurrentUser();

                    // Update user info
                    updateUserInfo();
                } catch (Exception e) {
                    e.printStackTrace();
                    // Handle the exception, e.g., show a toast message or log it
                    Toast.makeText(BuyerEditProfile.this, "An error occurred", Toast.LENGTH_SHORT).show();
                }
            }
        });



        logoutButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mAuth.signOut();
                currentUser = mAuth.getCurrentUser();
                startActivity(new Intent(BuyerEditProfile.this, selection.class));
                finish();
            }
        });
    }

    private void openGallery() {
        Intent galleryIntent = new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(galleryIntent, GALLERY_REQUEST_CODE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == GALLERY_REQUEST_CODE && resultCode == RESULT_OK && data != null && data.getData() != null) {
            imageUri = data.getData();
            profileImageView.setImageURI(imageUri);
        }
    }

    private void retrieveUserInfo(String username) {
        userRef = FirebaseDatabase.getInstance().getReference().child("users").child(username);

        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String name = snapshot.child("name").getValue(String.class);
                    String email = snapshot.child("email").getValue(String.class);
                    String phoneNumber = snapshot.child("phoneNumber").getValue(String.class);
                    String password = snapshot.child("password").getValue(String.class);
                    String profileImageUrl = snapshot.child("profileImageUrl").getValue(String.class);

                    // Update all fields
                    usernameEditText.setText(username);
                    nameEditText.setText(name);
                    emailEditText.setText(email);
                    phoneNumberEditText.setText(phoneNumber);
                    passwordEditText.setText(password);

                    // Load profile image using Picasso
                    if (profileImageUrl != null && !profileImageUrl.isEmpty()) {
                        loadProfileImage(profileImageUrl);
                    }
                } else {
                    Log.d(TAG, "No such user");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.d(TAG, "Database error: " + error.getMessage());
            }
        });
    }

    private void updateUserInfo() {
        String newName = nameEditText.getText().toString().trim();
        String newEmail = emailEditText.getText().toString().trim();
        String newPhoneNumber = phoneNumberEditText.getText().toString().trim();
        String newPassword = passwordEditText.getText().toString().trim();

        userRef.child("name").setValue(newName);
        userRef.child("email").setValue(newEmail);
        userRef.child("phoneNumber").setValue(newPhoneNumber);

        if (currentUser != null && !newPassword.isEmpty()) {
            currentUser.updatePassword(newPassword)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Log.d(TAG, "User password updated.");
                        } else {
                            Log.w(TAG, "Error updating password", task.getException());
                        }
                    });
        }

        // Convert ImageView to Bitmap
        BitmapDrawable drawable = (BitmapDrawable) profileImageView.getDrawable();
        if (drawable != null) {
            Bitmap profileBitmap = drawable.getBitmap();

            // Convert Bitmap to Uri
            Uri imageUri = getImageUri(BuyerEditProfile.this, profileBitmap);

            // Check if the "profileImageUrl" field exists in the database
            userRef.child("profileImageUrl").addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (!snapshot.exists()) {
                        // If "profileImageUrl" doesn't exist, create the field with an initial value
                        userRef.child("profileImageUrl").setValue("");
                    }

                    // Now, proceed with updating the profile image
                    if (imageUri != null) {
                        uploadProfileImage(imageUri);
                    } else {
                        // If no image is selected, directly retrieve user info
                        retrieveUserInfo(usernameEditText.getText().toString());
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Log.d(TAG, "Database error: " + error.getMessage());
                }
            });
        } else {
            // Handle the case where the drawable is null
            Toast.makeText(BuyerEditProfile.this, "Error: Drawable is null", Toast.LENGTH_SHORT).show();
            Log.e(TAG, "Error: Drawable is null");
        }
    }

    // Utility method to convert Bitmap to Uri
    private Uri getImageUri(Context context, Bitmap inImage) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        inImage.compress(Bitmap.CompressFormat.JPEG, 100, bytes);
        String path = MediaStore.Images.Media.insertImage(context.getContentResolver(), inImage, "Title", null);
        return Uri.parse(path);
    }


    private void loadProfileImage(String imageUrl) {
        Picasso.get().load(imageUrl).into(profileImageView, new Callback() {
            @Override
            public void onSuccess() {
                Log.d(TAG, "Profile image loaded successfully");
            }

            @Override
            public void onError(Exception e) {
                Log.e(TAG, "Error loading profile image", e);
            }
        });
    }

    private void uploadProfileImage(Uri imageUri) {
        Log.d(TAG, "uploadProfileImage: Start");
        if (currentUser != null && userRef != null && imageUri != null) {
            String imageName = "profile_image_" + currentUser.getUid();
            StorageReference imageRef = FirebaseStorage.getInstance().getReference().child("profile_images/" + imageName);

            // Add an OnSuccessListener and OnFailureListener to handle the result of the upload
            imageRef.putFile(imageUri)
                    .addOnSuccessListener(taskSnapshot -> {
                        // Image upload successful, retrieve the download URL
                        imageRef.getDownloadUrl().addOnSuccessListener(uri -> {
                                    Log.d(TAG, "Image download URL: " + uri.toString());

                                    // Update profile image URL in the database
                                    userRef.child("profileImageUrl").setValue(uri.toString())
                                            .addOnSuccessListener(aVoid -> {
                                                Toast.makeText(BuyerEditProfile.this, "Profile image updated successfully", Toast.LENGTH_SHORT).show();
                                                Log.d(TAG, "Profile image URL saved successfully: " + uri.toString());

                                                // After image upload and URL update, retrieve user info
                                                retrieveUserInfo(usernameEditText.getText().toString());
                                            })
                                            .addOnFailureListener(e -> {
                                                Toast.makeText(BuyerEditProfile.this, "Error updating profile image in the database", Toast.LENGTH_SHORT).show();
                                                Log.e(TAG, "Error updating profile image in the database", e);
                                            });
                                })
                                .addOnFailureListener(e -> {
                                    Toast.makeText(BuyerEditProfile.this, "Error retrieving image download URL", Toast.LENGTH_SHORT).show();
                                    Log.e(TAG, "Error retrieving image download URL", e);
                                });
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(BuyerEditProfile.this, "Error uploading image to Firebase Storage", Toast.LENGTH_SHORT).show();
                        Log.e(TAG, "Error uploading image to Firebase Storage", e);
                    })
                    .addOnCompleteListener(task -> {
                        Log.d(TAG, "Image upload complete");
                    });
        } else {
            // Handle the case where currentUser, userRef, or imageUri is null
            Toast.makeText(BuyerEditProfile.this, "Error: currentUser, userRef, or imageUri is null", Toast.LENGTH_SHORT).show();
            Log.e(TAG, "Error: currentUser, userRef, or imageUri is null");
        }
    }



}
