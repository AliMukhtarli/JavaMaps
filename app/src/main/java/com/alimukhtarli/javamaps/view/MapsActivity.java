package com.alimukhtarli.javamaps.view;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentActivity;
import androidx.room.Room;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.widget.Toast;

import com.alimukhtarli.javamaps.R;
import com.alimukhtarli.javamaps.databinding.ActivityMapsBinding;
import com.alimukhtarli.javamaps.model.Place;
import com.alimukhtarli.javamaps.roomdb.PlaceDao;
import com.alimukhtarli.javamaps.roomdb.PlaceDatabase;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.snackbar.Snackbar;

import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class MapsActivity extends FragmentActivity implements OnMapReadyCallback, GoogleMap.OnMapLongClickListener {

    private ActivityMapsBinding binding;
    private GoogleMap mMap;

    private ActivityResultLauncher<String> permissionLauncher;
    private LocationManager locationManager;
    private LocationListener locationListener;

    private PlaceDatabase db;
    private PlaceDao placeDao;
    private final CompositeDisposable mDisposable = new CompositeDisposable();

    private Double selectedLatitude;
    private Double selectedLongitude;
    private Place selectedPlace;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMapsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Map fragment
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);

        // Permission launcher
        registerLauncher();

        // Database
        db = Room.databaseBuilder(getApplicationContext(), PlaceDatabase.class, "Places").build();
        placeDao = db.placeDao();

        // Button click listeners
        setupButtonClickListeners();

        // Intent
        Intent intent = getIntent();
        String intentInfo = intent.getStringExtra("info");

        if ("new".equals(intentInfo)) {
            // Adding new place
            binding.saveButton.setVisibility(android.view.View.VISIBLE);
            binding.deleteButton.setVisibility(android.view.View.GONE);
            binding.saveButton.setEnabled(false);
            binding.placeText.setText("");
            selectedPlace = null;
        } else {
            // Viewing old place
            selectedPlace = (Place) intent.getSerializableExtra("place");
            binding.saveButton.setVisibility(android.view.View.GONE);
            binding.deleteButton.setVisibility(android.view.View.VISIBLE);
            if (selectedPlace != null) {
                binding.placeText.setText(selectedPlace.name);
            }
        }
    }

    private void setupButtonClickListeners() {
        binding.saveButton.setOnClickListener(view -> {
            if (selectedLatitude != null && selectedLongitude != null) {
                Place place = new Place(binding.placeText.getText().toString(), selectedLatitude, selectedLongitude);
                mDisposable.add(placeDao.insert(place)
                        .subscribeOn(Schedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe(this::handleSaveOrDeleteResponse));
            }
        });

        binding.deleteButton.setOnClickListener(view -> {
            if (selectedPlace != null) {
                mDisposable.add(placeDao.delete(selectedPlace)
                        .subscribeOn(Schedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe(this::handleSaveOrDeleteResponse));
            }
        });
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        mMap.setOnMapLongClickListener(this);

        if (selectedPlace != null) {
            // Show existing place
            LatLng latLng = new LatLng(selectedPlace.latitude, selectedPlace.longitude);
            mMap.addMarker(new MarkerOptions().position(latLng).title(selectedPlace.name));
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng, 15));
        } else {
            // New place - user location
            locationManager = (LocationManager) this.getSystemService(Context.LOCATION_SERVICE);
            locationListener = location -> {};

            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.ACCESS_FINE_LOCATION)) {
                    Snackbar.make(binding.getRoot(), "Permission needed for maps", Snackbar.LENGTH_INDEFINITE)
                            .setAction("Give Permission", v -> permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION))
                            .show();
                } else {
                    permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
                }
            } else {
                locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0, 0, locationListener);
                Location lastLocation = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
                if (lastLocation != null) {
                    LatLng lastUserLocation = new LatLng(lastLocation.getLatitude(), lastLocation.getLongitude());
                    mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(lastUserLocation, 15));
                }
                mMap.setMyLocationEnabled(true);
            }
        }
    }

    @Override
    public void onMapLongClick(@NonNull LatLng latLng) {
        if (selectedPlace == null) {
            mMap.clear();
            mMap.addMarker(new MarkerOptions().position(latLng));
            selectedLatitude = latLng.latitude;
            selectedLongitude = latLng.longitude;
            binding.saveButton.setEnabled(true);
        }
    }

    private void registerLauncher() {
        permissionLauncher = registerForActivityResult(new ActivityResultContracts.RequestPermission(), result -> {
            if (result) {
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                    locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0, 0, locationListener);
                    Location lastLocation = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
                    if (lastLocation != null) {
                        LatLng lastUserLocation = new LatLng(lastLocation.getLatitude(), lastLocation.getLongitude());
                        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(lastUserLocation, 15));
                    }
                    mMap.setMyLocationEnabled(true);
                }
            } else {
                Toast.makeText(MapsActivity.this, "Permission needed!", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void handleSaveOrDeleteResponse() {
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        mDisposable.clear();
    }
}
