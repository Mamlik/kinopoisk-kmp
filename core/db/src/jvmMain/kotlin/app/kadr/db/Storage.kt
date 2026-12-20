package app.kadr.db

import androidx.room.Room
import app.kadr.domain.Favorites
import java.io.File

internal fun openDatabase(path: String) = Room.databaseBuilder<FavoriteDatabase>(name = path).open()

fun createFavorites(): Favorites {
    val directory = File(System.getProperty("user.home"), ".kadr")
    directory.mkdirs()
    return RoomFavorites(openDatabase(File(directory, "favorites.db").absolutePath).favorites())
}
