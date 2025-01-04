package com.community.helmef.ui.home

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.Notification
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.location.Location
import android.location.LocationManager
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.view.animation.LinearInterpolator
import android.widget.TextView

import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.content.res.AppCompatResources
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.lifecycleScope
import com.mapbox.api.directions.v5.DirectionsCriteria
import com.mapbox.api.directions.v5.MapboxDirections
import com.mapbox.api.directions.v5.models.DirectionsResponse
import com.google.firebase.crashlytics.buildtools.reloc.org.apache.commons.io.output.ByteArrayOutputStream


import com.mapbox.geojson.utils.PolylineUtils
import com.mapbox.geojson.Point


import com.mapbox.android.core.permissions.PermissionsListener
import com.mapbox.android.core.permissions.PermissionsManager

import com.mapbox.maps.CameraOptions
import com.mapbox.maps.CoordinateBounds
import com.mapbox.maps.EdgeInsets
import com.mapbox.maps.ImageHolder
import com.mapbox.maps.MapView
import com.mapbox.maps.MapboxExperimental
import com.mapbox.maps.extension.style.expressions.dsl.generated.interpolate
import com.mapbox.maps.extension.style.layers.properties.generated.Anchor
import com.mapbox.maps.extension.style.layers.properties.generated.ProjectionName
import com.mapbox.maps.extension.style.light.generated.flatLight
import com.mapbox.maps.extension.style.light.setLight
import com.mapbox.maps.extension.style.projection.generated.getProjection
import com.mapbox.maps.extension.style.projection.generated.projection
import com.mapbox.maps.extension.style.projection.generated.setProjection
import com.mapbox.maps.plugin.LocationPuck2D
import com.mapbox.maps.plugin.LocationPuck3D
import com.mapbox.maps.plugin.PuckBearing
import com.mapbox.maps.Style
import com.mapbox.maps.plugin.animation.MapAnimationOptions
import com.mapbox.maps.plugin.animation.easeTo
import com.mapbox.maps.plugin.annotation.annotations
import com.mapbox.maps.plugin.annotation.generated.PointAnnotationOptions
import com.mapbox.maps.plugin.annotation.generated.PolylineAnnotationOptions
import com.mapbox.maps.plugin.annotation.generated.createPointAnnotationManager
import com.mapbox.maps.plugin.annotation.generated.createPolylineAnnotationManager
import com.mapbox.maps.plugin.gestures.gestures
import com.mapbox.maps.plugin.locationcomponent.DefaultLocationProvider
import com.mapbox.maps.plugin.locationcomponent.LocationProvider
import com.mapbox.maps.plugin.locationcomponent.OnIndicatorBearingChangedListener
import com.mapbox.maps.plugin.locationcomponent.OnIndicatorPositionChangedListener
import com.mapbox.maps.plugin.locationcomponent.createDefault2DPuck
import com.mapbox.maps.plugin.locationcomponent.location
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.lang.ref.WeakReference
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

import androidx.core.app.ActivityCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.community.helmef.BoutiqueAdapter
import com.community.helmef.IAActivity
import com.community.helmef.R
import com.community.helmef.databinding.ActivityLocationComponentBinding
import com.community.helmef.databinding.FragmentHomeBinding
import com.google.firebase.firestore.FirebaseFirestore
import com.mapbox.android.gestures.MoveGestureDetector
import com.mapbox.maps.plugin.annotation.generated.PointAnnotationManager
import com.mapbox.maps.plugin.annotation.generated.PolylineAnnotationManager
import com.mapbox.maps.plugin.gestures.OnMoveListener
import kotlin.random.Random
import com.mapbox.maps.plugin.gestures.GesturesPlugin
import com.mapbox.maps.plugin.locationcomponent.location
import com.mapbox.maps.plugin.gestures.gestures

