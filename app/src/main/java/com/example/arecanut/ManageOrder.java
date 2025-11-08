package com.example.arecanut;

import android.os.Bundle;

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
import android.widget.ImageView;
import android.widget.TextView;
import com.firebase.ui.database.FirebaseRecyclerAdapter;
import com.firebase.ui.database.FirebaseRecyclerOptions;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ManageOrder extends AppCompatActivity {
    private SearchView searchView;
    MainModel mainModel;
    RecyclerView recyclerView;
    MainAdapter mainAdapter;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.manageproduct);
        searchView = findViewById(R.id.searchview);

        recyclerView = (RecyclerView) findViewById(R.id.rv1);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        FirebaseRecyclerOptions<MainModel> options =
                new FirebaseRecyclerOptions.Builder<MainModel>()
                        .setQuery(FirebaseDatabase.getInstance().getReference().child("Details"), MainModel.class)
                        .build();
        mainAdapter = new MainAdapter(options);
        recyclerView.setAdapter(mainAdapter);
        searchView.setOnQueryTextListener(new OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filterList(query);
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterList(newText);
                return false;
            }
        });

    }
    @Override
    protected void onStart() {
        super.onStart();
        mainAdapter.startListening();

    }
    private void filterList(String text) {
        try {
            FirebaseRecyclerOptions<MainModel> filteredOptions =
                    new FirebaseRecyclerOptions.Builder<MainModel>()
                            .setQuery(
                                    FirebaseDatabase.getInstance()
                                            .getReference()
                                            .child("Details")
                                            .orderByChild("category")
                                            // Replace with the field you want to search by
                                            .startAt(text.toLowerCase(Locale.getDefault()))
                                            .endAt(text.toLowerCase(Locale.getDefault()) + "\uf8ff"),
                                    MainModel.class)
                            .build();

            mainAdapter.updateOptions(filteredOptions);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
