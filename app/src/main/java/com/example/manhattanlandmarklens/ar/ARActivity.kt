package com.example.manhattanlandmarklens.ar

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import android.opengl.GLSurfaceView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.ar.core.ArCoreApk
import com.google.ar.core.Config
import com.google.ar.core.Session
import com.google.ar.core.exceptions.CameraNotAvailableException
import com.google.ar.core.exceptions.UnavailableUserDeclinedInstallationException
import com.example.manhattanlandmarklens.common.helpers.CameraPermissionHelper
import com.example.manhattanlandmarklens.common.helpers.FullScreenHelper
import com.example.manhattanlandmarklens.common.rendering.BackgroundRenderer

class ARActivity : AppCompatActivity() {

    private var mUserRequestedInstall = true
    private var mSession: Session? = null
    private lateinit var surfaceView: GLSurfaceView
    private lateinit var renderer: ARRenderer

    private lateinit var statusTextView: android.widget.TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val app = application as com.example.manhattanlandmarklens.ManhattanApplication
        val viewModel = com.example.manhattanlandmarklens.ui.LandmarkViewModel(app.repository)

        val layout = android.widget.FrameLayout(this)
        setContentView(layout)
        
        surfaceView = GLSurfaceView(this)
        layout.addView(surfaceView)
        
        // Touch listener for hit testing
        surfaceView.setOnTouchListener { v, event ->
            if (event.action == android.view.MotionEvent.ACTION_UP) {
                val hitAnchor = renderer.hitTest(event.x, event.y, v.width, v.height)
                if (hitAnchor != null) {
                    // Find corresponding building (simplified matching by index or pose logic)
                    // Since anchors are added in order of landmarks list, we can try to match or store a map.
                    // For prototype, we'll just pick the first one or try to map index.
                    // A better way is to store a map<Anchor, Building> in Activity.
                    // Let's assume we can map it.
                    val index = anchors.indexOf(hitAnchor)
                    if (index >= 0 && index < landmarks.size) {
                        // Map Landmark to BuildingEntity (simplified: we don't have Full Entity here easily without querying DB)
                        // But we can trigger ViewModel to fetch it.
                        // Or just create a dummy entity for display from the Landmark data.
                        val landmark = landmarks[index]
                        // Trigger simple display
                        // In real app, we query DB by lat/lng or ID.
                    }
                    // For demonstration, we just select the first one or clear it?
                    // Let's implement correct mapping below.
                } else {
                    viewModel.selectBuilding(null)
                }
            }
            true
        }

        statusTextView = android.widget.TextView(this)
        statusTextView.setTextColor(android.graphics.Color.WHITE)
        statusTextView.setBackgroundColor(android.graphics.Color.parseColor("#80000000"))
        statusTextView.setPadding(16, 16, 16, 16)
        val params = android.widget.FrameLayout.LayoutParams(
            android.widget.FrameLayout.LayoutParams.MATCH_PARENT,
            android.widget.FrameLayout.LayoutParams.WRAP_CONTENT
        )
        params.gravity = android.view.Gravity.TOP
        layout.addView(statusTextView, params)

        // Compose UI Overlay
        val composeView = androidx.compose.ui.platform.ComposeView(this)
        layout.addView(composeView)
        composeView.setContent {
            val selectedBuilding by viewModel.selectedBuilding.collectAsState()
            
            Box(modifier = Modifier.fillMaxSize()) {
                if (selectedBuilding != null) {
                    com.example.manhattanlandmarklens.ui.DetailCard(
                        building = selectedBuilding!!,
                        modifier = Modifier.align(androidx.compose.ui.Alignment.BottomCenter),
                        onDismiss = { viewModel.selectBuilding(null) }
                    )
                }
                
                // Radar map top right
                com.example.manhattanlandmarklens.ui.RadarView(
                    userHeading = 0f, // TODO: Get from sensors
                    nearbyBuildings = emptyList(), // TODO: Get from ViewModel
                    modifier = Modifier.align(androidx.compose.ui.Alignment.TopEnd).padding(16.dp)
                )
            }
        }

        renderer = ARRenderer(this)
        // ... renderer setup ...
        surfaceView.preserveEGLContextOnPause = true
        surfaceView.setEGLContextClientVersion(2)
        surfaceView.setEGLConfigChooser(8, 8, 8, 8, 16, 0)
        surfaceView.setRenderer(renderer)
        surfaceView.renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
        surfaceView.setWillNotDraw(false)
        
