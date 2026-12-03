package com.krish.rentmate.activities;

import android.os.Bundle;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.krish.rentmate.R;
import com.krish.rentmate.models.Property;
import com.krish.rentmate.repositories.AuthRepository;
import com.krish.rentmate.repositories.PropertyRepository;
import com.krish.rentmate.repositories.RepositoryCallback;

public class AddPropertyActivity extends AppCompatActivity {

    private TextInputEditText etTitle, etDescription, etRent, etDeposit, etPropertyType, 
            etFurnishing, etBedrooms, etBathrooms, etAddress, etLocality, etCity;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_property);

        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        etRent = findViewById(R.id.etRent);
        etDeposit = findViewById(R.id.etDeposit);
        etPropertyType = findViewById(R.id.etPropertyType);
        etFurnishing = findViewById(R.id.etFurnishing);
        etBedrooms = findViewById(R.id.etBedrooms);
        etBathrooms = findViewById(R.id.etBathrooms);
        etAddress = findViewById(R.id.etAddress);
        etLocality = findViewById(R.id.etLocality);
        etCity = findViewById(R.id.etCity);

        MaterialButton btnSubmit = findViewById(R.id.btnSubmit);
        btnSubmit.setOnClickListener(v -> submitProperty());
    }

    private void submitProperty() {
        String title = etTitle.getText() != null ? etTitle.getText().toString().trim() : "";
        String desc = etDescription.getText() != null ? etDescription.getText().toString().trim() : "";
        String rentStr = etRent.getText() != null ? etRent.getText().toString().trim() : "";
        String depositStr = etDeposit.getText() != null ? etDeposit.getText().toString().trim() : "";
        String type = etPropertyType.getText() != null ? etPropertyType.getText().toString().trim() : "";
        String furn = etFurnishing.getText() != null ? etFurnishing.getText().toString().trim() : "";
        String bedStr = etBedrooms.getText() != null ? etBedrooms.getText().toString().trim() : "";
        String bathStr = etBathrooms.getText() != null ? etBathrooms.getText().toString().trim() : "";
        String address = etAddress.getText() != null ? etAddress.getText().toString().trim() : "";
        String loc = etLocality.getText() != null ? etLocality.getText().toString().trim() : "";
        String city = etCity.getText() != null ? etCity.getText().toString().trim() : "";

        if (title.isEmpty() || rentStr.isEmpty() || type.isEmpty() || loc.isEmpty()) {
            Snackbar.make(etTitle, "Please fill required fields (Title, Rent, Type, Locality)", Snackbar.LENGTH_SHORT).show();
            return;
        }

        int rent = 0;
        int deposit = 0;
        int bed = 0;
        int bath = 0;
        try {
            rent = Integer.parseInt(rentStr);
            if (!depositStr.isEmpty()) deposit = Integer.parseInt(depositStr);
            if (!bedStr.isEmpty()) bed = Integer.parseInt(bedStr);
            if (!bathStr.isEmpty()) bath = Integer.parseInt(bathStr);
        } catch (NumberFormatException ignored) {}

        String currentUid = AuthRepository.getInstance().isUserAuthenticated() ? 
                AuthRepository.getInstance().getCurrentUser().getUid() : "guest";

        Property p = new Property();
        p.setOwnerId(currentUid);
        p.setTitle(title);
        p.setDescription(desc);
        p.setRent(rent);
        // Map deposit to rating temporarily for schema compatibility or adapt schema
        p.setRating(5.0f);
        p.setType(type);
        p.setFurnishing(furn);
        p.setBedrooms(bed);
        p.setBathrooms(bath);
        p.setAddress(loc + ", " + city);
        p.setAmenities("WiFi, Parking"); // Default mock for input
        p.setAvailable(true);
        p.setLatitude(28.4595); // Default generic Gurgaon lat
        p.setLongitude(77.0266); // Default generic Gurgaon lng

        PropertyRepository.getInstance().addProperty(p, new RepositoryCallback<String>() {
            @Override
            public void onSuccess(String result) {
                Snackbar.make(etTitle, "Property listed successfully!", Snackbar.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onError(String errorMessage) {
                Snackbar.make(etTitle, "Failed to list property: " + errorMessage, Snackbar.LENGTH_SHORT).show();
            }
        });
    }
}