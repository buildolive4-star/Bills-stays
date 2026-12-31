package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.math.min
import kotlin.random.Random

sealed interface PaymentUiState {
    data object Idle : PaymentUiState
    data object Processing : PaymentUiState
    data class Failed(val reason: String) : PaymentUiState
    data class Success(val bookingId: String) : PaymentUiState
}

data class BookingDraft(
    val hotelId: String = "h1",
    val roomId: String = "r1_1",
    val mealPlan: MealPlan = MealPlan.ROOM_ONLY,
    val roomsCount: Int = 1,
    val guestName: String = "Aarav Sharma",
    val guestPhone: String = "+91 98765 43210",
    val guestEmail: String = "aarav.sharma@blissstays.in",
    val adults: Int = 2,
    val children: Int = 0,
    val arrivalTime: String = "2:00 PM - 4:00 PM",
    val specialRequests: String = "",
    val appliedCoupon: CouponOffer? = null,
    val useLoyaltyPoints: Boolean = false,
    val selectedPaymentMethod: PaymentMethod = PaymentMethod.GOOGLE_PAY
)

class StayEaseViewModel : ViewModel() {

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _userProfile = MutableStateFlow(UserProfile())
    val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    private val _searchFilter = MutableStateFlow(SearchFilterState())
    val searchFilter: StateFlow<SearchFilterState> = _searchFilter.asStateFlow()

    private val _recentSearches = MutableStateFlow(listOf("Goa", "Candolim Beach", "Mumbai BKC", "Jaipur"))
    val recentSearches: StateFlow<List<String>> = _recentSearches.asStateFlow()

    private val _hotels = MutableStateFlow(SampleCatalog.hotels)
    val hotels: StateFlow<List<Hotel>> = _hotels.asStateFlow()

    private val _wishlistIds = MutableStateFlow(setOf("h1", "h3"))
    val wishlistIds: StateFlow<Set<String>> = _wishlistIds.asStateFlow()

    private val _compareIds = MutableStateFlow(listOf("h1", "h2"))
    val compareIds: StateFlow<List<String>> = _compareIds.asStateFlow()

    private val _recentlyViewedIds = MutableStateFlow(listOf("h2", "h4"))
    val recentlyViewedIds: StateFlow<List<String>> = _recentlyViewedIds.asStateFlow()

    private val _bookings = MutableStateFlow(SampleCatalog.initialBookings)
    val bookings: StateFlow<List<BookingRecord>> = _bookings.asStateFlow()

    private val _notifications = MutableStateFlow(SampleCatalog.initialNotifications)
    val notifications: StateFlow<List<AppNotification>> = _notifications.asStateFlow()

    private val _supportTickets = MutableStateFlow(SampleCatalog.initialSupportTickets)
    val supportTickets: StateFlow<List<SupportTicket>> = _supportTickets.asStateFlow()

