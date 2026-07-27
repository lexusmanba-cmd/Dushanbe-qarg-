package com.example.data.repository

import com.example.data.dao.ChatDao
import com.example.data.dao.ListingDao
import com.example.data.dao.UserProfileDao
import com.example.data.model.ChatMessageEntity
import com.example.data.model.ListingEntity
import com.example.data.model.UserProfileEntity
import kotlinx.coroutines.flow.Flow

class MarketRepository(
    private val listingDao: ListingDao,
    private val chatDao: ChatDao,
    private val userProfileDao: UserProfileDao
) {
    val allListings: Flow<List<ListingEntity>> = listingDao.getAllListings()
    val favoriteListings: Flow<List<ListingEntity>> = listingDao.getFavoriteListings()
    val userProfile: Flow<UserProfileEntity?> = userProfileDao.getUserProfile()
    val allChatMessages: Flow<List<ChatMessageEntity>> = chatDao.getAllMessages()

    fun getListingsBySection(tag: String): Flow<List<ListingEntity>> = listingDao.getListingsBySection(tag)

    fun getListingsByCategory(category: String): Flow<List<ListingEntity>> = listingDao.getListingsByCategory(category)

    fun searchListings(query: String): Flow<List<ListingEntity>> = listingDao.searchListings(query)

    suspend fun getListingById(id: Long): ListingEntity? = listingDao.getListingById(id)

    suspend fun toggleFavorite(id: Long, currentIsFavorite: Boolean) {
        listingDao.setFavorite(id, !currentIsFavorite)
    }

    suspend fun incrementViews(id: Long) {
        listingDao.incrementViews(id)
    }

    suspend fun addListing(listing: ListingEntity): Long {
        return listingDao.insertListing(listing)
    }

    suspend fun sendMessage(message: ChatMessageEntity) {
        chatDao.insertMessage(message)
    }

    suspend fun updateProfile(profile: UserProfileEntity) {
        userProfileDao.insertOrUpdateProfile(profile)
    }
}