data class Boutique(
    val nomBoutique: String,
    val categorie: String,
    val articles: String,
    val latitude: String,
    val longitude: String,
    var distance: Float = 0f // Distance par rapport à la position actuelle de l'utilisateur
)

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private var mapView: MapView? = null

    private lateinit var locationPermissionHelper: LocationPermissionHelper
    private var pointAnnotationManager: PointAnnotationManager? = null
    private var lineAnnotationManager: PolylineAnnotationManager? = null

    // Destination coordinates (example)

    private lateinit  var destinationPoint :Point
    private lateinit var userLocation : Point

    // Camera animation states
    private var currentCameraPhase = CameraPhase.FOLLOWING_USER
    private enum class CameraPhase {
        FOLLOWING_USER,
        SHOWING_PATH,
        SHOWING_DESTINATION,
        RETURNING_TO_USER
    }

    private val boutiqueList = mutableListOf<Boutique>()
    private val filteredList = mutableListOf<Boutique>()
    private lateinit var adapter: BoutiqueAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        val root: View = binding.root

        binding.idCardviewrecyclerSearchResults.visibility = View.GONE

        // Setup location permission helper
        locationPermissionHelper = LocationPermissionHelper(WeakReference(requireActivity()))

        // Check and request location permissions
        locationPermissionHelper.checkPermissions {

            // Initialiser la localisation de l'utilisateur
            getUserLocation { location ->
                userLocation = Point.fromLngLat(location.longitude, location.latitude)
                destinationPoint = userLocation

                Log.d("HomeFragment", "User location initialized: $userLocation")

                setupLocationComponent()
            }
        }

        setupRecyclerView()
        fetchBoutiquesFromFirestore()

        // Initialize MapView
        mapView = binding.root.findViewById(R.id.mapView)

        // Load map style
        mapView?.getMapboxMap()?.loadStyleUri(
            Style.MAPBOX_STREETS
        )

        // Lorsqu'on clique ou focus sur la barre de recherche
        binding.searchBarHome.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                binding.idCardviewrecyclerSearchResults.visibility = View.VISIBLE
            } else if (binding.searchBarHome.text.isEmpty()) {
                binding.idCardviewrecyclerSearchResults.visibility = View.GONE
            }
        }

        // Gérer la suppression du texte via boutonDeleteSearch
        binding.boutonDeleteSearch.setOnClickListener {
            binding.searchBarHome.text.clear()
            binding.searchBarHome.clearFocus()
            binding.idCardviewrecyclerSearchResults.visibility = View.GONE
        }

        // TextWatcher pour surveiller les changements dans la barre de recherche
        binding.searchBarHome.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s.toString().lowercase()
                filteredList.clear()
                if (query.isNotEmpty()) {
                    filteredList.addAll(
                        boutiqueList.filter { boutique ->
                            boutique.articles.lowercase().contains(query)
                        }
                    )
                    binding.idCardviewrecyclerSearchResults.visibility = View.VISIBLE
                } else {
                    binding.idCardviewrecyclerSearchResults.visibility = View.GONE
                }
                adapter.notifyDataSetChanged()
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        // Navigation vers l'activité de l'IA
        binding.sectionIA.setOnClickListener {
            val intent = Intent(requireContext(), IAActivity::class.java)
            startActivity(intent)
        }



        return root
    }



    //Click sur un element du recyclerView gerer ici

    private fun setupRecyclerView() {
        adapter = BoutiqueAdapter(filteredList) { boutiqueLat, boutiqueLng, nomBoutique, distance ->
            // Vérifier que la localisation de l'utilisateur est disponible
            if (::userLocation.isInitialized) {
                val userPoint = userLocation
                val boutiquePoint = Point.fromLngLat(boutiqueLng, boutiqueLat)
                var contenuRecherche = "$boutiqueLat + $boutiqueLng"

                // Effacer les anciennes annotations avant d'en ajouter de nouvelles
                clearMapAnnotations()

                // Dessiner la route
                addAnnotationToMap(lon = boutiqueLng,
                        lat = boutiqueLat,
                        drawableResId = R.drawable.red_marker,
                        labelText = nomBoutique
                )

                   startPathOverview()
                    destinationPoint = boutiquePoint
                    drawRoute(userPoint, boutiquePoint, generateRandomColor())
                    //handleLocationUpdate(userLocation, destinationPoint)
                binding.searchBarHome.setText(contenuRecherche)

                // Masquer le RecyclerView après le clic
                binding.idCardviewrecyclerSearchResults.visibility = View.GONE
            } else {
                // Gérer le cas où la localisation de l'utilisateur n'est pas encore initialisée
                Toast.makeText(requireContext(), "Position actuelle introuvable.", Toast.LENGTH_SHORT).show()
            }
        }

        binding.recyclerViewSearchResults.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerViewSearchResults.adapter = adapter
    }

    private fun generateRandomColor(): String {
        val random = Random.Default
        val red = random.nextInt(0, 256)
        val green = random.nextInt(0, 256)
        val blue = random.nextInt(0, 256)
        return String.format("#%02X%02X%02X", red, green, blue)
    }

    private fun showToast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }


    private fun fetchBoutiquesFromFirestore() {
        val firestore = FirebaseFirestore.getInstance()
        firestore.collection("Boutiques").get()
            .addOnSuccessListener { documents ->
                for (document in documents) {
                    val nomBoutique = document.getString("nomBoutique") ?: ""
                    val latitude = document.getDouble("latitude")?.toString() ?: ""
                    val longitude = document.getDouble("longitude")?.toString() ?: ""
                    val nomCategorie = document.getString("nomCategorie") ?: ""
                    val listArticles = document.get("listArticles") as? List<Map<String, Any>> ?: emptyList()
                    val articleNames = listArticles.map { it["nomProduit"] as? String ?: "" }
                    val articleNamesString = articleNames.joinToString(", ")

                    val boutique = Boutique(
                        nomBoutique = nomBoutique,
                        categorie = nomCategorie,
                        articles = articleNamesString,
                        latitude = latitude,
                        longitude = longitude
                    )
                    boutiqueList.add(boutique)
                }

                // Calculer les distances et trier la liste
                calculateDistancesAndSortWithUserLocation()
            }
            .addOnFailureListener { exception ->
                Log.e("HomeFragment", "Erreur lors de la récupération des boutiques", exception)
            }
    }

    private fun calculateDistancesAndSortWithUserLocation() {
        getUserLocation { userLocation ->
            boutiqueList.forEach { boutique ->
                val boutiqueLocation = Location("boutiqueLocation").apply {
                    latitude = boutique.latitude.toDoubleOrNull() ?: 0.0
                    longitude = boutique.longitude.toDoubleOrNull() ?: 0.0
                }
                boutique.distance = userLocation.distanceTo(boutiqueLocation) // Distance en mètres
            }

            // Trier la liste par distance croissante
            boutiqueList.sortBy { it.distance }
            filteredList.clear()
            filteredList.addAll(boutiqueList)
            adapter.notifyDataSetChanged()
        }
    }


    @SuppressLint("MissingPermission")
    private fun getUserLocation(onLocationReceived: (Location) -> Unit) {
        val locationManager = requireContext().getSystemService(LocationManager::class.java)
        if (ActivityCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            // Demander les permissions si elles ne sont pas accordées
            requestPermissions(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION),
                LOCATION_PERMISSION_REQUEST_CODE
            )
            return
        }

        val location = locationManager?.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            ?: locationManager?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)

        if (location != null) {
            onLocationReceived(location)
        } else {
            // Gérer le cas où aucune localisation n'est disponible
            showToast("Impossible d'obtenir la position de l'utilisateur")
            Log.e("HomeFragment", "Impossible d'obtenir la localisation actuelle")
        }
    }


    companion object {
            private const val LOCATION_PERMISSION_REQUEST_CODE = 1001
            private const val MIN_DISPLACEMENT_METERS = 5       // Une personne qui marche peut facilement se déplacer de 5m
            private const val MAX_DISPLACEMENT_METERS = 30     // Un déplacement soudain de plus de 30m est suspect
            private const val MIN_UPDATE_INTERVAL_MS = 5000L   // Mise à jour toutes les 5 secondes (économise la batterie)
            private const val SUDDEN_MOVEMENT_THRESHOLD_MS = 3000L // Fenêtre de 3 secondes pour détecter les mouvements suspects
    }

    private var lastUpdateTime = 0L
    private var lastPosition: Point ? = null
    private var lastValidPosition: Point? = null // Keep track of last valid position

    /*private fun setupLocationComponent() {
        mapView?.mapboxMap?.loadStyle(Style.STANDARD) { _ ->
            val locationComponentPlugin = mapView?.location
            locationComponentPlugin?.enabled = true

            locationComponentPlugin?.locationPuck = LocationPuck2D(
                //topImage = ImageHolder.from(R.drawable.mapbox_user_icon),
                bearingImage = ImageHolder.from(R.drawable.mapbox_user_bearing_icon),
                shadowImage = ImageHolder.from(R.drawable.mapbox_user_shadow_icon)
            )

            locationComponentPlugin?.addOnIndicatorPositionChangedListener { point ->
                val currentTime = System.currentTimeMillis()

                handleLocationUpdate(point , destinationPoint)

                // Check minimum update interval
                if (currentTime - lastUpdateTime < MIN_UPDATE_INTERVAL_MS) {
                    return@addOnIndicatorPositionChangedListener
                }

                if (lastPosition != null) {
                    val distance = calculateDistance(lastPosition!!, point)
                    val timeDelta = currentTime - lastUpdateTime

                    // Ignore sudden large movements within short time window
                    if (distance > MAX_DISPLACEMENT_METERS && timeDelta < SUDDEN_MOVEMENT_THRESHOLD_MS) {
                        Log.d("Location", "Ignored sudden movement of $distance meters in $timeDelta ms")
                        return@addOnIndicatorPositionChangedListener
                    }

                    // Ignore small movements
                    if (distance < MIN_DISPLACEMENT_METERS) {
                        return@addOnIndicatorPositionChangedListener
                    }

                    // Movement seems valid, update last valid position
                    lastValidPosition = point
                } else {
                    // First position is considered valid
                    lastValidPosition = point
                    userLocation=point
                }

                // Update tracking variables
                lastPosition = point
                lastUpdateTime = currentTime

                if (currentCameraPhase == CameraPhase.FOLLOWING_USER) {
                    followUser(lastValidPosition ?: point)
                }

                handleLocationUpdate(lastValidPosition ?: point)
                mapView?.mapboxMap?.easeTo(
                    CameraOptions.Builder()
                        .center(lastValidPosition ?: point)
                        .zoom(20.0)
                        .build()
                )
            }
        }
    }*/

        private var isFollowingUser = true
        private var lastBearing: Double? = null

        private fun setupLocationComponent() {
            mapView?.getMapboxMap()?.loadStyle(Style.STANDARD) { style ->
                val locationComponentPlugin = mapView?.location
                locationComponentPlugin?.enabled = true

                // Set up the location puck with bearing
                locationComponentPlugin?.locationPuck = LocationPuck2D(
                    bearingImage = ImageHolder.from(R.drawable.mapbox_user_bearing_icon),
                    shadowImage = ImageHolder.from(R.drawable.mapbox_user_shadow_icon)
                )

                // Handle position updates
                locationComponentPlugin?.addOnIndicatorPositionChangedListener { point ->
                    userLocation=point
                    followUser(point)
                    handleLocationUpdate(point, destinationPoint)

                    if (isFollowingUser && currentCameraPhase == CameraPhase.FOLLOWING_USER) {
                        followUserWithBearing(point)
                    }
                }

                // Handle bearing updates
                locationComponentPlugin?.addOnIndicatorBearingChangedListener { bearing ->
                    lastBearing = bearing
                    if (isFollowingUser && currentCameraPhase == CameraPhase.FOLLOWING_USER) {
                            followUserWithBearing(Point.fromLngLat(userLocation.longitude(), userLocation.latitude()), bearing)
                    }
                }

                // Enable user interaction to toggle following
                mapView?.gestures?.addOnMoveListener(object : OnMoveListener {
                    override fun onMove(detector: MoveGestureDetector): Boolean {
                        if (isFollowingUser) {
                            isFollowingUser = false
                        }
                        return false
                    }

                    override fun onMoveBegin(detector: MoveGestureDetector) {}
                    override fun onMoveEnd(detector: MoveGestureDetector) {}
                })
            }
        }

        private fun followUserWithBearing(point: Point, bearing: Double? = lastBearing) {
            val cameraBuilder = CameraOptions.Builder()
                .center(point)
                .zoom(18.0)

            // Apply bearing if available
            bearing?.let {
                cameraBuilder.bearing(it)
            }

            mapView?.getMapboxMap()?.easeTo(
                cameraBuilder.build(),
                MapAnimationOptions.mapAnimationOptions {
                    duration(300)  // Shorter duration for smoother tracking
                }
            )
        }

