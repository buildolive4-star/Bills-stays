package com.example.data

import androidx.annotation.DrawableRes

enum class HotelCategory(val label: String) {
    ALL("All Stays"),
    BUDGET("Budget Hotels"),
    LUXURY("Luxury Hotels"),
    COUPLE("Couple Friendly"),
    FAMILY("Family Hotels"),
    RESORT("Resorts"),
    APARTMENT("Apartments"),
    VILLA("Villas"),
    BUSINESS("Business Hotels")
}

enum class SortOption(val label: String) {
    RECOMMENDED("Recommended"),
    PRICE_LOW_HIGH("Price: Low to High"),
    PRICE_HIGH_LOW("Price: High to Low"),
    HIGHEST_RATED("Highest Rated"),
    MOST_POPULAR("Most Popular")
}

enum class BookingStatus(val label: String) {
    UPCOMING("Upcoming"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled")
}

enum class MealPlan(val label: String, val extraPerNight: Int) {
    ROOM_ONLY("Room Only", 0),
    BREAKFAST("Breakfast Included", 499),
    HALF_BOARD("Breakfast & Dinner", 1199)
}

enum class NotificationCategory(val label: String) {
    ALL("All"),
    BOOKING("Booking Updates"),
    PAYMENT("Payment Updates"),
    OFFER("Special Offers"),
    PROMO("Promotions"),
    CANCELLATION("Cancellations"),
    REMINDER("Check-in Reminders")
}

enum class PaymentMethod(val label: String, val subtitle: String, val group: String) {
    UPI("UPI ID", "Pay via any UPI app", "UPI"),
    GOOGLE_PAY("Google Pay", "Instant 1-tap UPI", "UPI"),
    PHONEPE("PhonePe", "Fast & secure UPI", "UPI"),
    PAYTM("Paytm UPI", "UPI & Paytm balance", "UPI"),
    DEBIT_CARD("Debit Card", "Visa, Mastercard, RuPay", "Cards"),
    CREDIT_CARD("Credit Card", "Earn reward points & EMI", "Cards"),
    NET_BANKING("Net Banking", "HDFC, ICICI, SBI, Axis & more", "Banking"),
    WALLET("Bliss Stays Wallet", "Available balance: ₹4,250", "Wallets")
}

data class RoomOption(
    val id: String,
    val name: String,
    @DrawableRes val imageRes: Int,
    val bedType: String,
    val maxGuests: Int,
    val roomSizeSqFt: Int,
    val hasAc: Boolean,
    val bathroomDetails: String,
    val facilities: List<String>,
    val cancellationPolicy: String,
    val pricePerNight: Int,
    val originalPricePerNight: Int,
    val roomsLeft: Int
)

data class GuestReview(
    val id: String,
    val authorName: String,
    val rating: Float,
    val date: String,
    val stayType: String,
    val comment: String,
    val photoLabel: String? = null,
    val helpfulCount: Int = 4
)

data class NearbyAttraction(
    val name: String,
    val distance: String
)

data class Hotel(
    val id: String,
    val name: String,
    val city: String,
    val area: String,
    val fullAddress: String,
    val starRating: Int,
    val guestRating: Float,
    val reviewCount: Int,
    val startingPrice: Int,
    val originalPrice: Int,
    val discountPercent: Int,
    val category: HotelCategory,
    val tags: List<HotelCategory>,
    val amenities: List<String>,
    val hasAc: Boolean,
    val hasFreeWifi: Boolean,
    val hasPool: Boolean,
    val hasParking: Boolean,
    val hasBreakfast: Boolean,
    val isCoupleFriendly: Boolean,
    val isFamilyFriendly: Boolean,
    val hasFreeCancellation: Boolean,
    val distanceFromCenter: String,
    val checkInTime: String,
    val checkOutTime: String,
    val description: String,
    val highlights: List<String>,
    val rules: List<String>,
    val cancellationPolicy: String,
    val contactPhone: String,
    val contactEmail: String,
    val mapXFraction: Float,
    val mapYFraction: Float,
    @DrawableRes val galleryImages: List<Int>,
    val rooms: List<RoomOption>,
    val reviews: List<GuestReview>,
    val nearbyAttractions: List<NearbyAttraction>,
    val isRecommended: Boolean = false,
    val isNearUser: Boolean = false,
    val isBestDeal: Boolean = false,
    val popularityScore: Int = 80
)

data class Destination(
    val id: String,
    val name: String,
    val state: String,
    val hotelCount: Int,
    val startingPrice: Int,
    val isTrending: Boolean,
    @DrawableRes val imageRes: Int
)

data class CouponOffer(
    val code: String,
    val title: String,
    val description: String,
    val discountPercent: Int,
    val maxDiscount: Int,
    val minBookingAmount: Int,
    val categoryLabel: String,
    val validity: String,
    val terms: String
)

data class BookingRecord(
    val bookingId: String,
    val hotelId: String,
    val hotelName: String,
    val hotelAddress: String,
    @DrawableRes val hotelImage: Int,
    val roomName: String,
    val mealPlan: MealPlan,
    val checkInDate: String,
    val checkOutDate: String,
    val nights: Int,
    val roomsCount: Int,
    val adults: Int,
    val children: Int,
    val guestName: String,
    val guestPhone: String,
    val guestEmail: String,
    val arrivalTime: String,
    val specialRequests: String,
    val roomSubtotal: Int,
    val mealTotal: Int,
    val taxes: Int,
    val discountAmount: Int,
    val loyaltyUsed: Int,
    val finalPaid: Int,
    val paymentMethod: String,
    val paymentStatus: String,
    val status: BookingStatus,
    val couponCode: String? = null,
    val contactPhone: String = "+91 80 4568 9200"
)

data class AppNotification(
    val id: String,
    val title: String,
    val body: String,
    val timeAgo: String,
    val category: NotificationCategory,
    val isUnread: Boolean = true,
    val linkedBookingId: String? = null
)

data class SupportTicket(
    val ticketId: String,
    val subject: String,
    val category: String,
    val status: String,
    val updatedAt: String
)

data class ChatMessage(
    val id: String,
    val text: String,
    val isFromUser: Boolean,
    val time: String
)

data class UserProfile(
    val fullName: String = "Aarav Sharma",
    val email: String = "aarav.sharma@blissstays.in",
    val phone: String = "+91 98765 43210",
    val avatarIndex: Int = 0,
    val customPhotoUri: String? = null,
    val loyaltyPoints: Int = 2450,
    val tierName: String = "Bliss Gold",
    val referralCode: String = "AARAV500"
)

data class SearchFilterState(
    val query: String = "",
    val selectedCity: String = "Goa",
    val checkInDate: String = "14 Jan 2027",
    val checkOutDate: String = "16 Jan 2027",
    val nights: Int = 2,
    val adults: Int = 2,
    val children: Int = 0,
    val rooms: Int = 1,
    val selectedCategory: HotelCategory = HotelCategory.ALL,
    val sortOption: SortOption = SortOption.RECOMMENDED,
    val minPrice: Int = 1000,
    val maxPrice: Int = 20000,
    val minStarRating: Int = 0,
    val filterAcOnly: Boolean = false,
    val filterFreeWifi: Boolean = false,
    val filterPool: Boolean = false,
    val filterParking: Boolean = false,
    val filterBreakfast: Boolean = false,
    val filterCoupleFriendly: Boolean = false,
    val filterFamilyFriendly: Boolean = false,
    val filterFreeCancellation: Boolean = false
)
