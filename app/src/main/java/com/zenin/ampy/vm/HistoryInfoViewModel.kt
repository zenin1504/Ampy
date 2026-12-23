package com.zenin.ampy.vm

import android.app.Application
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import com.zenin.ampy.data.model.HistoryInfo
import com.zenin.ampy.data.repository.HistoryInfoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.coroutines.CancellationException
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class HistoryInfoViewModel @Inject constructor(
    application: Application
) : AndroidViewModel(application) {
    private val cRepository: HistoryInfoRepository
    init{
        cRepository = HistoryInfoRepository(application)
    }
    val allHistoryInfos: Flow<List<HistoryInfo>> = cRepository.allHistoryInfos

    fun getFirstHistoryInfo() = cRepository.getFirstHistoryInfo()

    fun getLastHistoryInfo() = cRepository.getLastHistoryInfo()

    /** Writes the history to Downloads; false when nothing was saved. */
    suspend fun exportHistoryToCsv(context: Context): Boolean {
        return withContext(Dispatchers.IO) {
            val historyList = allHistoryInfos.first()
            val csvBuilder = StringBuilder()
            csvBuilder.append("date,cycleCount\n")
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            historyList.forEach { info ->
                csvBuilder.append("${sdf.format(Date(info.date))},${info.cycleCount}\n")
            }

            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val fileName = "history_$timeStamp.csv"

            val contentValues = android.content.ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "text/csv")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }

            val resolver = context.contentResolver
            var uri: Uri? = null
            try {
                uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues) ?: return@withContext false
                resolver.openOutputStream(uri)?.use { it.write(csvBuilder.toString().toByteArray()) }
                    ?: throw IOException("no output stream")
                true
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                Log.w("HistoryExport", "export failed", e)
                try {
                    // Do not leave an empty or half-written file behind.
                    uri?.let { resolver.delete(it, null, null) }
                } catch (_: Exception) {
                }
                false
            }
        }
    }
}