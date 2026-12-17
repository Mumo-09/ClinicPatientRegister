package com.example.clinicpatientregister;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.Source;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

public class MainActivity extends AppCompatActivity {

    EditText edtPatientId, edtFullName, edtAge, edtPhone;

    RadioGroup radioGender;

    Spinner spinnerWard, spinnerWardFilter;

    CompoundButton switchAdmitted, switchAdmittedOnly;

    Button btnRegister, btnSearch, btnUpdate,
            btnDelete, btnClear;

    TextView txtStatus, txtCount;

    RecyclerView recyclerPatients;

    FirebaseFirestore db;

    PatientAdapter adapter;

    ListenerRegistration patientListener;

    private static final String COLLECTION = "patients";

    private static final String[] WARDS = {
            "Outpatient",
            "Maternity",
            "Paediatrics",
            "Surgical"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        bindViews();

        db = FirebaseFirestore.getInstance();

        setupRecyclerView();

        setupSpinners();

        setupButtons();

        listenForPatients();
    }

    private void bindViews() {

        edtPatientId = findViewById(R.id.edtPatientId);
        edtFullName = findViewById(R.id.edtFullName);
        edtAge = findViewById(R.id.edtAge);
        edtPhone = findViewById(R.id.edtPhone);

        radioGender = findViewById(R.id.radioGender);

        spinnerWard = findViewById(R.id.spinnerWard);
        spinnerWardFilter = findViewById(R.id.spinnerWardFilter);

        switchAdmitted = findViewById(R.id.switchAdmitted);
        switchAdmittedOnly = findViewById(R.id.switchAdmittedOnly);

        btnRegister = findViewById(R.id.btnRegister);
        btnSearch = findViewById(R.id.btnSearch);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);
        btnClear = findViewById(R.id.btnClear);

        txtStatus = findViewById(R.id.txtStatus);
        txtCount = findViewById(R.id.txtCount);