//..........................................................................................................


    private fun startPathOverview() {
        lifecycleScope.launch {
            userLocation.let { userPoint ->
                // Phase 1: Zoom out to show both points
                currentCameraPhase = CameraPhase.SHOWING_PATH
                showEntirePath(userPoint, destinationPoint)
                delay(5000) // Show entire path for 7 seconds

                // Phase 2: Move to destination
                currentCameraPhase = CameraPhase.SHOWING_DESTINATION
                animateToDestination(destinationPoint)
                delay(5000) // Animate road for 5 seconds

                // Phase 3: Return to user
                currentCameraPhase = CameraPhase.FOLLOWING_USER
                animateToUser(userPoint)
                delay(5000) // Show destination for 5 seconds

                //Phase 4: Zoom to user
                zoomToUser(userPoint)
            }
        }
    }

    private fun followUser(point: Point) {
        mapView?.mapboxMap?.easeTo(
            CameraOptions.Builder()
                .center(point)
                .zoom(16.0)
                .build(),
            MapAnimationOptions.mapAnimationOptions {
                duration(500)
            }
        )
    }


    private fun showEntirePath(userPoint: Point, destinationPoint: Point) {
        // Create a CoordinateBounds object
        val bounds = CoordinateBounds(userPoint, destinationPoint)

        mapView?.mapboxMap?.easeTo(
            CameraOptions.Builder()
                .center(bounds.center())
                .zoom(17.0)
                .padding(EdgeInsets(50.0, 50.0, 50.0, 50.0))
                .build(),
            MapAnimationOptions.mapAnimationOptions {
                duration(5000)
            }
        )
    }


    private fun animateToDestination(point: Point) {
        mapView?.mapboxMap?.easeTo(
            CameraOptions.Builder()
                .center(point)
                .zoom(16.0)
                .build(),
            MapAnimationOptions.mapAnimationOptions {
                duration(5000)
            }
        )
    }

    private fun animateToUser(point: Point) {
        mapView?.mapboxMap?.easeTo(
            CameraOptions.Builder()
                .center(point)
                .zoom(16.0)
                .build(),
            MapAnimationOptions.mapAnimationOptions {
                duration(5000)
            }
        )
    }

    private fun zoomToUser(point: Point)
    {
        mapView?.mapboxMap?.easeTo(
            CameraOptions.Builder()
                .center(point)
                .zoom(18.0)
                .build(),
            MapAnimationOptions.mapAnimationOptions {
                duration(5000)
            }
        )
    }


    private fun loadDrawableFromResources(resourceId: Int): ByteArray {
        val drawable = AppCompatResources.getDrawable(requireContext(), resourceId)
        val bitmap = drawable?.toBitmap()
        val stream = ByteArrayOutputStream()
        bitmap?.compress(Bitmap.CompressFormat.PNG, 100, stream)
        return stream.toByteArray()
    }

    @SuppressLint("Lifecycle")
    override fun onDestroy() {
        super.onDestroy()
        clearMapAnnotations()
        lineAnnotationManager = null
        pointAnnotationManager = null
        mapView?.onDestroy()
    }




    //++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
    private fun drawRoute(userPoint: Point, destinationPoint: Point, lineColor: String) {
        MapboxDirections.builder()
            .baseUrl("https://api.mapbox.com")
            .accessToken(getString(R.string.mapbox_access_token))
            .origin(userPoint)          // Set starting point
            .destination(destinationPoint)  // Set end point
            .profile(DirectionsCriteria.PROFILE_DRIVING)
            .geometries(DirectionsCriteria.GEOMETRY_POLYLINE6)
            .steps(true)
            .build()
            .enqueueCall(object : Callback<DirectionsResponse> {
                override fun onResponse(
                    call: Call<DirectionsResponse>,
                    response: Response<DirectionsResponse>
                ) {
                    if (response.body() != null) {
                        val routes = response.body()!!.routes()
                        if (routes.isNotEmpty()) {
                            val route = routes.first()
                            route.geometry()?.let { drawLine(it, lineColor) }

                            val distanceInMeters = route.distance() ?: 0.0
                            val distanceInKm = distanceInMeters / 1000
                             // Consider using a non-Activity context for Toast
                            context?.let { ctx ->
                                Toast.makeText(
                                    ctx,
                                    "Route distance: %.2f km".format(distanceInKm),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }
                }

                override fun onFailure(call: Call<DirectionsResponse>, t: Throwable) {
                      context?.let { ctx ->
                        Toast.makeText(
                            ctx,
                            "Error fetching route: ${t.message}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                }
            })
    }

    private fun clearRoute()
    {
        // Effacer toutes les annotations de ligne
        lineAnnotationManager?.deleteAll()
    }

    private fun drawLine(routeGeometry: String, lineColor:String) {
        // Create a LineManager if it doesn't exist

        if (lineAnnotationManager == null)
        {
            lineAnnotationManager = mapView?.annotations?.createPolylineAnnotationManager()!!
        }

        // Decode the polyline
        val coordinates = PolylineUtils.decode(routeGeometry, 6)
            .map { Point.fromLngLat(it.longitude(), it.latitude()) }

        // Create the polyline options
        val polylineAnnotationOptions = PolylineAnnotationOptions()
            .withPoints(coordinates)  // Use withPoints instead of withLineString
            .withLineColor(lineColor)
            .withLineWidth(5.0)

        // Add the polyline to the map
        lineAnnotationManager?.create(polylineAnnotationOptions)
    }
//++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++


    //..........................................................................................................
    private fun handleLocationUpdate(point: Point, destinationPoint: Point) {
        val latitude = point.latitude()
        val longitude = point.longitude()
        userLocation = Point.fromLngLat(longitude, latitude)

        val distanceToDestination = calculateDistance(latitude, longitude, destinationPoint.latitude(), destinationPoint.longitude())

        // Get reference to view earlier and handle null case
        view?.let { safeView ->
            val distanceTextView = safeView.findViewById<TextView>(R.id.distanceTextView)
            val formattedDistance = String.format("%.2f", distanceToDestination * 1000)
            distanceTextView.text = "Distance: ${formattedDistance} m"
        }
    }

    // Haversine formula to calculate distance between two points
    private fun calculateDistance(
        point1: Point,
        point2: Point
    ): Double
    {
        return calculateDistance(
            point1.latitude(), point1.longitude(),
            point2.latitude(), point2.longitude()
        )
    }

    private fun calculateDistance(
        lat1: Double, lon1: Double,
        lat2: Double, lon2: Double
    ): Double {
        val earthRadius = 6371.0 // kilometers

        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))

        return earthRadius * c
    }

    private fun clearMapAnnotations() {
        clearRoute()     // Efface les routes
        clearMarkers()   // Efface les marqueurs
    }

    private fun clearMarkers() {
        // Effacer tous les marqueurs
        pointAnnotationManager?.deleteAll()
    }

    // Method to add destination marker (same as before)
    private fun addAnnotationToMap(lon: Double, lat: Double, drawableResId: Int, labelText: String) {
        val bitmap = BitmapFactory.decodeResource(resources, drawableResId)

        mapView?.annotations?.let { annotationApi ->

            // Create point annotation manager
            if(pointAnnotationManager == null) {
                pointAnnotationManager = annotationApi.createPointAnnotationManager()
            }
            // Configure the point annotation options
            val pointAnnotationOptions = PointAnnotationOptions()
                .withPoint(Point.fromLngLat(lon, lat))
                .withIconImage(bitmap)
                .withIconSize(1.0) // Adjust size as needed
                .withTextField(labelText) // Add the text
                .withTextOffset(listOf(1.0, 1.0)) // Offset text from the marker (adjust as needed)
                .withTextColor("#000000") // Black text
                .withTextHaloColor("#FFFFFF") // White halo around text
                .withTextHaloWidth(1.0) // Halo width
                //.withTextAnchor("right") // Text positioned to the left of the point
                .withTextSize(12.0) // Text size

            // Create the annotation
            pointAnnotationManager!!.create(pointAnnotationOptions)
        }
    }

    // Permission handling methods (same as before)
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        locationPermissionHelper.onRequestPermissionsResult(requestCode, permissions, grantResults)
    }



    private fun bitmapFromDrawableRes(context: Context, @DrawableRes resourceId: Int) =
        convertDrawableToBitmap(AppCompatResources.getDrawable(context, resourceId))

    private fun convertDrawableToBitmap(sourceDrawable: Drawable?): Bitmap? {
        if (sourceDrawable == null) {
            return null
        }
        return if (sourceDrawable is BitmapDrawable) {
            sourceDrawable.bitmap
        } else {
            // copying drawable object to not manipulate on the same reference
            val constantState = sourceDrawable.constantState ?: return null
            val drawable = constantState.newDrawable().mutate()
            val bitmap: Bitmap = Bitmap.createBitmap(
                drawable.intrinsicWidth, drawable.intrinsicHeight,
                Bitmap.Config.ARGB_8888
            )
            val canvas = Canvas(bitmap)
            drawable.setBounds(0, 0, canvas.width, canvas.height)
            drawable.draw(canvas)
            bitmap
        }
    }
}



class LocationPermissionHelper(private val activity: WeakReference<Activity>) :
    PermissionsListener {
    private lateinit var permissionsManager: PermissionsManager

    fun checkPermissions(onPermissionGranted: () -> Unit) {
        if (PermissionsManager.areLocationPermissionsGranted(activity.get() ?: return)) {
            onPermissionGranted()
        } else {
            permissionsManager = PermissionsManager(this)
            permissionsManager.requestLocationPermissions(activity.get() ?: return)
        }
    }

    override fun onExplanationNeeded(permissionsToExplain: List<String>) {
        activity.get()?.let {
            Toast.makeText(it, "Location permission needed to show your position", Toast.LENGTH_LONG).show()
        }
    }

    override fun onPermissionResult(granted: Boolean) {
        if (granted) {
            // Permissions granted, you can now access location
        } else {
            activity.get()?.let {
                Toast.makeText(it, "Location permissions not granted", Toast.LENGTH_LONG).show()
            }
        }
    }

    fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        permissionsManager.onRequestPermissionsResult(requestCode, permissions, grantResults)
    }
}



@OptIn(MapboxExperimental::class)
class LocationComponentActivity : AppCompatActivity(){
    private lateinit var binding: ActivityLocationComponentBinding

    private lateinit var locationProvider: LocationProvider

    private var lastStyleUri = Style.DARK
    private lateinit var locationPermissionHelper: LocationPermissionHelper

    private val onIndicatorPositionChangedListener = OnIndicatorPositionChangedListener {
        // Jump to the current indicator position
        binding.mapView.mapboxMap.easeTo(CameraOptions.Builder().center(it).build())
        // Set the gestures plugin's focal point to the current indicator location.
        binding.mapView.gestures.focalPoint = binding.mapView.mapboxMap.pixelForCoordinate(it)
    }

    private val onIndicatorBearingChangedListener = OnIndicatorBearingChangedListener { bearing ->
        binding.mapView.mapboxMap.setCamera(
            CameraOptions.Builder()
                .bearing(bearing)
                .build()
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLocationComponentBinding.inflate(layoutInflater)
        setContentView(binding.root)
        locationProvider = DefaultLocationProvider(this@LocationComponentActivity)
        locationPermissionHelper = LocationPermissionHelper(WeakReference(this))
        locationPermissionHelper.checkPermissions {
            binding.mapView.apply {
                mapboxMap.loadStyle(Style.STANDARD) {
                    it.setLight(
                        flatLight {
                            anchor(Anchor.MAP)
                            color(Color.YELLOW)
                            position(
                                radialCoordinate = 10.0,
                                azimuthalAngle = 40.0,
                                polarAngle = 50.0
                            )
                        }
                    )
                    // Disable scroll gesture, since we are updating the camera position based on the indicator location.
                    gestures.scrollEnabled = false
                    gestures.addOnMapClickListener { point ->
                        location
                            .isLocatedAt(point) { isPuckLocatedAtPoint ->
                                if (isPuckLocatedAtPoint) {
                                    Toast.makeText(context, "Clicked on location puck", Toast.LENGTH_SHORT).show()
                                }
                            }
                        true
                    }
                    gestures.addOnMapLongClickListener { point ->
                        location.isLocatedAt(point) { isPuckLocatedAtPoint ->
                            if (isPuckLocatedAtPoint) {
                                Toast.makeText(context, "Long-clicked on location puck", Toast.LENGTH_SHORT)
                                    .show()
                            }
                        }
                        true
                    }
                    binding.mapView.location.apply {
                        locationProvider = DefaultLocationProvider(this@LocationComponentActivity)
                        puckBearingEnabled = true  // Enable bearing for the location puck
                    }
                    (locationProvider as DefaultLocationProvider).addOnCompassCalibrationListener {
                        Toast.makeText(context, "Compass needs to be calibrated", Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_location_component, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.action_customise_location_puck_change -> {
                toggleCustomisedPuck()
            }
            R.id.action_map_style_change -> {
                toggleMapStyle()
            }
            R.id.action_map_projection_change -> {
                toggleMapProjection()
            }
            R.id.action_component_disable -> {
                binding.mapView.location.enabled = false
            }
            R.id.action_component_enabled -> {
                binding.mapView.location.enabled = true
            }
            R.id.action_show_bearing -> {
                updateBearing(true)
            }
            R.id.action_hide_bearing -> {
                updateBearing(false)
            }
            R.id.heading -> {
                setPuckBearing(PuckBearing.HEADING, item)
            }
            R.id.course -> {
                setPuckBearing(PuckBearing.COURSE, item)
            }
            R.id.location_no_animation -> {
                setLocationAnimationDuration(0, item)
            }
            R.id.location_1s_animation -> {
                setLocationAnimationDuration(1000, item)
            }
            R.id.location_300ms_animation -> {
                setLocationAnimationDuration(300, item)
            }
            R.id.action_accuracy_enabled -> {
                toggleAccuracyRing(true, item)
            }
            R.id.action_accuracy_disable -> {
                toggleAccuracyRing(false, item)
            }
            R.id.toggle_opacity -> {
                togglePuckOpacity()
            }
            R.id.move_to_bottom_slot -> {
                updateSlot("bottom")
            }
            R.id.reset_slot -> {
                updateSlot(null)
            }
            else -> {
                return super.onOptionsItemSelected(item)
            }
        }
        return true
    }

    private fun updateBearing(showBearing: Boolean) {
        binding.mapView.location.puckBearingEnabled = showBearing
        val puck = binding.mapView.location.locationPuck
        if (puck is LocationPuck2D) {
            binding.mapView.location.locationPuck = createDefault2DPuck(withBearing = showBearing)
        }
    }

    private fun setPuckBearing(bearing: PuckBearing, item: MenuItem) {
        binding.mapView.location.puckBearing = bearing
        item.isChecked = true
    }

    private fun setLocationAnimationDuration(duration: Long, item: MenuItem) {
        (binding.mapView.location.getLocationProvider() as? DefaultLocationProvider)?.locationAnimatorOptions {
            this.duration = duration
        }
        item.isChecked = true
    }

    private fun toggleAccuracyRing(enabled: Boolean, item: MenuItem) {
        binding.mapView.location.showAccuracyRing = enabled
        item.isChecked = true
    }

    private fun togglePuckOpacity() {
        val location = binding.mapView.location
        location.locationPuck = location.locationPuck.run {
            when (this) {
                is LocationPuck3D -> copy(modelOpacity = if (modelOpacity == 1.0F) 0.5F else 1.0F)
                is LocationPuck2D -> copy(opacity = if (opacity == 1.0F) 0.5F else 1.0F)
                else -> this
            }
        }
    }

    private fun updateSlot(slot: String?) {
        binding.mapView.location.slot = slot
    }


    private fun toggleCustomisedPuck() {
        binding.mapView.location.let {
            when (it.locationPuck) {
                is LocationPuck3D -> it.locationPuck = LocationPuck2D(
                    //topImage = ImageHolder.from(com.mapbox.maps.plugin.locationcomponent.R.drawable.mapbox_user_icon),
                    bearingImage = ImageHolder.from(com.mapbox.maps.plugin.locationcomponent.R.drawable.mapbox_user_bearing_icon),
                    shadowImage = ImageHolder.from(R.drawable.mapbox_user_shadow_icon), // shadow effect
                    scaleExpression = interpolate {
                        linear()
                        zoom()
                        stop {
                            literal(0.0)
                            literal(0.6)
                        }
                        stop {
                            literal(20.0)
                            literal(1.0)
                        }
                    }.toJson()
                )
                is LocationPuck2D -> it.locationPuck = LocationPuck3D(
                    modelUri = "asset://sport car.glb",
                    modelScale = listOf(10f, 10f, 10f),
                    modelTranslation = listOf(0.1f, 0.1f, 0.1f),
                    modelRotation = listOf(0.0f, 0.0f, 180.0f),
                    modelCastShadows = false,
                    modelReceiveShadows = false,
                    modelEmissiveStrength = 1.1f
                )
            }
        }
    }

    private fun toggleMapStyle() {
        val styleUrl = if (lastStyleUri == Style.DARK) Style.LIGHT else Style.DARK
        binding.mapView.mapboxMap.loadStyle(styleUrl) {
            lastStyleUri = styleUrl
        }
    }

    private fun toggleMapProjection() {
        binding.mapView.mapboxMap.getStyle { style ->
            style.setProjection(
                projection(
                    when (style.getProjection()?.name) {
                        ProjectionName.MERCATOR -> ProjectionName.GLOBE
                        ProjectionName.GLOBE -> ProjectionName.MERCATOR
                        else -> ProjectionName.GLOBE
                    }
                )
            )
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        locationPermissionHelper.onRequestPermissionsResult(requestCode, permissions, grantResults)
    }

    override fun onStart() {
        super.onStart()
        binding.mapView.location.apply {
            addOnIndicatorPositionChangedListener(onIndicatorPositionChangedListener)
            addOnIndicatorBearingChangedListener(onIndicatorBearingChangedListener)
        }
    }

    override fun onStop() {
        super.onStop()
        binding.mapView.location.apply {
            removeOnIndicatorPositionChangedListener(onIndicatorPositionChangedListener)
            removeOnIndicatorBearingChangedListener(onIndicatorBearingChangedListener)
        }
    }
}
