package com.example.workmanagerpractive

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.google.firebase.Firebase
import com.google.firebase.storage.storage
import dagger.assisted.AssistedInject
import androidx.core.net.toUri
import androidx.work.workDataOf
import com.google.firebase.storage.UploadTask
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers.IO
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class UploadVideoWorker @AssistedInject constructor(
    private val context: Context,
    workerParameters: WorkerParameters
) : CoroutineWorker(context, workerParameters) {
    override suspend fun doWork(): Result {

        try {
            val uriString = inputData.getString("uri")
            val uri = uriString?.toUri()
            val lastPathSegment = uri?.lastPathSegment
            val storage = Firebase.storage
            val fireBaseRef = storage.reference
            suspendCancellableCoroutine<UploadTask.TaskSnapshot>
            { continuation ->

                val mountainsRef = fireBaseRef.child(
                    "videos/${lastPathSegment}"
                )
                val uploadTask = mountainsRef.putFile(uri!!)
                CoroutineScope(IO).launch {
                    uploadTask.await()
                }
                // Update progress periodically
                uploadTask.addOnProgressListener { snapshot ->
                    val progress = (100.0 * snapshot.bytesTransferred /
                            snapshot.totalByteCount).toInt()
                    setProgressAsync(workDataOf("progress" to progress))
                }
                uploadTask.addOnSuccessListener { snapShot ->
                    continuation.resume(snapShot)
                    Log.d("MY_TAG", "successed  ${snapShot.storage.name}")
                    Toast.makeText(context,"Upload Successful",Toast.LENGTH_SHORT).show()
                }.addOnFailureListener {
                    continuation.resumeWithException(it)
                    Log.d("MY_TAG", it.toString())
                }

            }
            return Result.success()
        } catch (e: Exception) {
            return Result.retry()
        }
    }
}