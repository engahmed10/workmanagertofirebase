package com.example.workmanagerpractive

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.MediaStore
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ShapeDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.work.BackoffPolicy
import androidx.work.Data
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import coil3.compose.AsyncImage
import java.util.concurrent.TimeUnit


@SuppressLint("IntentReset")
@Composable
fun UploadVideoOrFile(modifier: Modifier, context: Context = MainActivity()) {

    var uri by remember { mutableStateOf<Uri?>(null) }
    val gallery = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        if (it.resultCode == Activity.RESULT_OK) {
            val selectedImageUri = it.data?.data
            selectedImageUri?.let {
                uri = it
            }
        }
    }
    Column(
        modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Box(
            modifier
                .height(150.dp)
                .width(200.dp)
                .border(
                    width = 1.dp,
                    brush = Brush.horizontalGradient(
                        listOf(
                            Color.Red,
                            Color.Blue
                        )
                    ),
                    shape = ShapeDefaults.Medium
                )
        ) {
            uri?.let {
                val retriever = MediaMetadataRetriever()
                retriever.setDataSource(context, it)
                val bitmap = retriever
                    .getFrameAtTime(
                        1_000_000,
                        MediaMetadataRetriever.OPTION_CLOSEST_SYNC
                    )
                AsyncImage(
                    model = bitmap, contentDescription =
                        "image", contentScale =
                        ContentScale.FillBounds, modifier = modifier.fillMaxSize()
                        .fillMaxWidth(),
                )
                retriever.release()
            }

        }
        Button(onClick = {
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Video.Media.EXTERNAL_CONTENT_URI)
                .apply {
                    type = "video/*"
                }
            gallery.launch(intent)

        })
        {
            Text("Video")
        }
        Button(onClick = {
            val constraints = androidx.work.Constraints
                .Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val data = Data.Builder().putString("uri", uri.toString()).build()
            val request =
                OneTimeWorkRequestBuilder<UploadVideoWorker>()
                    .setBackoffCriteria(
                        BackoffPolicy.EXPONENTIAL,
                        60, TimeUnit.SECONDS
                    )
                    .setInputData(data)
                    .setConstraints(constraints)
                    .build()
            WorkManager.getInstance(context).enqueue(request)

        }) {
            Text("Upload")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun UploadVideoOrFilePreview() {
    UploadVideoOrFile(Modifier.fillMaxSize())
}