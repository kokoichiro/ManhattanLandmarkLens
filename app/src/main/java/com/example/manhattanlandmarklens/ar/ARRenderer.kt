package com.example.manhattanlandmarklens.ar

import android.content.Context
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import com.google.ar.core.Session
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

class ARRenderer(val context: Context) : GLSurfaceView.Renderer {

    private val backgroundRenderer = BackgroundRenderer(context)
    private val billboardRenderer = BillboardRenderer()
    private val streetscapeGeometryRenderer = StreetscapeGeometryRenderer()
    
    // ... anchors and matrices ...
    private val anchors = java.util.Collections.synchronizedList(mutableListOf<com.google.ar.core.Anchor>())
    
    // Matrices
    private val viewMatrix = FloatArray(16)
    private val projectionMatrix = FloatArray(16)
    private val anchorMatrix = FloatArray(16)
    private val color = floatArrayOf(1.0f, 0.0f, 0.0f, 1.0f) // Red pin

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0.1f, 0.1f, 0.1f, 1.0f)
        backgroundRenderer.createOnGlThread(context)
        billboardRenderer.createOnGlThread(context)
        streetscapeGeometryRenderer.createOnGlThread(context)
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        session?.setDisplayGeometry(0, width, height)
    }

    override fun onDrawFrame(gl: GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        
        session?.let { session ->
            try {
                session.setCameraTextureName(backgroundRenderer.getTextureId())
                val frame = session.update()
                val camera = frame.camera
                
                backgroundRenderer.draw(frame)
                
                camera.getViewMatrix(viewMatrix, 0)
                camera.getProjectionMatrix(projectionMatrix, 0, 0.1f, 1000.0f)
                
                // Draw occlusion first (invisible but writes depth)
                val streetscapeGeometries = session.getAllTrackables(com.google.ar.core.StreetscapeGeometry::class.java)
                streetscapeGeometryRenderer.draw(viewMatrix, projectionMatrix, streetscapeGeometries)
                
                // Then draw billboards (will be occluded)
                synchronized(anchors) {
                    for (anchor in anchors) {
                        if (anchor.trackingState == com.google.ar.core.TrackingState.TRACKING) {
                            anchor.pose.toMatrix(anchorMatrix, 0)
                            billboardRenderer.draw(viewMatrix, projectionMatrix, anchorMatrix, color)
                        }
                    }
                }
                
            } catch (t: Throwable) {
                // Avoid crashing the application due to unhandled exceptions.
            }
        }
    }
    
    fun addAnchor(anchor: com.google.ar.core.Anchor) {
        anchors.add(anchor)
    }

    fun hitTest(x: Float, y: Float, width: Int, height: Int): com.google.ar.core.Anchor? {
        val resultPoint = FloatArray(4)
        val anchorPos = floatArrayOf(0f, 0f, 0f, 1f) // Anchor center in model space
        val viewMatrix = FloatArray(16)
        val projectionMatrix = FloatArray(16)
        val vpMatrix = FloatArray(16)
        val mvpMatrix = FloatArray(16)
        
        session?.let { session ->
             try {
                 val frame = session.update()
                 val camera = frame.camera
                 camera.getViewMatrix(viewMatrix, 0)
                 camera.getProjectionMatrix(projectionMatrix, 0, 0.1f, 1000.0f)
                 Matrix.multiplyMM(vpMatrix, 0, projectionMatrix, 0, viewMatrix, 0)
             } catch (e: Exception) { return null }
        } ?: return null

        synchronized(anchors) {
            for (anchor in anchors) {
                if (anchor.trackingState != com.google.ar.core.TrackingState.TRACKING) continue
                
                anchor.pose.toMatrix(anchorMatrix, 0)
                Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, anchorMatrix, 0)
                
                Matrix.multiplyMV(resultPoint, 0, mvpMatrix, 0, anchorPos, 0)
                
                // NDC space
                val w = resultPoint[3]
                var ndcX = resultPoint[0] / w
                var ndcY = resultPoint[1] / w
                
                // Viewport space
                val screenX = ((ndcX + 1f) / 2f) * width
                val screenY = height - ((ndcY + 1f) / 2f) * height // Flip Y
                
                // Simple distance check (e.g. 100px radius)
                val dx = screenX - x
                val dy = screenY - y
                if (dx * dx + dy * dy < 100 * 100) {
                    return anchor
                }
            }
        }
        return null
    }

    fun onResume(session: Session) {
        this.session = session
    }
}
