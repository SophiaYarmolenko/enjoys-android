package com.enjoys.app.ui.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.enjoys.app.data.api.RetrofitClient
import com.enjoys.app.data.auth.AuthManager
import com.enjoys.app.data.model.QrCodeData
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.MultiFormatWriter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class QrCodeViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {
    private val cardType: String = savedStateHandle["cardType"] ?: "MEMBER"

    private val _qrData = MutableStateFlow<QrCodeData?>(null)
    val qrData = _qrData.asStateFlow()

    private val _qrBitmap = MutableStateFlow<Bitmap?>(null)
    val qrBitmap = _qrBitmap.asStateFlow()

    private val _loading = MutableStateFlow(true)
    val loading = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    init {
        loadQrCode()
    }

    fun loadQrCode() {
        val userId = AuthManager.getUserId() ?: run {
            _error.value = "Not logged in"
            _loading.value = false
            return
        }

        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                val data = RetrofitClient.api.getQrCode(
                    userId = userId,
                    cardType = cardType
                )
                _qrData.value = data
                _qrBitmap.value = generateQrBitmap(data.qrPayload, size = 800)
            } catch (e: Exception) {
                _error.value = "Could not generate QR code"
            }
            _loading.value = false
        }
    }

    companion object {
        /**
         * Generates a QR code bitmap from the given payload string using ZXing.
         */
        fun generateQrBitmap(payload: String, size: Int = 800): Bitmap {
            val hints = mapOf(
                EncodeHintType.MARGIN to 1,
                EncodeHintType.CHARACTER_SET to "UTF-8"
            )
            val bitMatrix = MultiFormatWriter().encode(
                payload,
                BarcodeFormat.QR_CODE,
                size,
                size,
                hints
            )
            val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
            for (x in 0 until size) {
                for (y in 0 until size) {
                    bitmap.setPixel(
                        x, y,
                        if (bitMatrix[x, y]) android.graphics.Color.BLACK
                        else android.graphics.Color.WHITE
                    )
                }
            }
            return bitmap
        }
    }
}
