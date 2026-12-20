package app.kadr.db

import androidx.room.*
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import app.kadr.domain.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "favorites", indices = [Index(value = ["movieId"], unique = true)])
internal data class FavoriteRow(
    @PrimaryKey(autoGenerate = true) val position: Long = 0,
    val movieId: Int,
    val title: String,
    val original: String?,
    val year: Int?,
    val rating: Double?,
    val poster: String?,
    val genres: String,
    val countries: String,
    val description: String?,
    val minutes: Int?,
) {
    fun movie() = Movie(movieId, title, original, year, rating, poster, genres, countries, description, minutes)
}

@Dao
internal interface FavoriteDao {
    @Query("SELECT COUNT(*) FROM favorites")
    fun count(): Flow<Int>

    @Query("SELECT * FROM favorites WHERE movieId = :id LIMIT 1")
    suspend fun find(id: Int): FavoriteRow?

    @Query("SELECT * FROM favorites ORDER BY position DESC LIMIT :limit OFFSET :offset")
    suspend fun page(limit: Int, offset: Int): List<FavoriteRow>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(row: FavoriteRow)

    @Query("DELETE FROM favorites WHERE movieId = :id")
    suspend fun delete(id: Int)
}

@Database(entities = [FavoriteRow::class], version = 1, exportSchema = true)
@ConstructedBy(FavoriteDatabaseConstructor::class)
internal abstract class FavoriteDatabase : RoomDatabase() {
    abstract fun favorites(): FavoriteDao
}

@Suppress("KotlinNoActualForExpect")
internal expect object FavoriteDatabaseConstructor : RoomDatabaseConstructor<FavoriteDatabase> {
    override fun initialize(): FavoriteDatabase
}

internal fun RoomDatabase.Builder<FavoriteDatabase>.open() = setDriver(BundledSQLiteDriver())
    .setQueryCoroutineContext(Dispatchers.IO)
    .build()

internal class RoomFavorites(private val dao: FavoriteDao) : Favorites {
    override fun observeCount() = dao.count()
    override suspend fun find(id: Int) = dao.find(id)?.movie()
    override suspend fun page(offset: Int, size: Int): Page {
        val rows = dao.page(size + 1, offset)
        return Page(rows.take(size).map { it.movie() }, rows.size > size)
    }

    override suspend fun save(movie: Movie) = with(movie) {
        dao.insert(FavoriteRow(movieId = id, title = title, original = original, year = year,
            rating = rating, poster = poster, genres = genres, countries = countries,
            description = description, minutes = minutes))
    }
    override suspend fun remove(id: Int) = dao.delete(id)
}