    private val _chatMessages = MutableStateFlow(
        listOf(
            ChatMessage("m1", "Hi Aarav! Welcome to Bliss Stays 24/7 Priority Concierge. How can we help with your stay today?", false, "Just now")
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _bookingDraft = MutableStateFlow(BookingDraft())
    val bookingDraft: StateFlow<BookingDraft> = _bookingDraft.asStateFlow()

    private val _paymentState = MutableStateFlow<PaymentUiState>(PaymentUiState.Idle)
    val paymentState: StateFlow<PaymentUiState> = _paymentState.asStateFlow()

    private val _simulatePaymentFailure = MutableStateFlow(false)
    val simulatePaymentFailure: StateFlow<Boolean> = _simulatePaymentFailure.asStateFlow()

    private val _lastConfirmedBooking = MutableStateFlow<BookingRecord?>(null)
    val lastConfirmedBooking: StateFlow<BookingRecord?> = _lastConfirmedBooking.asStateFlow()

    private val _isOfflineSimulated = MutableStateFlow(false)
    val isOfflineSimulated: StateFlow<Boolean> = _isOfflineSimulated.asStateFlow()

    private val _appLanguage = MutableStateFlow("English")
    val appLanguage: StateFlow<String> = _appLanguage.asStateFlow()

    private val _pushNotifEnabled = MutableStateFlow(true)
    val pushNotifEnabled: StateFlow<Boolean> = _pushNotifEnabled.asStateFlow()

    private val _promoNotifEnabled = MutableStateFlow(true)
    val promoNotifEnabled: StateFlow<Boolean> = _promoNotifEnabled.asStateFlow()

    private val _locationPrivacyEnabled = MutableStateFlow(true)
    val locationPrivacyEnabled: StateFlow<Boolean> = _locationPrivacyEnabled.asStateFlow()

    val filteredHotels: StateFlow<List<Hotel>> = combine(_hotels, _searchFilter) { list, filter ->
        val filtered = list.filter { hotel ->
            val q = filter.query.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                hotel.name.lowercase().contains(q) ||
                hotel.city.lowercase().contains(q) ||
                hotel.area.lowercase().contains(q)

            val matchesCategory = filter.selectedCategory == HotelCategory.ALL ||
                hotel.category == filter.selectedCategory ||
                hotel.tags.contains(filter.selectedCategory)

            val matchesPrice = hotel.startingPrice in filter.minPrice..filter.maxPrice
            val matchesStars = filter.minStarRating == 0 || hotel.starRating >= filter.minStarRating
            val matchesAc = !filter.filterAcOnly || hotel.hasAc
            val matchesWifi = !filter.filterFreeWifi || hotel.hasFreeWifi
            val matchesPool = !filter.filterPool || hotel.hasPool
            val matchesParking = !filter.filterParking || hotel.hasParking
            val matchesBreakfast = !filter.filterBreakfast || hotel.hasBreakfast
            val matchesCouple = !filter.filterCoupleFriendly || hotel.isCoupleFriendly
            val matchesFamily = !filter.filterFamilyFriendly || hotel.isFamilyFriendly
            val matchesCancel = !filter.filterFreeCancellation || hotel.hasFreeCancellation

            matchesQuery && matchesCategory && matchesPrice && matchesStars &&
                matchesAc && matchesWifi && matchesPool && matchesParking &&
                matchesBreakfast && matchesCouple && matchesFamily && matchesCancel
        }

        when (filter.sortOption) {
            SortOption.RECOMMENDED -> filtered.sortedByDescending { if (it.isRecommended) 1000 + it.popularityScore else it.popularityScore }
            SortOption.PRICE_LOW_HIGH -> filtered.sortedBy { it.startingPrice }
            SortOption.PRICE_HIGH_LOW -> filtered.sortedByDescending { it.startingPrice }
            SortOption.HIGHEST_RATED -> filtered.sortedByDescending { it.guestRating }
            SortOption.MOST_POPULAR -> filtered.sortedByDescending { it.reviewCount }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SampleCatalog.hotels)

    // Auth Actions
    fun loginSuccess(name: String? = null, email: String? = null, phone: String? = null) {
        val current = _userProfile.value
        val updated = current.copy(
            fullName = name?.takeIf { it.isNotBlank() } ?: current.fullName,
            email = email?.takeIf { it.isNotBlank() } ?: current.email,
            phone = phone?.takeIf { it.isNotBlank() } ?: current.phone
        )
        _userProfile.value = updated
        _bookingDraft.update {
            it.copy(guestName = updated.fullName, guestEmail = updated.email, guestPhone = updated.phone)
        }
        _isLoggedIn.value = true
    }

    fun logout() {
        _isLoggedIn.value = false
    }

    // Search & Filters
    fun updateSearchQuery(query: String, addRecent: Boolean = false) {
        _searchFilter.update { it.copy(query = query, selectedCity = query.ifBlank { "All India" }) }
        if (addRecent && query.isNotBlank()) {
            _recentSearches.update { list -> (listOf(query) + list.filterNot { it.equals(query, ignoreCase = true) }).take(6) }
        }
    }

    fun removeRecentSearch(item: String) {
        _recentSearches.update { it.filterNot { r -> r == item } }
    }

    fun selectCategory(category: HotelCategory) {
        _searchFilter.update { it.copy(selectedCategory = category) }
    }

    fun updateDates(checkIn: String, checkOut: String, nights: Int) {
        _searchFilter.update { it.copy(checkInDate = checkIn, checkOutDate = checkOut, nights = nights.coerceAtLeast(1)) }
    }

    fun updateGuestsAndRooms(adults: Int, children: Int, rooms: Int) {
        _searchFilter.update {
            it.copy(
                adults = adults.coerceIn(1, 12),
                children = children.coerceIn(0, 8),
                rooms = rooms.coerceIn(1, 6)
            )
        }
        _bookingDraft.update {
            it.copy(adults = adults.coerceIn(1, 12), children = children.coerceIn(0, 8), roomsCount = rooms.coerceIn(1, 6))
        }
    }

    fun updateSort(sortOption: SortOption) {
        _searchFilter.update { it.copy(sortOption = sortOption) }
    }

    fun updateFilters(transform: (SearchFilterState) -> SearchFilterState) {
        _searchFilter.update(transform)
    }

    fun clearAllFilters() {
        _searchFilter.update {
            SearchFilterState(
                checkInDate = it.checkInDate,
                checkOutDate = it.checkOutDate,
                nights = it.nights,
                adults = it.adults,
                children = it.children,
                rooms = it.rooms
            )
        }
    }

    // Hotel Interactions
    fun markHotelViewed(hotelId: String) {
        _recentlyViewedIds.update { ids -> (listOf(hotelId) + ids.filterNot { it == hotelId }).take(5) }
    }

    fun getHotelById(hotelId: String): Hotel =
        _hotels.value.firstOrNull { it.id == hotelId } ?: _hotels.value.first()

    fun toggleWishlist(hotelId: String) {
        _wishlistIds.update { set -> if (hotelId in set) set - hotelId else set + hotelId }
    }

    fun toggleCompare(hotelId: String) {
        _compareIds.update { list ->
            when {
                hotelId in list -> list - hotelId
                list.size >= 3 -> list.drop(1) + hotelId
                else -> list + hotelId
            }
        }
    }

    fun addHotelReview(hotelId: String, rating: Float, comment: String, stayType: String, photoTag: String?) {
        val author = _userProfile.value.fullName
        val newReview = GuestReview(
            id = "rev_${System.currentTimeMillis()}",
            authorName = author,
            rating = rating,
            date = "Just now",
            stayType = stayType,
            comment = comment.trim(),
            photoLabel = photoTag,
            helpfulCount = 1
        )
        _hotels.update { list ->
            list.map { h ->
                if (h.id == hotelId) {
                    val updatedReviews = listOf(newReview) + h.reviews
                    val newAvg = ((h.guestRating * h.reviewCount) + rating) / (h.reviewCount + 1)
                    h.copy(
                        reviews = updatedReviews,
                        reviewCount = h.reviewCount + 1,
                        guestRating = ((newAvg * 10).toInt() / 10f)
                    )
                } else h
            }
        }
    }

    // Booking Flow
    fun startBookingForHotel(hotelId: String, roomId: String? = null) {
        val hotel = getHotelById(hotelId)
        val room = hotel.rooms.firstOrNull { it.id == roomId } ?: hotel.rooms.first()
        val filter = _searchFilter.value
        val profile = _userProfile.value
        _bookingDraft.update {
            it.copy(
                hotelId = hotel.id,
                roomId = room.id,
                roomsCount = filter.rooms,
                adults = filter.adults,
                children = filter.children,
                guestName = profile.fullName,
                guestPhone = profile.phone,
                guestEmail = profile.email
            )
        }
        _paymentState.value = PaymentUiState.Idle
    }

    fun selectRoomForDraft(roomId: String, mealPlan: MealPlan, roomsCount: Int) {
        _bookingDraft.update {
            it.copy(roomId = roomId, mealPlan = mealPlan, roomsCount = roomsCount.coerceIn(1, 5))
        }
    }

    fun updateGuestDetails(
        name: String,
        phone: String,
        email: String,
        adults: Int,
        children: Int,
        arrivalTime: String,
        specialRequests: String
    ) {
        _bookingDraft.update {
            it.copy(
                guestName = name,
                guestPhone = phone,
                guestEmail = email,
                adults = adults,
                children = children,
                arrivalTime = arrivalTime,
                specialRequests = specialRequests
            )
        }
    }

    fun applyCoupon(coupon: CouponOffer?) {
        _bookingDraft.update { it.copy(appliedCoupon = coupon) }
    }

    fun applyCouponCode(code: String): String? {
        val match = SampleCatalog.coupons.firstOrNull { it.code.equals(code.trim(), ignoreCase = true) }
            ?: return "Invalid coupon code. Try STAYFIRST or WEEKEND25."
        val breakdown = computePriceBreakdown()
        if (breakdown.roomSubtotal + breakdown.mealTotal < match.minBookingAmount) {
            return "Minimum booking of ₹${match.minBookingAmount} required for ${match.code}."
        }
        _bookingDraft.update { it.copy(appliedCoupon = match) }
        return null
    }

    fun toggleLoyaltyPoints(enabled: Boolean) {
        _bookingDraft.update { it.copy(useLoyaltyPoints = enabled) }
    }

    fun selectPaymentMethod(method: PaymentMethod) {
        _bookingDraft.update { it.copy(selectedPaymentMethod = method) }
    }

    fun setSimulatePaymentFailure(fail: Boolean) {
        _simulatePaymentFailure.value = fail
    }

    data class PriceBreakdown(
        val roomSubtotal: Int,
        val mealTotal: Int,
        val taxes: Int,
        val couponDiscount: Int,
        val loyaltyDiscount: Int,
        val finalPayable: Int
    )

    fun computePriceBreakdown(): PriceBreakdown {
        val draft = _bookingDraft.value
        val filter = _searchFilter.value
        val hotel = getHotelById(draft.hotelId)
        val room = hotel.rooms.firstOrNull { it.id == draft.roomId } ?: hotel.rooms.first()
        val nights = filter.nights.coerceAtLeast(1)

        val roomSubtotal = room.pricePerNight * nights * draft.roomsCount
        val mealTotal = draft.mealPlan.extraPerNight * nights * draft.roomsCount
        val baseTotal = roomSubtotal + mealTotal
        val taxes = (baseTotal * 0.12).toInt()

        val coupon = draft.appliedCoupon
        val couponDiscount = if (coupon != null && baseTotal >= coupon.minBookingAmount) {
            min((baseTotal * coupon.discountPercent) / 100, coupon.maxDiscount)
        } else 0

        val loyaltyAvailable = min(_userProfile.value.loyaltyPoints / 2, 1000)
        val loyaltyDiscount = if (draft.useLoyaltyPoints) min(loyaltyAvailable, (baseTotal + taxes - couponDiscount).coerceAtLeast(0)) else 0

        val finalPayable = (baseTotal + taxes - couponDiscount - loyaltyDiscount).coerceAtLeast(499)
        return PriceBreakdown(roomSubtotal, mealTotal, taxes, couponDiscount, loyaltyDiscount, finalPayable)
    }

    fun processPayment() {
        if (_paymentState.value is PaymentUiState.Processing) return
        _paymentState.value = PaymentUiState.Processing
        viewModelScope.launch {
            delay(1300)
            if (_simulatePaymentFailure.value) {
                _paymentState.value = PaymentUiState.Failed(
                    "Bank gateway timed out or declined the test transaction. Please retry or switch payment method."
                )
            } else {
                val draft = _bookingDraft.value
                val filter = _searchFilter.value
                val hotel = getHotelById(draft.hotelId)
                val room = hotel.rooms.firstOrNull { it.id == draft.roomId } ?: hotel.rooms.first()
                val price = computePriceBreakdown()
                val newId = "STE-${Random.nextInt(100000, 999999)}"
                val confirmed = BookingRecord(
                    bookingId = newId,
                    hotelId = hotel.id,
                    hotelName = hotel.name,
                    hotelAddress = hotel.fullAddress,
                    hotelImage = hotel.galleryImages.first(),
                    roomName = room.name,
                    mealPlan = draft.mealPlan,
                    checkInDate = filter.checkInDate,
                    checkOutDate = filter.checkOutDate,
                    nights = filter.nights,
                    roomsCount = draft.roomsCount,
                    adults = draft.adults,
                    children = draft.children,
                    guestName = draft.guestName,
                    guestPhone = draft.guestPhone,
                    guestEmail = draft.guestEmail,
                    arrivalTime = draft.arrivalTime,
                    specialRequests = draft.specialRequests.ifBlank { "Standard room preferences" },
                    roomSubtotal = price.roomSubtotal,
                    mealTotal = price.mealTotal,
                    taxes = price.taxes,
                    discountAmount = price.couponDiscount,
                    loyaltyUsed = price.loyaltyDiscount,
                    finalPaid = price.finalPayable,
                    paymentMethod = draft.selectedPaymentMethod.label,
                    paymentStatus = "Paid",
                    status = BookingStatus.UPCOMING,
                    couponCode = draft.appliedCoupon?.code,
                    contactPhone = hotel.contactPhone
                )
                _bookings.update { listOf(confirmed) + it }
                _lastConfirmedBooking.value = confirmed
                _notifications.update {
                    listOf(
                        AppNotification(
                            id = "n_${System.currentTimeMillis()}",
                            title = "Booking Confirmed: ${hotel.name}",
                            body = "Reservation #$newId confirmed for ${filter.checkInDate} - ${filter.checkOutDate}.",
                            timeAgo = "Just now",
                            category = NotificationCategory.BOOKING,
                            isUnread = true,
                            linkedBookingId = newId
                        )
                    ) + it
                }
                _userProfile.update {
                    val earned = (price.finalPayable / 50).coerceAtLeast(50)
                    val spent = if (draft.useLoyaltyPoints) price.loyaltyDiscount * 2 else 0
                    it.copy(loyaltyPoints = (it.loyaltyPoints - spent + earned).coerceAtLeast(0))
                }
                _paymentState.value = PaymentUiState.Success(newId)
            }
        }
    }

    fun resetPaymentState() {
        _paymentState.value = PaymentUiState.Idle
    }

    // Bookings Management
    fun getBookingById(bookingId: String): BookingRecord? =
        _bookings.value.firstOrNull { it.bookingId == bookingId }

    fun cancelBooking(bookingId: String) {
        _bookings.update { list ->
            list.map { b ->
                if (b.bookingId == bookingId) {
                    b.copy(status = BookingStatus.CANCELLED, paymentStatus = "Refund Initiated")
                } else b
            }
        }
        _notifications.update {
            listOf(
                AppNotification(
                    id = "n_${System.currentTimeMillis()}",
                    title = "Booking Cancelled #$bookingId",
                    body = "Refund has been initiated to your original payment method.",
                    timeAgo = "Just now",
                    category = NotificationCategory.CANCELLATION,
                    isUnread = true,
                    linkedBookingId = bookingId
                )
            ) + it
        }
    }

    fun modifyBooking(bookingId: String, checkIn: String, checkOut: String, adults: Int, specialRequest: String) {
        _bookings.update { list ->
            list.map { b ->
                if (b.bookingId == bookingId) {
                    b.copy(checkInDate = checkIn, checkOutDate = checkOut, adults = adults, specialRequests = specialRequest)
                } else b
            }
        }
    }

    // Notifications
    fun markNotificationRead(id: String) {
        _notifications.update { list -> list.map { if (it.id == id) it.copy(isUnread = false) else it } }
    }

    fun markAllNotificationsRead() {
        _notifications.update { list -> list.map { it.copy(isUnread = false) } }
    }

    fun clearAllNotifications() {
        _notifications.value = emptyList()
    }

    fun restoreSampleNotifications() {
        _notifications.value = SampleCatalog.initialNotifications
    }

    // Profile & Settings
    fun updateProfile(fullName: String, email: String, phone: String, avatarIndex: Int, customPhotoUri: String?) {
        _userProfile.update {
            it.copy(
                fullName = fullName.trim().ifBlank { it.fullName },
                email = email.trim().ifBlank { it.email },
                phone = phone.trim().ifBlank { it.phone },
                avatarIndex = avatarIndex,
                customPhotoUri = customPhotoUri
            )
        }
    }

    fun setLanguage(lang: String) { _appLanguage.value = lang }
    fun setPushNotif(enabled: Boolean) { _pushNotifEnabled.value = enabled }
    fun setPromoNotif(enabled: Boolean) { _promoNotifEnabled.value = enabled }
    fun setLocationPrivacy(enabled: Boolean) { _locationPrivacyEnabled.value = enabled }
    fun setOfflineSimulated(offline: Boolean) { _isOfflineSimulated.value = offline }

    // Support
    fun sendChatMessage(text: String) {
        if (text.isBlank()) return
        val userMsg = ChatMessage("u_${System.currentTimeMillis()}", text.trim(), true, "Now")
        _chatMessages.update { it + userMsg }
        viewModelScope.launch {
            delay(600)
            val reply = when {
                text.contains("cancel", true) || text.contains("refund", true) ->
                    "You can cancel directly from My Bookings. Eligible free-cancellation bookings receive an instant UPI/Wallet refund within 2 hours."
                text.contains("check", true) || text.contains("early", true) ->
                    "We've noted your check-in timing request! Early check-in is complimentary subject to room readiness at the hotel."
                text.contains("payment", true) || text.contains("upi", true) ->
                    "If any UPI or card amount was debited on a failed booking, it automatically reverses within 24–48 hours."
                else ->
                    "Thanks for reaching out! A Bliss Stays Priority Specialist has reviewed your query and is ready to assist you 24/7."
            }
            _chatMessages.update { it + ChatMessage("b_${System.currentTimeMillis()}", reply, false, "Now") }
        }
    }

    fun raiseSupportTicket(subject: String, category: String) {
        val newTicket = SupportTicket(
            ticketId = "TCK-${Random.nextInt(4000, 9999)}",
            subject = subject.trim().ifBlank { "General Stay Inquiry" },
            category = category,
            status = "Open",
            updatedAt = "Just now"
        )
        _supportTickets.update { listOf(newTicket) + it }
    }
}
