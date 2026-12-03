package edu.temple.gpsdemo

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.MapView
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions

class MainActivity : AppCompatActivity() {

    var marker : Marker? = null

    val locationRequestLauncher = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()){

    }

    var map : GoogleMap? = null

    val mapView : MapView by lazy {
        findViewById(R.id.mapView)
    }

    val speedTextView : TextView by lazy {
        findViewById(R.id.speedTextView)
    }

    var previousLocation : Location? = null

    val locationManager: LocationManager by lazy {
        getSystemService(LocationManager::class.java)
    }

    val locationListener = LocationListener { currentLocation ->
        previousLocation?.run {
            val speed = (currentLocation.distanceTo(this)) / (currentLocation.time - this.time) / 1000f
            speedTextView.text = speed.toString()
        }
        previousLocation = currentLocation

        val latLng = LatLng(
            currentLocation.latitude,
            currentLocation.longitude
        )

        map?.animateCamera(CameraUpdateFactory.newLatLngZoom(
            latLng, 17f
        ))

        if (marker == null) {
            marker = map?.addMarker(
                MarkerOptions().title("Me").position(latLng)
            )
        } else {
            marker?.position = latLng
        }

    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        mapView.onCreate(savedInstanceState)
        mapView.getMapAsync { map = it }

        locationRequestLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    override fun onStart() {
        mapView.onStart()
        super.onStart()
    }

    override fun onResume() {
        mapView.onResume()

        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            locationManager.requestLocationUpdates(
                LocationManager.GPS_PROVIDER,
                1000,
                0f,
                locationListener
            )
        }

        super.onResume()
    }

    override fun onPause() {
        mapView.onPause()
        locationManager.removeUpdates(locationListener)
        super.onPause()
    }

    override fun onStop() {
        mapView.onStop()
        super.onStop()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        mapView.onSaveInstanceState(outState)
        super.onSaveInstanceState(outState)
    }

    override fun onDestroy() {
        mapView.onDestroy()
        super.onDestroy()
    }

    override fun onLowMemory() {
        mapView.onLowMemory()
        super.onLowMemory()
    }
}