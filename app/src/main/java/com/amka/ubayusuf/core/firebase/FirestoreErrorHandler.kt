package com.amka.ubayusuf.core.firebase

import android.util.Log
import com.google.firebase.FirebaseException
import com.google.firebase.firestore.FirebaseFirestoreException
import java.util.concurrent.ExecutionException
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.TimeoutCancellationException

enum class OperationType {
  CREATE,
  UPDATE,
  DELETE,
  LIST,
  GET,
  WRITE,
}

sealed interface AmKaResult<out T> {
  data class Success<T>(val data: T) : AmKaResult<T>
  data class Error(val message: String, val cause: Throwable? = null) : AmKaResult<Nothing>
}

fun unwrapFirebaseException(t: Throwable): Throwable {
  if (t is CancellationException && t !is TimeoutCancellationException) throw t
  return if (t is ExecutionException && t.cause != null) t.cause!! else t
}

fun handleFirestoreError(
  throwable: Throwable,
  operationType: OperationType,
  path: String?,
  currentUid: String?,
): String {
  val actual = unwrapFirebaseException(throwable)
  val code =
    when (actual) {
      is FirebaseFirestoreException -> actual.code.name
      is FirebaseException -> actual::class.java.simpleName
      else -> actual::class.java.simpleName
    }
  Log.e(
    "AmKaFirestore",
    "Firestore error [$operationType] path=$path uid=${currentUid ?: "anon"} code=$code msg=${actual.message}",
    actual,
  )
  return when {
    actual is FirebaseFirestoreException &&
      actual.code == FirebaseFirestoreException.Code.PERMISSION_DENIED ->
      "Permission denied ($code). If performing a security operation, please sign in again."
    actual is FirebaseFirestoreException &&
      actual.code == FirebaseFirestoreException.Code.UNAVAILABLE ->
      "Network unavailable. Check your internet connection and retry."
    else -> actual.localizedMessage ?: "Unexpected server error ($code)"
  }
}
