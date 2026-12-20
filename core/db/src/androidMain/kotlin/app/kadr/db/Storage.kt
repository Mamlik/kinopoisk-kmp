package app.kadr.db

import android.content.Context
import androidx.room.Room
import app.kadr.domain.Favorites

fun createFavorites(context: Context): Favorites {
    val db = Room.databaseBuilder<FavoriteDatabase>(context.applicationContext, "favorites.db").open()
    return RoomFavorites(db.favorites())
}
