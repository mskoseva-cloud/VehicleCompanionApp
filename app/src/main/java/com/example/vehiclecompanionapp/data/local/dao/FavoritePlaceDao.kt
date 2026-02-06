package com.example.vehiclecompanionapp.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.vehiclecompanionapp.data.local.entity.FavoritePlaceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoritePlaceDao {
    @Query("SELECT * FROM favorite_places ORDER BY createdAt DESC")
    fun getAllFavorites(): Flow<List<FavoritePlaceEntity>>

    @Query("SELECT * FROM favorite_places WHERE id = :id")
    suspend fun getFavoriteById(id: Int): FavoritePlaceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(poi: FavoritePlaceEntity)

    @Delete
    suspend fun deleteFavorite(poi: FavoritePlaceEntity)

    @Query("DELETE FROM favorite_places WHERE id = :id")
    suspend fun deleteFavoriteById(id: Int)

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_places WHERE id = :id)")
    fun isFavorite(id: Int): Flow<Boolean>
}
