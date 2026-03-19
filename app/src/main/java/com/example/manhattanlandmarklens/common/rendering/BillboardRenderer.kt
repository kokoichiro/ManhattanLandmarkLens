package com.example.manhattanlandmarklens.common.rendering

import android.content.Context
import android.graphics.Bitmap
import android.opengl.GLES20
import android.opengl.GLUtils
import android.opengl.Matrix
import com.example.manhattanlandmarklens.common.rendering.ShaderUtil.checkGLError
import com.example.manhattanlandmarklens.common.rendering.ShaderUtil.loadGLShader
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer

class BillboardRenderer {
    private var quadVertices: FloatBuffer? = null
    private var quadTexCoord: FloatBuffer? = null
    private var program = 0
    private var textureId = -1
    private var uModelViewProjectionParam = 0
    private var uColorParam = 0
    private var uTextureParam = 0

    fun createOnGlThread(context: Context) {
        val VERTEX_SHADER_NAME = "shaders/billboard.vert"
        val FRAGMENT_SHADER_NAME = "shaders/billboard.frag"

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
        uTextureParam = GLES20.glGetUniformLocation(program, "s_Texture")

        val attribPosition = GLES20.glGetAttribLocation(program, "a_Position")
        val attribTexCoord = GLES20.glGetAttribLocation(program, "a_TexCoord")

        // Quad coords (billboard centered at origin)
        val QUAD_COORDS = floatArrayOf(
            -0.5f, 0.0f, 0.0f, // Bottom Left
            -0.5f, 1.0f, 0.0f, // Top Left
             0.5f, 0.0f, 0.0f, // Bottom Right
             0.5f, 1.0f, 0.0f  // Top Right
        )
        // Texture coords
        val QUAD_TEXCOORDS = floatArrayOf(
            0.0f, 1.0f,
            0.0f, 0.0f,
            1.0f, 1.0f,
            1.0f, 0.0f
        )

        val bbVertices = ByteBuffer.allocateDirect(QUAD_COORDS.size * 4)
        bbVertices.order(ByteOrder.nativeOrder())
        quadVertices = bbVertices.asFloatBuffer()
        quadVertices?.put(QUAD_COORDS)
        quadVertices?.position(0)

        val bbTexCoords = ByteBuffer.allocateDirect(QUAD_TEXCOORDS.size * 4)
        bbTexCoords.order(ByteOrder.nativeOrder())
        quadTexCoord = bbTexCoords.asFloatBuffer()
        quadTexCoord?.put(QUAD_TEXCOORDS)
        quadTexCoord?.position(0)
        
        // Generate texture
        val textures = IntArray(1)
        GLES20.glGenTextures(1, textures, 0)
        textureId = textures[0]
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId)
        
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE)
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE)

        // Upload a simple 1x1 white pixel texture for now (can be colored by u_Color)
        val bitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(android.graphics.Color.WHITE)
        GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bitmap, 0)
        bitmap.recycle()
    }
    
    fun setTexture(context: Context, bitmap: Bitmap) {
       GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId)
       GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bitmap, 0)
       // Do not recycle bitmap here, caller responsibility
    }

    fun draw(viewMatrix: FloatArray, projectionMatrix: FloatArray, anchorMatrix: FloatArray, color: FloatArray) {
        GLES20.glUseProgram(program)
        GLES20.glDepthMask(false) // Transparent usually
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)

        // Compute ModelViewProjection matrix
        // We need to billboard the specific object.
        // Simple billboarding: Rotate model matrix to face camera?
        // For now, just draw the quad aligned with the anchor's orientation (which comes from Geospatial).
        // If we want it to face camera, we need complex math or just use lookAt.
        // Assuming simple anchor rendering for now.

        val modelMatrix = FloatArray(16)
        System.arraycopy(anchorMatrix, 0, modelMatrix, 0, 16)
        
        // Scale it up
        Matrix.scaleM(modelMatrix, 0, 5.0f, 5.0f, 5.0f) // 5 meters high/wide

        val mvpMatrix = FloatArray(16)
        val vpMatrix = FloatArray(16)
        Matrix.multiplyMM(vpMatrix, 0, projectionMatrix, 0, viewMatrix, 0)
        Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)

        GLES20.glUniformMatrix4fv(uModelViewProjectionParam, 1, false, mvpMatrix, 0)
        GLES20.glUniform4fv(uColorParam, 1, color, 0)

        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId)
        GLES20.glUniform1i(uTextureParam, 0)

        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0)
        
        val attribPosition = GLES20.glGetAttribLocation(program, "a_Position")
        GLES20.glVertexAttribPointer(attribPosition, 3, GLES20.GL_FLOAT, false, 0, quadVertices)
        GLES20.glEnableVertexAttribArray(attribPosition)

        val attribTexCoord = GLES20.glGetAttribLocation(program, "a_TexCoord")
        GLES20.glVertexAttribPointer(attribTexCoord, 2, GLES20.GL_FLOAT, false, 0, quadTexCoord)
        GLES20.glEnableVertexAttribArray(attribTexCoord)

        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)

        GLES20.glDisableVertexAttribArray(attribPosition)
        GLES20.glDisableVertexAttribArray(attribTexCoord)
        GLES20.glDisable(GLES20.GL_BLEND)
        GLES20.glDepthMask(true)
    }

    companion object {
        private const val TAG = "BillboardRenderer"
    }
}
