package com.kripasindhu.notifybrain
import android.app.Application
import android.content.Context
import androidx.room.*
import dagger.*
import dagger.hilt.InstallIn
import dagger.hilt.android.HiltAndroidApp
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.*
import kotlinx.coroutines.flow.Flow
@HiltAndroidApp class NotifyApp : Application()
@Entity(tableName = "notifications")
data class Notice(@PrimaryKey val id: String, val app: String, val title: String, val message: String, val time: Long, val category: String)
@Dao interface NoticeDao {
 @Query("SELECT * FROM notifications ORDER BY time DESC") fun observe(): Flow<List<Notice>>
 @Upsert suspend fun save(notice: Notice)
 @Query("DELETE FROM notifications WHERE id = :id") suspend fun delete(id: String)
 @Query("DELETE FROM notifications") suspend fun clear()
 @Query("DELETE FROM notifications WHERE time < :cutoff") suspend fun prune(cutoff: Long)
}
@Database(entities = [Notice::class], version = 1, exportSchema = false)
abstract class NoticeDatabase : RoomDatabase() { abstract fun dao(): NoticeDao }
@Module @InstallIn(SingletonComponent::class)
object DataModule {
 @Provides @Singleton fun database(@ApplicationContext context: Context): NoticeDatabase = Room.databaseBuilder(context, NoticeDatabase::class.java, "notices.db").build()
 @Provides fun dao(db: NoticeDatabase): NoticeDao = db.dao()
}
class NoticeRepository @Inject constructor(private val dao: NoticeDao) {
 val notices = dao.observe()
 suspend fun save(n: Notice) { dao.prune(System.currentTimeMillis() - 7L * 86400000); dao.save(n) }
 suspend fun delete(id: String) = dao.delete(id)
 suspend fun clear() = dao.clear()
}
object Classifier {
 fun classify(text: String): String {
  val s = text.lowercase()
  return when {
   listOf("security alert", "fraud", "overdue", "urgent").any { it in s } -> "Urgent"
   listOf("interview", "meeting", "payment", "due", "delivery").any { it in s } -> "Important"
   listOf("offer", "discount", "sale", "promotion").any { it in s } -> "Promotions"
   else -> "Other"
  }
 }
 fun sensitive(text: String) = Regex("(?i)\\b(otp|one.time password|verification code|passcode)\\b").containsMatchIn(text)
}