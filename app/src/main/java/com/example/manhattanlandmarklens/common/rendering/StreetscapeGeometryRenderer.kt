package com.example.manhattanlandmarklens.common.rendering

import android.content.Context
import android.opengl.GLES20
import android.opengl.Matrix
import com.example.manhattanlandmarklens.common.rendering.ShaderUtil.checkGLError
import com.example.manhattanlandmarklens.common.rendering.ShaderUtil.loadGLShader
import com.google.ar.core.StreetscapeGeometry
import com.google.ar.core.TrackingState
import java.nio.FloatBuffer

class StreetscapeGeometryRenderer {
    private var program = 0
    private var uModelViewProjectionParam = 0
    private var uColorParam = 0
    private var aPositionParam = 0
    private var aNormalParam = 0

    fun createOnGlThread(context: Context) {
        val VERTEX_SHADER_NAME = "shaders/streetscape.vert"
        val FRAGMENT_SHADER_NAME = "shaders/streetscape.frag"

        val vertexShader = loadGLShader(TAG, context, GLES20.GL_VERTEX_SHADER, VERTEX_SHADER_NAME)
        val fragmentShader = loadGLShader(TAG, context, GLES20.GL_FRAGMENT_SHADER, FRAGMENT_SHADER_NAME)

        program = GLES20.glCreateProgram()
        GLES20.glAttachShader(program, vertexShader)
        GLES20.glAttachShader(program, fragmentShader)
        GLES20.glLinkProgram(program)
        GLES20.glUseProgram(program)

        checkGLError(TAG, "Program creation")

        uModelViewProjectionParam = GLES20.glGetUniformLocation(program, "u_ModelViewProjection")
        uColorParam = GLES20.glGetUniformLocation(program, "u_Color")
        aPositionParam = GLES20.glGetAttribLocation(program, "a_Position")
        aNormalParam = GLES20.glGetAttribLocation(program, "a_Normal")
    }

    fun draw(
        viewMatrix: FloatArray,
        projectionMatrix: FloatArray,
        streetscapeGeometries: Collection<StreetscapeGeometry>
    ) {
        GLES20.glUseProgram(program)

        // Set color to invisible/transparent or just disable color write if doing pure occlusion
        // For debugging, use a semi-transparent color. 
        // For real occlusion, we usually set glColorMask(false, false, false, false).
        // Here I will use a debug color loop, but user can change logic.
        
        // Pure occlusion mode:
        GLES20.glColorMask(false, false, false, false)
        // Enable depth test and write
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glDepthMask(true)
        
        val modelViewProjection = FloatArray(16)
        val modelMatrix = FloatArray(16)
        val viewProjection = FloatArray(16)
        Matrix.multiplyMM(viewProjection, 0, projectionMatrix, 0, viewMatrix, 0)

        for (geometry in streetscapeGeometries) {
            if (geometry.trackingState != TrackingState.TRACKING) continue
            
            val mesh = geometry.mesh
            val pose = geometry.meshPose
            pose.toMatrix(modelMatrix, 0)
            
            Matrix.multiplyMM(modelViewProjection, 0, viewProjection, 0, modelMatrix, 0)
            GLES20.glUniformMatrix4fv(uModelViewProjectionParam, 1, false, modelViewProjection, 0)
            
            // Draw
            GLES20.glEnableVertexAttribArray(aPositionParam)
            GLES20.glVertexAttribPointer(aPositionParam, 3, GLES20.GL_FLOAT, false, 0, mesh.vertexList)
            
            // Normals optional for simple occlusion
            // GLES20.glEnableVertexAttribArray(aNormalParam)
            // GLES20.glVertexAttribPointer(aNormalParam, 3, GLES20.GL_FLOAT, false, 0, mesh.normalList)
            
            GLES20.glDrawElements(GLES20.GL_TRIANGLES, mesh.indexList.limit(), GLES20.GL_UNSIGNED_INT, mesh.indexList)
            
            GLES20.glDisableVertexAttribArray(aPositionParam)
            // GLES20.glDisableVertexAttribArray(aNormalParam)
        }
        
        // Restore color mask
        GLES20.glColorMask(true, true, true, true)
    }

    companion object {
        private const val TAG = "StreetscapeGeometryRenderer"
    }
}
