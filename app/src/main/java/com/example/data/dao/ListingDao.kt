package com.example.data.dao

import androidx.room.*
import com.example.data.model.ListingEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ListingDao {
    @Query("SELECT * FROM listings ORDER BY id DESC")
    fun getAllListings(): Flow<List<ListingEntity>>

    @Query("SELECT * FROM listings WHERE isFavorite = 1 ORDER BY id DESC")
    fun getFavoriteListings(): Flow<List<ListingEntity>>

    @Query("SELECT * FROM listings WHERE sectionTag = :tag ORDER BY id DESC")
    fun getListingsBySection(tag: String): Flow<List<ListingEntity>>

    @Query("SELECT * FROM listings WHERE category = :category ORDER BY id DESC")
    fun getListingsByCategory(category: String): Flow<List<ListingEntity>>

    @Query("SELECT * FROM listings WHERE title LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%' OR location LIKE '%' || :query || '%' ORDER BY id DESC")
    fun searchListings(query: String): Flow<List<ListingEntity>>

    @Query("SELECT * FROM listings WHERE id = :id")
    suspend fun getListingById(id: Long): ListingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertListing(listing: ListingEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(listings: List<ListingEntity>)

    @Query("UPDATE listings SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun setFavorite(id: Long, isFavorite: Boolean)

    @Query("UPDATE listings SET viewsCount = viewsCount + 1 WHERE id = :id")
    suspend fun incrementViews(id: Long)

    @Delete
    suspend fun deleteListing(listing: ListingEntity)

    @Query("SELECT COUNT(*) FROM listings")
    suspend fun getCount(): Int
}
