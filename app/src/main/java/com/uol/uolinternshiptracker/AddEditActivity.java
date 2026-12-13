package com.uol.uolinternshiptracker;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class AddEditActivity extends AppCompatActivity {

    public static final String EXTRA_APP_ID = "APP_ID";
    private static final String[] STATUSES = {"Applied", "Interview", "Offer", "Rejected"};

    private TextInputEditText etCompany, etRole, etAppliedOn, etNotes;
    private Spinner spinnerStatus;
    private MaterialButton btnSave;
    private DatabaseReference appsRef;
    private String editAppId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit);

        String uid = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid() : null;
        if (uid == null) {
            finish();
            return;
        }

        appsRef = FirebaseDatabase.getInstance("https://uol-internship-tracker-3d679-default-rtdb.asia-southeast1.firebasedatabase.app/")
                .getReference("users")
                .child(uid)
                .child("applications");

        MaterialToolbar toolbar = findViewById(R.id.toolbarAddEdit);
        toolbar.setNavigationOnClickListener(v -> finish());

        etCompany = findViewById(R.id.etCompany);
        etRole = findViewById(R.id.etRole);
        spinnerStatus = findViewById(R.id.spinnerStatus);
        etAppliedOn = findViewById(R.id.etAppliedOn);
        etNotes = findViewById(R.id.etNotes);
        btnSave = findViewById(R.id.btnSave);

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, STATUSES);
        spinnerStatus.setAdapter(spinnerAdapter);

        Calendar cal = Calendar.getInstance();
        etAppliedOn.setText(formatDate(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)));
        etAppliedOn.setOnClickListener(v -> showDatePicker());

        editAppId = getIntent().getStringExtra(EXTRA_APP_ID);
        if (editAppId != null) {
            toolbar.setTitle("Edit Application");
            btnSave.setText("Save changes");
            loadExistingApplication(editAppId);
        } else {
            toolbar.setTitle("Add Application");
            btnSave.setText("Save application");
        }

        btnSave.setOnClickListener(v -> saveApplication());
    }

    private void showDatePicker() {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, dayOfMonth) ->
                etAppliedOn.setText(formatDate(year, month, dayOfMonth)),
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private String formatDate(int year, int monthZeroBased, int day) {
        return String.format(Locale.US, "%04d-%02d-%02d", year, monthZeroBased + 1, day);
    }

    private void loadExistingApplication(String id) {
        appsRef.child(id).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                InternshipApplication app = snapshot.getValue(InternshipApplication.class);
                if (app != null) {
                    etCompany.setText(app.getCompany());
                    etRole.setText(app.getRole());
                    etAppliedOn.setText(app.getAppliedOn());
                    etNotes.setText(app.getNotes());
                    for (int i = 0; i < STATUSES.length; i++) {
                        if (STATUSES[i].equalsIgnoreCase(app.getStatus())) {
                            spinnerStatus.setSelection(i);
                            break;
                        }
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(AddEditActivity.this, "Load error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveApplication() {
        String company = etCompany.getText() != null ? etCompany.getText().toString().trim() : "";
        String role = etRole.getText() != null ? etRole.getText().toString().trim() : "";
        String status = spinnerStatus.getSelectedItem().toString();
        String appliedOn = etAppliedOn.getText() != null ? etAppliedOn.getText().toString().trim() : "";
        String notes = etNotes.getText() != null ? etNotes.getText().toString().trim() : "";

        if (TextUtils.isEmpty(company)) {
            etCompany.setError("Company is required");
            etCompany.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(role)) {
            etRole.setError("Role is required");
            etRole.requestFocus();
            return;
        }

        if (editAppId == null) {
            String newId = appsRef.push().getKey();
            if (newId == null) return;
            InternshipApplication app = new InternshipApplication(newId, company, role, status, appliedOn, notes);
            appsRef.child(newId).setValue(app)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(this, "Application saved", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Save failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
        } else {
            Map<String, Object> updates = new HashMap<>();
            updates.put("company", company);
            updates.put("role", role);
            updates.put("status", status);
            updates.put("appliedOn", appliedOn);
            updates.put("notes", notes);

            appsRef.child(editAppId).updateChildren(updates)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(this, "Application updated", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Update failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
        }
    }
}
