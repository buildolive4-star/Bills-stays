package com.example.ui

import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.HotelCategory
import com.example.ui.screens.*
import com.example.ui.theme.NavyContainer
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.OrangeAccent

object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val LOGIN = "login"
    const val OTP = "otp/{phone}"
    const val SIGNUP = "signup"
    const val FORGOT_PASSWORD = "forgot_password"

    const val HOME = "home"
    const val EXPLORE = "explore"
    const val BOOKINGS = "bookings"
    const val WISHLIST = "wishlist"
    const val PROFILE = "profile"

    const val LOCATION_SEARCH = "location_search"
    const val MAP_VIEW = "map_view?hotelId={hotelId}"
    const val HOTEL_DETAILS = "hotel_details/{hotelId}"
    const val ROOM_SELECTION = "room_selection/{hotelId}"
    const val BOOKING_DETAILS = "booking_details"
    const val COUPONS = "coupons"
    const val PAYMENT = "payment"
    const val BOOKING_CONFIRMATION = "booking_confirmation"
    const val BOOKED_DETAILS = "booked_details/{bookingId}"
    const val NOTIFICATIONS = "notifications"
    const val EDIT_PROFILE = "edit_profile"
    const val REVIEWS = "reviews/{hotelId}"
    const val SUPPORT = "support"
    const val SETTINGS = "settings"
    const val COMPARE = "compare"
    const val REWARDS = "rewards"
    const val SAVED_PAYMENTS = "saved_payments"
    const val MY_REVIEWS = "my_reviews"
}