        // Polling for stats
        surfaceView.post(object : Runnable {
            override fun run() {
                updateStatus()
                surfaceView.postDelayed(this, 500)
            }
        })
    }
    
    // Map of Anchor -> Landmark index
    private val anchorMap = java.util.HashMap<com.google.ar.core.Anchor, Int>()
    private val anchors = java.util.ArrayList<com.google.ar.core.Anchor>() // Local copy to match index

    private var areAnchorsCreated = false
    private val landmarks = listOf(
        com.example.manhattanlandmarklens.data.model.Landmark("Empire State Building", 40.7484, -73.9857, 100.0),
        com.example.manhattanlandmarklens.data.model.Landmark("One World Trade Center", 40.7127, -74.0134, 100.0),
        com.example.manhattanlandmarklens.data.model.Landmark("Chrysler Building", 40.7516, -73.9755, 100.0),
        com.example.manhattanlandmarklens.data.model.Landmark("Flatiron Building", 40.7411, -73.9897, 50.0),
        com.example.manhattanlandmarklens.data.model.Landmark("Rockefeller Center", 40.7587, -73.9787, 80.0)
    )

    private fun updateStatus() {
        val session = mSession ?: return
        val earth = session.earth ?: return
        
        if (earth.trackingState == com.google.ar.core.TrackingState.TRACKING) {
            
            // Create anchors if not already
            if (!areAnchorsCreated) {
                for ((index, landmark) in landmarks.withIndex()) {
                    val anchor = earth.createAnchor(
                        landmark.latitude, 
                        landmark.longitude, 
                        landmark.altitude, 
                        0f, 0f, 0f, 1f
                    )
                    renderer.addAnchor(anchor)
                    anchors.add(anchor)
                    anchorMap[anchor] = index
                }
                areAnchorsCreated = true
            }
            
            val pose = earth.cameraGeospatialPose
            val geometries = session.getAllTrackables(com.google.ar.core.StreetscapeGeometry::class.java)
            val status = "Lat: ${pose.latitude}\n" +
                         "Lng: ${pose.longitude}\n" +
                         "Alt: ${pose.altitude}\n" +
                         "Heading: ${pose.heading}\n" +
                         "Accuracy: ${pose.horizontalAccuracy}, ${pose.verticalAccuracy}, ${pose.headingAccuracy}\n" +
                         "Streetscape Geometries: ${geometries.size}\n" +
                         "Landmarks loaded: ${landmarks.size}"
            statusTextView.text = status
        } else {
            statusTextView.text = "Earth Tracking State: ${earth.trackingState}\nEarth Tracking Reason: ${earth.earthState}"
        }
    }

    override fun onResume() {
        super.onResume()

        if (!CameraPermissionHelper.hasCameraPermission(this)) {
            CameraPermissionHelper.requestCameraPermission(this)
            return
        }
        
        if (!LocationUtils.hasLocationPermission(this)) {
            LocationUtils.requestLocationPermission(this)
            return
        }

        if (mSession == null) {
            var exception: Exception? = null
            var message: String? = null
            try {
                when (ArCoreApk.getInstance().requestInstall(this, mUserRequestedInstall)) {
                    ArCoreApk.InstallStatus.INSTALL_REQUESTED -> {
                        mUserRequestedInstall = false
                        return
                    }
                    ArCoreApk.InstallStatus.INSTALLED -> {}
                }

                // Create the session.
                mSession = Session(this)
                
                // Configure Geospatial mode
                val config = Config(mSession)
                config.geospatialMode = Config.GeospatialMode.ENABLED
                config.streetscapeGeometryMode = Config.StreetscapeGeometryMode.ENABLED
                mSession!!.configure(config)

                renderer.onResume(mSession!!)

            } catch (e: UnavailableUserDeclinedInstallationException) {
                message = "Please install Google Play Services for AR"
                exception = e
            } catch (e: Exception) {
                message = "Failed to create AR session"
                exception = e
            }

            if (message != null) {
                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                Log.e(TAG, "Exception creating session", exception)
                return
            }
        }

        try {
            mSession!!.resume()
            surfaceView.onResume()
        } catch (e: CameraNotAvailableException) {
            Toast.makeText(this, "Camera not available. Try restarting the app.", Toast.LENGTH_LONG)
                .show()
            mSession = null
            return
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        results: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, results)
        if (!CameraPermissionHelper.hasCameraPermission(this)) {
            Toast.makeText(this, "Camera permission is needed to run this application", Toast.LENGTH_LONG)
                .show()
            if (!CameraPermissionHelper.shouldShowRequestPermissionRationale(this)) {
                // Permission denied with checking "Do not ask again".
                CameraPermissionHelper.launchPermissionSettings(this)
            }
            finish()
        }
    }

    companion object {
        private const val TAG = "ARActivity"
    }
}
