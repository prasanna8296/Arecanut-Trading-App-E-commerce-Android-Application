package com.example.arecanut;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.widget.SearchView.OnQueryTextListener;


import android.app.Activity;
import android.content.ClipData;
import android.content.Intent;
import android.media.RouteListingPreference;
import android.os.Bundle;
import android.transition.ChangeTransform;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.ImageView;
import android.widget.TextView;
import com.firebase.ui.database.FirebaseRecyclerAdapter;
import com.firebase.ui.database.FirebaseRecyclerOptions;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;


public class MainActivity extends AppCompatActivity {

    private SearchView searchView;
    TextView category;
    RecyclerView recyclerView;
    private ImageView imageView;
    MainAdapter mainAdapter;
    AddActivity addActivity;
    MainModel mainModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        WebView webView = findViewById(R.id.webView);
        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
//        webSettings.setDomStorageEnabled(true);

        webView.loadUrl("https://en.krashimitra.com/arecanut-market-price-karnataka/");

//        searchView = findViewById(R.id.searchview);
//
//        recyclerView = (RecyclerView) findViewById(R.id.rv);
////        recyclerView.setLayoutManager(new LinearLayoutManager(this));
////
////        FirebaseRecyclerOptions<MainModel> options =
////                new FirebaseRecyclerOptions.Builder<MainModel>()
////                        .setQuery(FirebaseDatabase.getInstance().getReference().child("Details"), MainModel.class)
////                        .build();
////        mainAdapter = new MainAdapter(options);
////        recyclerView.setAdapter(mainAdapter);
//
//        searchView.setOnQueryTextListener(new OnQueryTextListener() {
//            @Override
//            public boolean onQueryTextSubmit(String query) {
//                return false;
//            }
//
//            @Override
//            public boolean onQueryTextChange(String newText) {
//                filterList(newText);
//                return true;
//            }
//
//
//        });


        FloatingActionButton fab1 = findViewById(R.id.sellbutton);
        FloatingActionButton fab2 = findViewById(R.id.floatingActionButton);
        FloatingActionButton fab3 = findViewById(R.id.profilebuttonid);

        // Example click listener for FAB1
        fab1.setOnClickListener(view -> {
            // Start the next activity (replace NextActivity.class with your actual next activity)
            Intent intent = new Intent(MainActivity.this, AddActivity.class);
            startActivity(intent);
        });

        // Example click listener for FAB2
        fab2.setOnClickListener(view -> {
            // Start the next activity (replace NextActivity.class with your actual next activity)
            Intent intent = new Intent(MainActivity.this, MainActivity.class);
            startActivity(intent);
        });

        // Example click listener for FAB3
        fab3.setOnClickListener(view -> {
            // Start the next activity (replace NextActivity.class with your actual next activity)
            String sellerEmail = getIntent().getStringExtra("SELLER_EMAIL");
            Intent profileIntent = new Intent(MainActivity.this, SellerProfile.class);
            profileIntent.putExtra("SELLER_EMAIL", sellerEmail);
            startActivity(profileIntent);
        });
    }

//    @Override
//    protected void onStart() {
//        super.onStart();
//        mainAdapter.startListening();
//    }
////    @Override
////    protected void onStop() {
////        super.onStop();
////        mainAdapter.stopListening();
////    }
//    private void filterList(String text) {
//        FirebaseRecyclerOptions<MainModel> filteredOptions =
//                new FirebaseRecyclerOptions.Builder<MainModel>()
//                        .setQuery(
//                                FirebaseDatabase.getInstance()
//                                        .getReference()
//                                        .child("Details")
//                                        .orderByChild("category") // Replace with the field you want to search by
//                                        .startAt(text.toUpperCase(Locale.getDefault()))
//                                        .endAt(text.toUpperCase(Locale.getDefault()) + "\uf8ff"),
//                                MainModel.class)
//                        .build();
//
//
//        mainAdapter.updateOptions(filteredOptions);
//    }
//}
////    @Override
////    protected void onStop() {
////        super.onStop();
////        mainAdapter.stopListening();
////    }
//
////    @Override
////    public boolean onCreateOptionsMenu(Menu menu) {
////
////          getMenuInflater().inflate(R.menu.bottom_menu,menu);
////        MenuItem item=menu.findItem(R.id.searchview);
////        SearchView searchView=(SearchView)item.getActionView();
////        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
////            @Override
////            public boolean onQueryTextSubmit(String query) {
////                txtSearch(query);
////                return false;
////            }
////
////            @Override
////            public boolean onQueryTextChange(String query) {
////                txtSearch(query);
////                return false;
////            }
////        });
////       return super.onCreateOptionsMenu(menu);
////    }
////    private void txtSearch(String str)
////    {
////        FirebaseRecyclerOptions<MainModel> options =
////                new FirebaseRecyclerOptions.Builder<MainModel>()
////                        .setQuery(FirebaseDatabase.getInstance().getReference().child("Details").orderByChild("category").startAt(str).endAt(str+"~"), MainModel.class)
////                        .build();
////        mainAdapter =new MainAdapter(options);
////        mainAdapter.startListening();
////        recyclerView.setAdapter(mainAdapter);
////    }
}