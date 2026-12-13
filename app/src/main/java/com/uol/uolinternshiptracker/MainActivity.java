package com.uol.uolinternshiptracker;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MainActivity extends AppCompatActivity implements ApplicationAdapter.OnApplicationActionListener {

    private CoordinatorLayout coordinatorMain;
    private TextView tvCount, tvEmpty;
    private ApplicationAdapter adapter;
    private final List<InternshipApplication> applicationList = new ArrayList<>();

    private FirebaseAuth mAuth;
    private DatabaseReference appsRef;
    private ValueEventListener appsListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            goToLogin();
            return;
        }

        coordinatorMain = findViewById(R.id.coordinatorMain);
        tvCount = findViewById(R.id.tvCount);
        tvEmpty = findViewById(R.id.tvEmpty);

        MaterialToolbar toolbar = findViewById(R.id.toolbarMain);
        toolbar.inflateMenu(R.menu.menu_main);
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_logout) {
                mAuth.signOut();
                goToLogin();
                return true;
            }
            return false;
        });

        RecyclerView recyclerView = findViewById(R.id.recyclerApplications);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ApplicationAdapter(applicationList, this);
        recyclerView.setAdapter(adapter);

        ExtendedFloatingActionButton fabAdd = findViewById(R.id.fabAdd);
        fabAdd.setOnClickListener(v ->
                startActivity(new Intent(this, AddEditActivity.class)));

        appsRef = FirebaseDatabase.getInstance("https://uol-internship-tracker-3d679-default-rtdb.asia-southeast1.firebasedatabase.app/")
                .getReference("users")
                .child(currentUser.getUid())
                .child("applications");

        attachLiveListener();
    }

    private void attachLiveListener() {
        appsListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                applicationList.clear();
                for (DataSnapshot child : snapshot.getChildren()) {
                    InternshipApplication app = child.getValue(InternshipApplication.class);
                    if (app != null) {
                        if (app.getId() == null) {
                            app.setId(child.getKey());
                        }
                        applicationList.add(app);
                    }
                }
                Collections.reverse(applicationList);
                adapter.notifyDataSetChanged();

                tvCount.setText(applicationList.size() + " applications");
                tvEmpty.setVisibility(applicationList.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(MainActivity.this, "Database error: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        };
        appsRef.addValueEventListener(appsListener);
    }

    @Override
    public void onApplicationClick(InternshipApplication app) {
        Intent intent = new Intent(this, AddEditActivity.class);
        intent.putExtra(AddEditActivity.EXTRA_APP_ID, app.getId());
        startActivity(intent);
    }

    @Override
    public void onApplicationLongClick(InternshipApplication app) {
        new AlertDialog.Builder(this)
                .setTitle("Delete application?")
                .setMessage("Delete the application to " + app.getCompany() + "?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> deleteWithUndo(app))
                .show();
    }

    private void deleteWithUndo(InternshipApplication deletedApp) {
        if (deletedApp.getId() == null) return;
        String id = deletedApp.getId();

        appsRef.child(id).removeValue().addOnSuccessListener(unused ->
                Snackbar.make(coordinatorMain, "Application deleted", Snackbar.LENGTH_LONG)
                        .setAction("UNDO", v -> appsRef.child(id).setValue(deletedApp))
                        .show());
    }

    private void goToLogin() {
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (appsRef != null && appsListener != null) {
            appsRef.removeEventListener(appsListener);
        }
    }
}
