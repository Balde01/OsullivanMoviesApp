package com.example.osullivanmoviesapp.View;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.example.osullivanmoviesapp.R;
import com.example.osullivanmoviesapp.Util.ProfileHeader;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

public class ContactActivity extends AppCompatActivity implements OnMapReadyCallback {

    private static final double LATITUDE = 46.8103;
    private static final double LONGITUDE = -71.21976;

    private TextView tvDeveloperAddress;

    private String phoneNumber;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact);

        ProfileHeader.bind(this);

        phoneNumber = getString(R.string.contact_phone_number);

        tvDeveloperAddress = findViewById(R.id.tvDeveloperAddress);

        initialiserEvenements();
        initialiserMap();
    }

    private void initialiserEvenements() {

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        findViewById(R.id.btnCall).setOnClickListener(v -> appeler());

        findViewById(R.id.btnMessage).setOnClickListener(v -> envoyerMessage());

        findViewById(R.id.btnOpenMap).setOnClickListener(v -> ouvrirMaps());
    }

    private void initialiserMap() {

        SupportMapFragment mapFragment =
                (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.contactMap);

        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {

        LatLng position = new LatLng(LATITUDE, LONGITUDE);

        googleMap.addMarker(
                new MarkerOptions()
                        .position(position)
                        .title(getString(R.string.contact_dev_name))
                        .snippet(getString(R.string.contact_location_address)));

        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(position, 17f));

        googleMap.getUiSettings().setZoomControlsEnabled(true);

        googleMap.getUiSettings().setScrollGesturesEnabled(false);

        googleMap.getUiSettings().setRotateGesturesEnabled(false);

        googleMap.getUiSettings().setTiltGesturesEnabled(false);
    }

    private void appeler() {

        if (!numeroDisponible()) {
            return;
        }

        Intent intent = new Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", phoneNumber, null));

        ouvrirApplication(intent);
    }

    private void envoyerMessage() {

        if (!numeroDisponible()) {
            return;
        }

        Intent intent = new Intent(Intent.ACTION_SENDTO, Uri.fromParts("smsto", phoneNumber, null));

        intent.putExtra("sms_body", getString(R.string.contact_sms_body));

        ouvrirApplication(intent);
    }

    private boolean numeroDisponible() {

        if (phoneNumber.trim().isEmpty()) {

            Toast.makeText(this, R.string.contact_no_phone, Toast.LENGTH_SHORT).show();

            return false;
        }

        return true;
    }

    private void ouvrirMaps() {

        String coordinates = LATITUDE + "," + LONGITUDE;

        Uri uri =
                Uri.parse(
                        "https://www.google.com/maps/search/?api=1&query="
                                + Uri.encode(coordinates));

        Intent intent = new Intent(Intent.ACTION_VIEW, uri);

        ouvrirApplication(intent);
    }

    private void ouvrirApplication(Intent intent) {

        try {

            startActivity(intent);

        } catch (ActivityNotFoundException e) {

            Toast.makeText(this, R.string.contact_no_application, Toast.LENGTH_SHORT).show();
        }
    }
}