private data class BottomNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val bottomNavItems = listOf(
    BottomNavItem(Routes.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    BottomNavItem(Routes.EXPLORE, "Explore", Icons.Filled.Explore, Icons.Outlined.Explore),
    BottomNavItem(Routes.BOOKINGS, "Bookings", Icons.Filled.Luggage, Icons.Outlined.Luggage),
    BottomNavItem(Routes.WISHLIST, "Wishlist", Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder),
    BottomNavItem(Routes.PROFILE, "Profile", Icons.Filled.Person, Icons.Outlined.Person)
)

@Composable
fun StayEaseApp(viewModel: StayEaseViewModel = viewModel()) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val bottomBarRoutes = setOf(Routes.HOME, Routes.EXPLORE, Routes.BOOKINGS, Routes.WISHLIST, Routes.PROFILE)
    val showBottomBar = currentRoute in bottomBarRoutes

    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val searchFilter by viewModel.searchFilter.collectAsStateWithLifecycle()
    val recentSearches by viewModel.recentSearches.collectAsStateWithLifecycle()
    val allHotels by viewModel.hotels.collectAsStateWithLifecycle()
    val filteredHotels by viewModel.filteredHotels.collectAsStateWithLifecycle()
    val wishlistIds by viewModel.wishlistIds.collectAsStateWithLifecycle()
    val compareIds by viewModel.compareIds.collectAsStateWithLifecycle()
    val recentlyViewedIds by viewModel.recentlyViewedIds.collectAsStateWithLifecycle()
    val bookings by viewModel.bookings.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val supportTickets by viewModel.supportTickets.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val bookingDraft by viewModel.bookingDraft.collectAsStateWithLifecycle()
    val paymentState by viewModel.paymentState.collectAsStateWithLifecycle()
    val simulateFailure by viewModel.simulatePaymentFailure.collectAsStateWithLifecycle()
    val lastConfirmedBooking by viewModel.lastConfirmedBooking.collectAsStateWithLifecycle()
    val isOffline by viewModel.isOfflineSimulated.collectAsStateWithLifecycle()
    val appLanguage by viewModel.appLanguage.collectAsStateWithLifecycle()
    val pushNotif by viewModel.pushNotifEnabled.collectAsStateWithLifecycle()
    val promoNotif by viewModel.promoNotifEnabled.collectAsStateWithLifecycle()
    val locationPrivacy by viewModel.locationPrivacyEnabled.collectAsStateWithLifecycle()

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp
                ) {
                    bottomNavItems.forEach { item ->
                        val selected = backStackEntry?.destination?.hierarchy?.any { it.route == item.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(Routes.HOME) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label
                                )
                            },
                            label = {
                                Text(
                                    text = item.label,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = OrangeAccent,
                                selectedTextColor = NavyDeep,
                                indicatorColor = NavyContainer
                            ),
                            modifier = Modifier.testTag("bottom_nav_${item.route}")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = if (showBottomBar) innerPadding.calculateBottomPadding() else 0.dp)
        ) {
            NavHost(
                navController = navController,
                startDestination = Routes.SPLASH
            ) {
                composable(Routes.SPLASH) {
                    SplashScreen(
                        onFinished = {
                            navController.navigate(Routes.ONBOARDING) {
                                popUpTo(Routes.SPLASH) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Routes.ONBOARDING) {
                    OnboardingScreen(
                        onComplete = {
                            navController.navigate(Routes.LOGIN) {
                                popUpTo(Routes.ONBOARDING) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Routes.LOGIN) {
                    LoginScreen(
                        onSendOtp = { phone ->
                            navController.navigate("otp/${Uri.encode(phone)}")
                        },
                        onEmailLogin = { email ->
                            viewModel.loginSuccess(email = email)
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.LOGIN) { inclusive = true }
                            }
                        },
                        onGoogleLogin = {
                            viewModel.loginSuccess(name = "Aarav Sharma", email = "aarav.sharma@gmail.com")
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.LOGIN) { inclusive = true }
                            }
                        },
                        onOpenSignUp = { navController.navigate(Routes.SIGNUP) },
                        onOpenForgotPassword = { navController.navigate(Routes.FORGOT_PASSWORD) }
                    )
                }

                composable(
                    route = Routes.OTP,
                    arguments = listOf(navArgument("phone") { type = NavType.StringType })
                ) { entry ->
                    val phone = entry.arguments?.getString("phone") ?: "+91 98765 43210"
                    OtpVerificationScreen(
                        phoneNumber = phone,
                        onBack = { navController.popBackStack() },
                        onVerified = {
                            viewModel.loginSuccess(phone = phone)
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.LOGIN) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Routes.SIGNUP) {
                    SignUpScreen(
                        onBack = { navController.popBackStack() },
                        onCreateAccount = { name, email, phone ->
                            viewModel.loginSuccess(name = name, email = email, phone = phone)
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.LOGIN) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Routes.FORGOT_PASSWORD) {
                    ForgotPasswordScreen(onBack = { navController.popBackStack() })
                }

                composable(Routes.HOME) {
                    HomeScreen(
                        userProfile = userProfile,
                        searchFilter = searchFilter,
                        hotels = allHotels,
                        wishlistIds = wishlistIds,
                        recentlyViewedIds = recentlyViewedIds,
                        compareCount = compareIds.size,
                        unreadNotifications = notifications.count { it.isUnread },
                        isOffline = isOffline,
                        onRetryOnline = { viewModel.setOfflineSimulated(false) },
                        onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                        onOpenLocationSearch = { navController.navigate(Routes.LOCATION_SEARCH) },
                        onSearchHotels = { navController.navigate(Routes.EXPLORE) },
                        onSelectCategory = { cat ->
                            viewModel.selectCategory(cat)
                            viewModel.updateSearchQuery("", false)
                            navController.navigate(Routes.EXPLORE)
                        },
                        onSelectDestination = { city ->
                            viewModel.selectCategory(HotelCategory.ALL)
                            viewModel.updateSearchQuery(city, addRecent = true)
                            navController.navigate(Routes.EXPLORE)
                        },
                        onOpenHotelDetails = { hotelId ->
                            viewModel.markHotelViewed(hotelId)
                            navController.navigate("hotel_details/$hotelId")
                        },
                        onToggleWishlist = viewModel::toggleWishlist,
                        onOpenOffers = { navController.navigate(Routes.COUPONS) },
                        onOpenCompare = { navController.navigate(Routes.COMPARE) },
                        onOpenRewards = { navController.navigate(Routes.REWARDS) },
                        onUpdateDates = viewModel::updateDates,
                        onUpdateGuestsRooms = viewModel::updateGuestsAndRooms
                    )
                }

                composable(Routes.LOCATION_SEARCH) {
                    LocationSearchScreen(
                        currentQuery = searchFilter.query,
                        recentSearches = recentSearches,
                        hotels = allHotels,
                        onBack = { navController.popBackStack() },
                        onSelectLocation = { location ->
                            viewModel.updateSearchQuery(location, addRecent = true)
                            navController.navigate(Routes.EXPLORE) {
                                popUpTo(Routes.LOCATION_SEARCH) { inclusive = true }
                            }
                        },
                        onRemoveRecent = viewModel::removeRecentSearch,
                        onOpenMapSelection = { navController.navigate("map_view") }
                    )
                }

                composable(Routes.EXPLORE) {
                    SearchResultsScreen(
                        hotels = filteredHotels,
                        filterState = searchFilter,
                        wishlistIds = wishlistIds,
                        compareIds = compareIds,
                        isOffline = isOffline,
                        onRetryOnline = { viewModel.setOfflineSimulated(false) },
                        onBack = null,
                        onOpenLocationSearch = { navController.navigate(Routes.LOCATION_SEARCH) },
                        onOpenMapView = { navController.navigate("map_view") },
                        onOpenCompare = { navController.navigate(Routes.COMPARE) },
                        onOpenHotelDetails = { hotelId ->
                            viewModel.markHotelViewed(hotelId)
                            navController.navigate("hotel_details/$hotelId")
                        },
                        onToggleWishlist = viewModel::toggleWishlist,
                        onToggleCompare = viewModel::toggleCompare,
                        onSortChange = viewModel::updateSort,
                        onUpdateFilters = viewModel::updateFilters,
                        onClearFilters = viewModel::clearAllFilters
                    )
                }

                composable(
                    route = Routes.MAP_VIEW,
                    arguments = listOf(navArgument("hotelId") { nullable = true; defaultValue = null })
                ) { entry ->
                    val focusId = entry.arguments?.getString("hotelId")
                    MapViewScreen(
                        hotels = filteredHotels.ifEmpty { allHotels },
                        initialSelectedHotelId = focusId,
                        wishlistIds = wishlistIds,
                        onBackToList = { navController.popBackStack() },
                        onOpenHotelDetails = { hotelId ->
                            viewModel.markHotelViewed(hotelId)
                            navController.navigate("hotel_details/$hotelId")
                        },
                        onToggleWishlist = viewModel::toggleWishlist
                    )
                }

                composable(
                    route = Routes.HOTEL_DETAILS,
                    arguments = listOf(navArgument("hotelId") { type = NavType.StringType })
                ) { entry ->
                    val hotelId = entry.arguments?.getString("hotelId") ?: "h1"
                    val hotel = viewModel.getHotelById(hotelId)
                    HotelDetailsScreen(
                        hotel = hotel,
                        filterState = searchFilter,
                        isWishlisted = hotel.id in wishlistIds,
                        isCompared = hotel.id in compareIds,
                        onBack = { navController.popBackStack() },
                        onToggleWishlist = { viewModel.toggleWishlist(hotel.id) },
                        onToggleCompare = { viewModel.toggleCompare(hotel.id) },
                        onSelectDates = viewModel::updateDates,
                        onOpenRoomSelection = {
                            viewModel.startBookingForHotel(hotel.id)
                            navController.navigate("room_selection/${hotel.id}")
                        },
                        onOpenReviews = { navController.navigate("reviews/${hotel.id}") },
                        onOpenMap = { navController.navigate("map_view?hotelId=${hotel.id}") },
                        onBookNow = {
                            viewModel.startBookingForHotel(hotel.id)
                            navController.navigate("room_selection/${hotel.id}")
                        }
                    )
                }

                composable(
                    route = Routes.ROOM_SELECTION,
                    arguments = listOf(navArgument("hotelId") { type = NavType.StringType })
                ) { entry ->
                    val hotelId = entry.arguments?.getString("hotelId") ?: "h1"
                    val hotel = viewModel.getHotelById(hotelId)
                    RoomSelectionScreen(
                        hotel = hotel,
                        initialRoomId = bookingDraft.roomId,
                        initialMealPlan = bookingDraft.mealPlan,
                        initialRoomsCount = bookingDraft.roomsCount,
                        nights = searchFilter.nights,
                        onBack = { navController.popBackStack() },
                        onSelectRoomAndContinue = { roomId, mealPlan, roomsCount ->
                            viewModel.selectRoomForDraft(roomId, mealPlan, roomsCount)
                            navController.navigate(Routes.BOOKING_DETAILS)
                        }
                    )
                }

                composable(Routes.BOOKING_DETAILS) {
                    val hotel = viewModel.getHotelById(bookingDraft.hotelId)
                    val breakdown = viewModel.computePriceBreakdown()
                    BookingDetailsScreen(
                        hotel = hotel,
                        draft = bookingDraft,
                        filterState = searchFilter,
                        userProfile = userProfile,
                        priceBreakdown = breakdown,
                        onBack = { navController.popBackStack() },
                        onOpenCoupons = { navController.navigate(Routes.COUPONS) },
                        onRemoveCoupon = { viewModel.applyCoupon(null) },
                        onToggleLoyalty = viewModel::toggleLoyaltyPoints,
                        onUpdateGuest = viewModel::updateGuestDetails,
                        onProceedToPayment = {
                            viewModel.resetPaymentState()
                            navController.navigate(Routes.PAYMENT)
                        }
                    )
                }

                composable(Routes.COUPONS) {
                    val breakdown = viewModel.computePriceBreakdown()
                    CouponsOffersScreen(
                        appliedCoupon = bookingDraft.appliedCoupon,
                        currentSubtotal = breakdown.roomSubtotal + breakdown.mealTotal,
                        onBack = { navController.popBackStack() },
                        onApplyCoupon = viewModel::applyCoupon,
                        onApplyManualCode = viewModel::applyCouponCode
                    )
                }

                composable(Routes.PAYMENT) {
                    val breakdown = viewModel.computePriceBreakdown()
                    PaymentScreen(
                        draft = bookingDraft,
                        priceBreakdown = breakdown,
                        paymentState = paymentState,
                        simulateFailure = simulateFailure,
                        onBack = { navController.popBackStack() },
                        onSelectMethod = viewModel::selectPaymentMethod,
                        onToggleSimulateFailure = viewModel::setSimulatePaymentFailure,
                        onPayNow = viewModel::processPayment,
                        onResetPaymentState = viewModel::resetPaymentState,
                        onPaymentSuccess = { _ ->
                            navController.navigate(Routes.BOOKING_CONFIRMATION) {
                                popUpTo(Routes.HOME)
                            }
                        }
                    )
                }

                composable(Routes.BOOKING_CONFIRMATION) {
                    val confirmed = lastConfirmedBooking ?: bookings.first()
                    BookingConfirmationScreen(
                        booking = confirmed,
                        onViewBooking = { id -> navController.navigate("booked_details/$id") },
                        onBackHome = {
                            navController.navigate(Routes.HOME) {
                                popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Routes.BOOKINGS) {
                    MyBookingsScreen(
                        bookings = bookings,
                        onExploreHotels = { navController.navigate(Routes.EXPLORE) },
                        onViewBookingDetails = { id -> navController.navigate("booked_details/$id") },
                        onCancelBooking = viewModel::cancelBooking,
                        onWriteReview = { hotelId -> navController.navigate("reviews/$hotelId") }
                    )
                }

                composable(
                    route = Routes.BOOKED_DETAILS,
                    arguments = listOf(navArgument("bookingId") { type = NavType.StringType })
                ) { entry ->
                    val bookingId = entry.arguments?.getString("bookingId") ?: ""
                    val booking = viewModel.getBookingById(bookingId) ?: bookings.first()
                    BookedDetailsScreen(
                        booking = booking,
                        onBack = { navController.popBackStack() },
                        onNavigateToHotelMap = { hotelId -> navController.navigate("map_view?hotelId=$hotelId") },
                        onContactSupport = { navController.navigate(Routes.SUPPORT) },
                        onCancelBooking = viewModel::cancelBooking,
                        onModifyBooking = viewModel::modifyBooking
                    )
                }

                composable(Routes.WISHLIST) {
                    val wishlistedHotels = allHotels.filter { it.id in wishlistIds }
                    WishlistScreen(
                        wishlistedHotels = wishlistedHotels,
                        onExploreHotels = { navController.navigate(Routes.EXPLORE) },
                        onOpenHotelDetails = { hotelId ->
                            viewModel.markHotelViewed(hotelId)
                            navController.navigate("hotel_details/$hotelId")
                        },
                        onRemoveFromWishlist = viewModel::toggleWishlist,
                        onBookNow = { hotelId ->
                            viewModel.startBookingForHotel(hotelId)
                            navController.navigate("room_selection/$hotelId")
                        }
                    )
                }

                composable(Routes.NOTIFICATIONS) {
                    NotificationsScreen(
                        notifications = notifications,
                        onBack = { navController.popBackStack() },
                        onMarkRead = viewModel::markNotificationRead,
                        onMarkAllRead = viewModel::markAllNotificationsRead,
                        onClearAll = viewModel::clearAllNotifications,
                        onRestoreSample = viewModel::restoreSampleNotifications,
                        onOpenBooking = { bookingId -> navController.navigate("booked_details/$bookingId") },
                        onOpenOffers = { navController.navigate(Routes.COUPONS) }
                    )
                }

                composable(Routes.PROFILE) {
                    ProfileScreen(
                        userProfile = userProfile,
                        bookingsCount = bookings.size,
                        wishlistCount = wishlistIds.size,
                        onEditProfile = { navController.navigate(Routes.EDIT_PROFILE) },
                        onOpenBookings = { navController.navigate(Routes.BOOKINGS) },
                        onOpenWishlist = { navController.navigate(Routes.WISHLIST) },
                        onOpenSavedPayments = { navController.navigate(Routes.SAVED_PAYMENTS) },
                        onOpenMyReviews = { navController.navigate(Routes.MY_REVIEWS) },
                        onOpenRewards = { navController.navigate(Routes.REWARDS) },
                        onOpenCompare = { navController.navigate(Routes.COMPARE) },
                        onOpenSupport = { navController.navigate(Routes.SUPPORT) },
                        onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                        onLogout = {
                            viewModel.logout()
                            navController.navigate(Routes.LOGIN) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Routes.EDIT_PROFILE) {
                    EditProfileScreen(
                        userProfile = userProfile,
                        onBack = { navController.popBackStack() },
                        onSave = viewModel::updateProfile
                    )
                }

                composable(
                    route = Routes.REVIEWS,
                    arguments = listOf(navArgument("hotelId") { type = NavType.StringType })
                ) { entry ->
                    val hotelId = entry.arguments?.getString("hotelId") ?: "h1"
                    val hotel = viewModel.getHotelById(hotelId)
                    ReviewsScreen(
                        hotel = hotel,
                        onBack = { navController.popBackStack() },
                        onSubmitReview = { stars, comment, stayType, photoTag ->
                            viewModel.addHotelReview(hotel.id, stars, comment, stayType, photoTag)
                        }
                    )
                }

                composable(Routes.SUPPORT) {
                    SupportScreen(
                        tickets = supportTickets,
                        chatMessages = chatMessages,
                        onBack = { navController.popBackStack() },
                        onSendChat = viewModel::sendChatMessage,
                        onRaiseTicket = viewModel::raiseSupportTicket
                    )
                }

                composable(Routes.SETTINGS) {
                    SettingsScreen(
                        language = appLanguage,
                        pushEnabled = pushNotif,
                        promoEnabled = promoNotif,
                        locationPrivacy = locationPrivacy,
                        offlineSimulated = isOffline,
                        onBack = { navController.popBackStack() },
                        onLanguageChange = viewModel::setLanguage,
                        onPushChange = viewModel::setPushNotif,
                        onPromoChange = viewModel::setPromoNotif,
                        onLocationPrivacyChange = viewModel::setLocationPrivacy,
                        onOfflineChange = viewModel::setOfflineSimulated,
                        onLogout = {
                            viewModel.logout()
                            navController.navigate(Routes.LOGIN) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Routes.COMPARE) {
                    val comparedHotels = allHotels.filter { it.id in compareIds }
                    CompareHotelsScreen(
                        comparedHotels = comparedHotels,
                        onBack = { navController.popBackStack() },
                        onRemoveCompare = viewModel::toggleCompare,
                        onOpenHotelDetails = { id -> navController.navigate("hotel_details/$id") }
                    )
                }

                composable(Routes.REWARDS) {
                    RewardsScreen(
                        userProfile = userProfile,
                        onBack = { navController.popBackStack() },
                        onOpenOffers = { navController.navigate(Routes.COUPONS) }
                    )
                }

                composable(Routes.SAVED_PAYMENTS) {
                    SavedPaymentsScreen(onBack = { navController.popBackStack() })
                }

                composable(Routes.MY_REVIEWS) {
                    MyReviewsScreen(
                        hotels = allHotels,
                        onBack = { navController.popBackStack() },
                        onOpenHotelReviews = { id -> navController.navigate("reviews/$id") }
                    )
                }
            }
        }
    }
}
