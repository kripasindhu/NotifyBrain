package com.kripasindhu.notifybrain
import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
@AndroidEntryPoint class CaptureService : NotificationListenerService() {
 @Inject lateinit var repository: NoticeRepository
 private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
 private val queue = Channel<Notice>(256)
 override fun onCreate() { super.onCreate(); scope.launch { for (n in queue) { try { repository.save(n) } catch (e: CancellationException) { throw e } catch (e: Exception) { android.util.Log.w("NotifyBrain", "Storage failed") } } } }
 override fun onNotificationPosted(sbn: StatusBarNotification) {
  if (sbn.packageName == packageName || sbn.notification.flags and Notification.FLAG_GROUP_SUMMARY != 0 || sbn.isOngoing) return
  val title = sbn.notification.extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
  val message = sbn.notification.extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString() ?: sbn.notification.extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
  if (title.isBlank() && message.isBlank() || Classifier.sensitive("$title $message") || sbn.notification.visibility == Notification.VISIBILITY_SECRET) return
  queue.trySend(Notice(sbn.key, sbn.packageName, title.take(300), message.take(4000), sbn.postTime, Classifier.classify("$title $message")))
 }
 override fun onDestroy() { queue.close(); scope.cancel(); super.onDestroy() }
}