        recyclerPatients = findViewById(R.id.recyclerPatients);
    }

    // SETUP SPINNERS

    private void setupSpinners() {

        ArrayAdapter<String> wardAdapter =
                new ArrayAdapter<>(
                        this,
                        R.layout.spinner_item,
                        WARDS
                );

        wardAdapter.setDropDownViewResource(
                R.layout.spinner_dropdown_item
        );

        spinnerWard.setAdapter(wardAdapter);

        List<String> filters = new ArrayList<>();

        filters.add("All wards");

        filters.addAll(Arrays.asList(WARDS));

        ArrayAdapter<String> filterAdapter =
                new ArrayAdapter<>(
                        this,
                        R.layout.spinner_item,
                        filters
                );

        filterAdapter.setDropDownViewResource(
                R.layout.spinner_dropdown_item
        );

        spinnerWardFilter.setAdapter(filterAdapter);

        spinnerWardFilter.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        listenForPatients();
                    }

                    @Override
                    public void onNothingSelected(
                            AdapterView<?> parent) {
                    }
                }
        );

        switchAdmittedOnly.setOnCheckedChangeListener(
                (buttonView, isChecked) -> listenForPatients()
        );
    }

    // SETUP RECYCLERVIEW

    private void setupRecyclerView() {

        adapter = new PatientAdapter(this::displayPatient);

        recyclerPatients.setLayoutManager(
                new LinearLayoutManager(this)
        );

        recyclerPatients.setAdapter(adapter);

        recyclerPatients.setNestedScrollingEnabled(false);
    }

    // BUTTON ACTIONS

    private void setupButtons() {

        btnRegister.setOnClickListener(v -> registerPatient());

        btnSearch.setOnClickListener(v -> searchPatient());

        btnUpdate.setOnClickListener(v -> updatePatient());

        btnDelete.setOnClickListener(v -> confirmDelete());

        btnClear.setOnClickListener(v -> clearForm());
    }

    // VALIDATION

    private boolean validateForm() {

        String id = edtPatientId.getText().toString().trim();

        String name = edtFullName.getText().toString().trim();

        String ageText = edtAge.getText().toString().trim();

        String phone = edtPhone.getText().toString().trim();

        if (!Pattern.matches("P[0-9]{4}", id)) {

            edtPatientId.setError(
                    "Use P followed by 4 digits, e.g. P0001"
            );

            edtPatientId.requestFocus();

            return false;
        }

        if (name.length() < 3) {

            edtFullName.setError(
                    "Name must have at least 3 characters"
            );

            edtFullName.requestFocus();

            return false;
        }

        if (radioGender.getCheckedRadioButtonId() == -1) {

            showStatus("Please select gender.");

            return false;
        }

        if (ageText.isEmpty()) {

            edtAge.setError("Enter patient age");

            edtAge.requestFocus();

            return false;
        }

        int age;

        try {

            age = Integer.parseInt(ageText);

        } catch (NumberFormatException e) {

            edtAge.setError("Enter a valid whole number");

            edtAge.requestFocus();

            return false;
        }

        if (age < 0 || age > 120) {

            edtAge.setError("Age must be between 0 and 120");

            edtAge.requestFocus();

            return false;
        }

        if (!Pattern.matches("(07|01)[0-9]{8}", phone)) {

            edtPhone.setError(
                    "Enter 10 digits starting with 07 or 01"
            );

            edtPhone.requestFocus();

            return false;
        }

        return true;
    }

    // GET PATIENT DETAILS FROM FORM

    private Patient readPatientFromForm() {

        int selectedId =
                radioGender.getCheckedRadioButtonId();

        RadioButton selectedGender =
                findViewById(selectedId);

        return new Patient(

                edtPatientId.getText().toString().trim(),

                edtFullName.getText().toString().trim(),

                selectedGender.getText().toString(),

                Integer.parseInt(
                        edtAge.getText().toString().trim()
                ),

                edtPhone.getText().toString().trim(),

                spinnerWard.getSelectedItem().toString(),

                switchAdmitted.isChecked()
        );
    }

    // CREATE / REGISTER PATIENT

    private void registerPatient() {

        if (!validateForm()) {
            return;
        }

        Patient patient = readPatientFromForm();

        DocumentReference ref = db.collection(COLLECTION)
                .document(patient.getPatientId());

        // Check for duplicate IDs using a transaction.

        db.runTransaction(transaction -> {

            if (transaction.get(ref).exists()) {

                throw new IllegalStateException(
                        "DUPLICATE_PATIENT"
                );
            }

            transaction.set(ref, patient);

            return null;

        }).addOnSuccessListener(unused -> {

            showStatus("Patient registered successfully!");

            clearForm();

        }).addOnFailureListener(error -> {

            if (error.getMessage() != null &&
                    error.getMessage().contains("DUPLICATE_PATIENT")) {

                edtPatientId.setError(
                        "Patient ID already exists"
                );

                showStatus("Duplicate registration refused.");

                return;
            }

            // Transactions require connectivity.
            // If offline, check local cache before queuing a write.

            ref.get(Source.CACHE)
                    .addOnSuccessListener(cached -> {

                        if (cached.exists()) {

                            showStatus(
                                    "Patient ID already exists in local cache."
                            );

                        } else {

                            ref.set(patient)
                                    .addOnSuccessListener(unused2 -> {

                                        showStatus(
                                                "Patient saved locally. It will sync when online."
                                        );

                                        clearForm();

                                    })
                                    .addOnFailureListener(e ->
                                            showStatus(
                                                    "Registration failed: " +
                                                            e.getLocalizedMessage()
                                            )
                                    );
                        }
                    })
                    .addOnFailureListener(e ->
                            showStatus(
                                    "Could not check local cache: " +
                                            e.getLocalizedMessage()
                            )
                    );
        });
    }

    // READ / SEARCH PATIENT

    private void searchPatient() {

        String id =
                edtPatientId.getText().toString().trim();

        if (!Pattern.matches("P[0-9]{4}", id)) {

            edtPatientId.setError(
                    "Enter a valid Patient ID"
            );

            return;
        }

        db.collection(COLLECTION)
                .document(id)
                .get()
                .addOnSuccessListener(snapshot -> {

                    if (snapshot.exists()) {

                        Patient patient =
                                snapshot.toObject(Patient.class);

                        if (patient != null) {

                            displayPatient(patient);

                            showStatus("Patient found successfully.");
                        }

                    } else {

                        showStatus("Patient not found.");
                    }

                })
                .addOnFailureListener(e ->

                        showStatus(
                                "Search failed: " +
                                        e.getLocalizedMessage()
                        )
                );
    }

    // UPDATE PATIENT

    private void updatePatient() {

        if (!validateForm()) {
            return;
        }

        Patient patient = readPatientFromForm();

        DocumentReference ref =
                db.collection(COLLECTION)
                        .document(patient.getPatientId());

        ref.get().addOnSuccessListener(snapshot -> {

            if (!snapshot.exists()) {

                showStatus(
                        "Patient does not exist. Search first."
                );

                return;
            }

            ref.update(

                    "fullName", patient.getFullName(),

                    "gender", patient.getGender(),

                    "age", patient.getAge(),

                    "phone", patient.getPhone(),

                    "ward", patient.getWard(),

                    "admitted", patient.isAdmitted()

            ).addOnSuccessListener(unused ->

                    showStatus("Patient updated successfully.")

            ).addOnFailureListener(e ->

                    showStatus(
                            "Update failed: " +
                                    e.getLocalizedMessage()
                    )
            );

        }).addOnFailureListener(e ->

                showStatus(
                        "Could not find patient: " +
                                e.getLocalizedMessage()
                )
        );
    }

    // DELETE CONFIRMATION

    private void confirmDelete() {

        String id =
                edtPatientId.getText().toString().trim();

        if (!Pattern.matches("P[0-9]{4}", id)) {

            edtPatientId.setError(
                    "Enter a valid Patient ID"
            );

            return;
        }

        new AlertDialog.Builder(this)

                .setTitle("Delete Patient")

                .setMessage(
                        "Are you sure you want to delete patient " +
                                id + "?"
                )

                .setNegativeButton(
                        "Cancel",
                        (dialog, which) -> dialog.dismiss()
                )

                .setPositiveButton(
                        "Delete",
                        (dialog, which) -> deletePatient(id)
                )

                .show();
    }

    private void deletePatient(String id) {

        db.collection(COLLECTION)
                .document(id)
                .delete()

                .addOnSuccessListener(unused -> {

                    showStatus("Patient deleted successfully.");

                    clearForm();

                })

                .addOnFailureListener(e ->

                        showStatus(
                                "Delete failed: " +
                                        e.getLocalizedMessage()
                        )
                );
    }

    // DISPLAY SELECTED PATIENT

    private void displayPatient(Patient patient) {

        edtPatientId.setText(patient.getPatientId());

        edtFullName.setText(patient.getFullName());

        edtAge.setText(
                String.valueOf(patient.getAge())
        );

        edtPhone.setText(patient.getPhone());

        if ("Female".equalsIgnoreCase(patient.getGender())) {

            radioGender.check(R.id.radioFemale);

        } else {

            radioGender.check(R.id.radioMale);
        }

        int position =
                Arrays.asList(WARDS).indexOf(patient.getWard());

        if (position >= 0) {

            spinnerWard.setSelection(position);
        }

        switchAdmitted.setChecked(
                patient.isAdmitted()
        );
    }

    // CLEAR FORM

    private void clearForm() {

        edtPatientId.setText("");

        edtFullName.setText("");

        edtAge.setText("");

        edtPhone.setText("");

        radioGender.clearCheck();

        spinnerWard.setSelection(0);

        switchAdmitted.setChecked(false);

        edtPatientId.requestFocus();
    }

    // REAL-TIME FIRESTORE LISTENER

    private void listenForPatients() {

        if (db == null || adapter == null) {
            return;
        }

        if (patientListener != null) {

            patientListener.remove();
        }

        Query query = db.collection(COLLECTION);

        String selectedWard =
                spinnerWardFilter.getSelectedItem() == null
                        ? "All wards"
                        : spinnerWardFilter.getSelectedItem().toString();

        // Bonus: filter by ward.

        if (!selectedWard.equals("All wards")) {

            query = query.whereEqualTo(
                    "ward",
                    selectedWard
            );
        }

        patientListener =
                query.addSnapshotListener((snapshots, error) -> {

                    if (error != null) {

                        showStatus(
                                "Live register error: " +
                                        error.getLocalizedMessage()
                        );

                        return;
                    }

                    if (snapshots == null) {
                        return;
                    }

                    List<Patient> patients =
                            new ArrayList<>();

                    for (DocumentSnapshot document :
                            snapshots.getDocuments()) {

                        Patient patient =
                                document.toObject(Patient.class);

                        if (patient != null) {

                            // Bonus: show admitted patients only.

                            if (!switchAdmittedOnly.isChecked()
                                    || patient.isAdmitted()) {

                                patients.add(patient);
                            }
                        }
                    }

                    patients.sort((a, b) -> {
                        String idA = a.getPatientId() != null ? a.getPatientId() : "";
                        String idB = b.getPatientId() != null ? b.getPatientId() : "";
                        return idA.compareTo(idB);
                    });

                    adapter.setPatients(patients);

                    txtCount.setText(
                            "Showing " + patients.size() +
                                    " patient(s)"
                    );
                });
    }

    // DISPLAY STATUS

    private void showStatus(String message) {

        txtStatus.setText(message);

        Toast.makeText(
                this,
                message,
                Toast.LENGTH_SHORT
        ).show();
    }

    @Override
    protected void onDestroy() {

        super.onDestroy();

        if (patientListener != null) {

            patientListener.remove();
        }
    }
}