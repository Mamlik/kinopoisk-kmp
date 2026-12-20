package app.kadr.db

import androidx.room.Room
import app.kadr.domain.Favorites
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.*

@OptIn(ExperimentalForeignApi::class)
fun createFavorites(): Favorites {
    val directory = NSFileManager.defaultManager.URLForDirectory(
        NSApplicationSupportDirectory, NSUserDomainMask, null, true, null
    )?.path ?: error("No Application Support directory")
    val db = Room.databaseBuilder<FavoriteDatabase>(name = "$directory/favorites.db").open()
    return RoomFavorites(db.favorites())
}
