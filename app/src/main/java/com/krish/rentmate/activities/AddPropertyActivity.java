package com.krish.rentmate.activities;

import android.Manifest;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.krish.rentmate.R;
import com.krish.rentmate.models.Property;
import com.krish.rentmate.repositories.AuthRepository;
import com.krish.rentmate.repositories.PropertyRepository;
import com.krish.rentmate.repositories.RepositoryCallback;
import com.krish.rentmate.repositories.StorageRepository;
import com.krish.rentmate.utils.LocationHelper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class AddPropertyActivity extends AppCompatActivity {

    private TextInputEditText etTitle, etDescription, etRent, etDeposit, etPropertyType,
            etFurnishing, etBedrooms, etBathrooms, etAddress, etLocality, etCity;
    private ImageView ivPropertyPreview;
    private TextView tvCoordsStatus;
    private ChipGroup chipGroupAmenities;
    private MaterialButton btnSubmit;

    private Uri selectedImageUri;
    private double selectedLat = 0.0;
    private double selectedLng = 0.0;

    private final ActivityResultLauncher<String> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    selectedImageUri = uri;
                    Glide.with(this).load(uri).centerCrop().into(ivPropertyPreview);
                }
            });

    private final ActivityResultLauncher<String[]> locationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                Boolean fine = result.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false);
                Boolean coarse = result.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION, false);
                if (Boolean.TRUE.equals(fine) || Boolean.TRUE.equals(coarse)) {
                    fetchGpsLocation();
                } else {
                    Snackbar.make(etTitle, R.string.location_permission_needed, Snackbar.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_property);

        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        ivPropertyPreview = findViewById(R.id.ivPropertyPreview);
        tvCoordsStatus = findViewById(R.id.tvCoordsStatus);
        chipGroupAmenities = findViewById(R.id.chipGroupAmenities);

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

        MaterialButton btnPickPhoto = findViewById(R.id.btnPickPropertyPhoto);
        btnPickPhoto.setOnClickListener(v -> pickImageLauncher.launch("image/*"));

        MaterialButton btnUseGps = findViewById(R.id.btnUseCurrentLocation);
        btnUseGps.setOnClickListener(v -> {
            if (LocationHelper.hasLocationPermission(this)) {
                fetchGpsLocation();
            } else {
                locationPermissionLauncher.launch(new String[]{
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                });
            }
        });

        btnSubmit = findViewById(R.id.btnSubmit);
        btnSubmit.setOnClickListener(v -> submitProperty());
    }

    private void fetchGpsLocation() {
        LocationHelper.getCurrentLocation(this, new LocationHelper.LocationResultCallback() {
            @Override
            public void onSuccess(Location location) {
                selectedLat = location.getLatitude();
                selectedLng = location.getLongitude();
                tvCoordsStatus.setText(String.format(Locale.US, "GPS: %.4f, %.4f", selectedLat, selectedLng));
            }

            @Override
            public void onError(String errorMessage) {
                Snackbar.make(etTitle, errorMessage, Snackbar.LENGTH_SHORT).show();
            }
        });
    }

    private String getSelectedAmenities() {
        List<String> selected = new ArrayList<>();
        for (int i = 0; i < chipGroupAmenities.getChildCount(); i++) {
            if (chipGroupAmenities.getChildAt(i) instanceof Chip) {
                Chip chip = (Chip) chipGroupAmenities.getChildAt(i);
                if (chip.isChecked()) {
                    selected.add(chip.getText().toString());
                }
            }
        }
        return selected.isEmpty() ? "Wi-Fi" : String.join(", ", selected);
    }

    private void resolveCoordinatesFromAddress(String fullAddress) {
        if (selectedLat != 0.0 || selectedLng != 0.0) return;
        try {
            Geocoder geocoder = new Geocoder(this, Locale.getDefault());
            List<Address> addresses = geocoder.getFromLocationName(fullAddress, 1);
            if (addresses != null && !addresses.isEmpty()) {
                selectedLat = addresses.get(0).getLatitude();
                selectedLng = addresses.get(0).getLongitude();
            }
        } catch (Exception ignored) {}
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

        int rent = 0, deposit = 0, bed = 1, bath = 1;
        try {
            rent = Integer.parseInt(rentStr);
            if (!depositStr.isEmpty()) deposit = Integer.parseInt(depositStr);
            if (!bedStr.isEmpty()) bed = Math.max(1, Integer.parseInt(bedStr));
            if (!bathStr.isEmpty()) bath = Math.max(1, Integer.parseInt(bathStr));
        } catch (NumberFormatException ignored) {}

        if (rent <= 0) {
            Snackbar.make(etRent, "Enter a valid monthly rent.", Snackbar.LENGTH_SHORT).show();
            return;
        }

        String currentUid = AuthRepository.getInstance().isUserAuthenticated() ?
                AuthRepository.getInstance().getCurrentUser().getUid() : "guest";

        String fullQueryAddr = (address.isEmpty() ? "" : address + ", ") + loc + (city.isEmpty() ? "" : ", " + city);
        resolveCoordinatesFromAddress(fullQueryAddr);

        Property p = new Property();
        p.setOwnerId(currentUid);
        p.setTitle(title);
        p.setDescription(desc);
        p.setRent(rent);
        p.setDeposit(deposit);
        p.setRating(5.0f);
        p.setType(type);
        p.setFurnishing(furn.isEmpty() ? "Semi-Furnished" : furn);
        p.setBedrooms(bed);
        p.setBathrooms(bath);
        p.setAddress(address.isEmpty() ? fullQueryAddr : address);
        p.setLocality(loc);
        p.setCity(city.isEmpty() ? loc : city);
        p.setAmenities(getSelectedAmenities());
        p.setAvailable(true);
        p.setLatitude(selectedLat);
        p.setLongitude(selectedLng);

        btnSubmit.setEnabled(false);
        btnSubmit.setText("Publishing...");

        if (selectedImageUri != null) {
            String tempPropFolder = "prop_" + System.currentTimeMillis();
            StorageRepository.getInstance().uploadPropertyImage(currentUid, tempPropFolder, selectedImageUri, new RepositoryCallback<String>() {
                @Override
                public void onSuccess(String downloadUrl) {
                    p.setImageUrls(Collections.singletonList(downloadUrl));
                    savePropertyToFirestore(p);
                }

                @Override
                public void onError(String errorMessage) {
                    // Save listing even if image upload fails (e.g. offline/rules)
                    savePropertyToFirestore(p);
                }
            });
        } else {
            savePropertyToFirestore(p);
        }
    }

    private void savePropertyToFirestore(Property p) {
        PropertyRepository.getInstance().addProperty(p, new RepositoryCallback<String>() {
            @Override
            public void onSuccess(String result) {
                Snackbar.make(etTitle, "Property listed successfully!", Snackbar.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onError(String errorMessage) {
                btnSubmit.setEnabled(true);
                btnSubmit.setText("Publish Listing");
                Snackbar.make(etTitle, "Failed to list property: " + errorMessage, Snackbar.LENGTH_SHORT).show();
            }
        });
    }
}
