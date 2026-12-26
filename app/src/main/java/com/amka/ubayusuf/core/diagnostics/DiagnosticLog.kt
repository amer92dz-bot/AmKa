package com.amka.ubayusuf.core.diagnostics

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.ArrayDeque
import java.util.Date
import java.util.Locale

data class DiagnosticEntry(
  val timestampMs: Long,
  val tag: String,
  val message: String,
) {
  fun formatted(): String {
    val time = formatTimestamp(timestampMs)
    return "$time [$tag] $message"
  }

  private companion object {
    fun formatTimestamp(ms: Long): String {
      val fmt = SimpleDateFormat("HH:mm:ss.SSS", Locale.US)
      return fmt.format(Date(ms))
    }
  }
}

/**
 * In-memory ring buffer storing the most recent [MAX_ENTRIES] operational events
 * so users can inspect/copy sync and notification diagnostics without adb.
 *
 * Security rule: NEVER pass passwords, message plaintext, keys, or auth tokens here.
 */
object DiagnosticLog {
  const val MAX_ENTRIES = 200

  const val TAG_LISTENER_ATTACHED = "LISTENER_ATTACHED"
  const val TAG_ITEMS_ARRIVED = "ITEMS_ARRIVED"
  const val TAG_PROCESS_RESULT = "PROCESS_RESULT"
  const val TAG_NOTIFY_OK = "NOTIFY_OK"
  const val TAG_NOTIFY_SKIPPED = "NOTIFY_SKIPPED"
  const val TAG_FGS_START = "FGS_START"
  const val TAG_WORKER_RUN = "WORKER_RUN"
  const val TAG_KEEP_ALIVE = "KEEP_ALIVE"
  const val TAG_SYNC_ERR = "SYNC_ERR"

  private val lock = Any()
  private val buffer = ArrayDeque<DiagnosticEntry>(MAX_ENTRIES)
  private val _entries = MutableStateFlow<List<DiagnosticEntry>>(emptyList())
  val entries: StateFlow<List<DiagnosticEntry>> = _entries.asStateFlow()

  fun log(
    tag: String,
    message: String,
    timestampMs: Long = System.currentTimeMillis(),
  ) {
    val entry =
      DiagnosticEntry(
        timestampMs = timestampMs,
        tag = tag.trim().ifEmpty { "INFO" },
        message = message.replace('\n', ' ').trim().take(240),
      )
    val snapshot =
      synchronized(lock) {
        if (buffer.size >= MAX_ENTRIES) {
          buffer.removeFirst()
        }
        buffer.addLast(entry)
        buffer.toList()
      }
    _entries.value = snapshot
  }

  fun snapshot(): List<DiagnosticEntry> = synchronized(lock) { buffer.toList() }

  fun formatAsText(): String {
    val current = snapshot()
    if (current.isEmpty()) return ""
    return current.joinToString(separator = "\n") { it.formatted() }
  }

  fun clear() {
    synchronized(lock) {
      buffer.clear()
    }
    _entries.value = emptyList()
  }
}
