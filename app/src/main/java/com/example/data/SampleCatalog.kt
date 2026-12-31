package com.example.data

import com.example.R

object SampleCatalog {

    val imgResort = R.drawable.img_hotel_luxury_resort_1798682678205
    val imgSuite = R.drawable.img_hotel_boutique_suite_1798682679507
    val imgVilla = R.drawable.img_hotel_villa_pool_1798682678779
    val imgUrban = R.drawable.img_hotel_urban_room_1798682679251

    val destinations = listOf(
        Destination("d_goa", "Goa", "Coastal Paradise", 248, 2199, true, imgVilla),
        Destination("d_mumbai", "Mumbai", "Maharashtra", 412, 2499, true, imgSuite),
        Destination("d_jaipur", "Jaipur", "Rajasthan", 185, 1699, true, imgResort),
        Destination("d_udaipur", "Udaipur", "Lake City", 134, 2899, false, imgResort),
        Destination("d_bengaluru", "Bengaluru", "Karnataka", 320, 1499, false, imgUrban),
        Destination("d_manali", "Manali", "Himachal", 162, 1899, true, imgVilla)
    )

    val coupons = listOf(
        CouponOffer(
            code = "STAYFIRST",
            title = "Flat 30% OFF on First Booking",
            description = "Welcome reward for new Bliss Stays explorers on stays above ₹2,500.",
            discountPercent = 30,
            maxDiscount = 2500,
            minBookingAmount = 2500,
            categoryLabel = "First Booking",
            validity = "Valid till 31 Mar 2027",
            terms = "Applicable once per account. Valid on hotels, resorts, and villas."
        ),
        CouponOffer(
            code = "WEEKEND25",
            title = "25% OFF Weekend Escape",
            description = "Save big on Friday–Sunday resort and couple-friendly bookings.",
            discountPercent = 25,
            maxDiscount = 2000,
            minBookingAmount = 3000,
            categoryLabel = "Cashback & Deals",
            validity = "Valid every Fri–Sun",
            terms = "Cannot be combined with bank instant discounts."
        ),
        CouponOffer(
            code = "HDFC15",
            title = "15% Instant Bank Discount",
            description = "Extra 15% savings using HDFC Credit or Debit Cards.",
            discountPercent = 15,
            maxDiscount = 1800,
            minBookingAmount = 4000,
            categoryLabel = "Bank Offer",
            validity = "Valid till 28 Feb 2027",
            terms = "Minimum cart value ₹4,000. Instant deduction at checkout."
        ),
        CouponOffer(
            code = "UPI1000",
            title = "Flat 20% OFF via UPI Apps",
            description = "Pay with Google Pay, PhonePe, or Paytm UPI for instant cashback.",
            discountPercent = 20,
            maxDiscount = 1000,
            minBookingAmount = 1999,
            categoryLabel = "UPI Cashback",
            validity = "Valid all week",
            terms = "Instant discount up to ₹1,000 on UPI payments."
        ),
        CouponOffer(
            code = "COUPLE20",
            title = "20% OFF Couple Friendly Stays",
            description = "Special savings on verified couple-friendly boutique hotels.",
            discountPercent = 20,
            maxDiscount = 1500,
            minBookingAmount = 2000,
            categoryLabel = "Special Offer",
            validity = "Valid till 15 Feb 2027",
            terms = "Valid on hotels marked Couple Friendly with local ID accepted."
        )
    )

    val hotels: List<Hotel> = listOf(
        Hotel(
            id = "h1",
            name = "Azure Palms Grand Resort",
            city = "Goa",
            area = "Candolim Beach, North Goa",
            fullAddress = "Plot 14, Fort Aguada Road, Candolim, North Goa 403515",
            starRating = 5,
            guestRating = 4.8f,
            reviewCount = 1248,
            startingPrice = 6499,
            originalPrice = 9999,
            discountPercent = 35,
            category = HotelCategory.RESORT,
            tags = listOf(HotelCategory.RESORT, HotelCategory.LUXURY, HotelCategory.COUPLE, HotelCategory.FAMILY),
            amenities = listOf("Infinity Pool", "Free Wi-Fi", "Breakfast Included", "Spa & Wellness", "Beach Access", "Valet Parking", "AC"),
            hasAc = true,
            hasFreeWifi = true,
            hasPool = true,
            hasParking = true,
            hasBreakfast = true,
            isCoupleFriendly = true,
            isFamilyFriendly = true,
            hasFreeCancellation = true,
            distanceFromCenter = "0.4 km from Candolim Beach",
            checkInTime = "2:00 PM",
            checkOutTime = "11:00 AM",
            description = "An architectural beachfront sanctuary featuring twilight-lit infinity pools, oceanfront dining, and bespoke coastal suites designed for serene getaways.",
            highlights = listOf("Direct beach promenade", "24/7 Sunset Pool Bar", "Couple & family friendly", "Airport shuttle available"),
            rules = listOf("Valid Government Photo ID required at check-in", "Local IDs accepted for verified guests", "Pets allowed in Villa wing only", "Quiet hours after 11:00 PM"),
            cancellationPolicy = "Free cancellation up to 24 hours before check-in. Full refund to original payment method.",
            contactPhone = "+91 832 671 4400",
            contactEmail = "concierge@azurepalms.in",
            mapXFraction = 0.28f,
            mapYFraction = 0.34f,
            galleryImages = listOf(imgResort, imgVilla, imgSuite, imgUrban),
            rooms = listOf(
                RoomOption("r1_1", "Deluxe Garden King", imgSuite, "1 King Bed", 2, 380, true, "Rain Shower & Bathtub", listOf("Free Wi-Fi", "AC", "Smart TV", "Balcony"), "Free cancellation till 24h before check-in", 6499, 9999, 5),
                RoomOption("r1_2", "Oceanfront Infinity Suite", imgResort, "1 King Bed + Sofa", 3, 540, true, "Marble Bath & Jacuzzi", listOf("Sea View", "Free Wi-Fi", "Mini Bar", "Express Check-in"), "Free cancellation till 24h before check-in", 8999, 12999, 3),
                RoomOption("r1_3", "Private Plunge Pool Villa", imgVilla, "2 King Beds", 4, 920, true, "Open-Air Tropical Bath", listOf("Private Pool", "Butler Service", "Breakfast", "Lounge Deck"), "Free cancellation till 48h before check-in", 13499, 18500, 2)
            ),
            reviews = listOf(
                GuestReview("rev1", "Riya Kapoor", 4.9f, "2 days ago", "Couple Stay", "The twilight infinity pool and warm hospitality made our anniversary unforgettable. Check-in took barely two minutes!", "Pool Deck View", 18),
                GuestReview("rev2", "Siddharth Menon", 4.7f, "1 week ago", "Family Trip", "Spotless rooms, generous breakfast spread, and steps away from Candolim beach.", "Suite Interior", 11)
            ),
            nearbyAttractions = listOf(
                NearbyAttraction("Candolim Beach", "400 m"),
                NearbyAttraction("Fort Aguada", "2.8 km"),
                NearbyAttraction("Calangute Market", "3.5 km")
            ),
            isRecommended = true,
            isNearUser = true,
            isBestDeal = true,
            popularityScore = 98
        ),
        Hotel(
            id = "h2",
            name = "Bliss Townhouse Skyline",
            city = "Mumbai",
            area = "Bandra Kurla Complex",
            fullAddress = "G Block, Bandra Kurla Complex, Mumbai 400051",
            starRating = 4,
            guestRating = 4.6f,
            reviewCount = 864,
            startingPrice = 3499,
            originalPrice = 4999,
            discountPercent = 30,
            category = HotelCategory.BUSINESS,
            tags = listOf(HotelCategory.BUSINESS, HotelCategory.COUPLE, HotelCategory.LUXURY),
            amenities = listOf("High-Speed Wi-Fi", "AC", "Co-Working Lounge", "Breakfast", "Gym", "Parking", "24/7 Room Service"),
            hasAc = true,
            hasFreeWifi = true,
            hasPool = false,
            hasParking = true,
            hasBreakfast = true,
            isCoupleFriendly = true,
            isFamilyFriendly = true,
            hasFreeCancellation = true,
            distanceFromCenter = "0.8 km from Jio World Centre",
            checkInTime = "1:00 PM",
            checkOutTime = "11:00 AM",
            description = "Sleek urban townhouse built for modern travelers and weekend couples, featuring soundproofed city-view suites and ergonomic workspaces.",
            highlights = listOf("15 mins from Mumbai Airport", "Couple friendly check-in", "Artisan coffee bar", "Contactless key access"),
            rules = listOf("Aadhaar, Passport, or Driving License accepted", "Unmarried couples welcome", "Non-smoking rooms"),
            cancellationPolicy = "100% refundable if cancelled 12 hours prior to check-in.",
            contactPhone = "+91 22 4098 2100",
            contactEmail = "bkc@blissstays.in",
            mapXFraction = 0.62f,
            mapYFraction = 0.28f,
            galleryImages = listOf(imgSuite, imgUrban, imgResort),
            rooms = listOf(
                RoomOption("r2_1", "Townhouse Signature Queen", imgUrban, "1 Queen Bed", 2, 275, true, "Glass Walk-in Shower", listOf("Free Wi-Fi", "AC", "Work Desk", "Smart TV"), "Free cancellation till 12h before check-in", 3499, 4999, 8),
                RoomOption("r2_2", "Skyline Corner King Suite", imgSuite, "1 King Bed", 3, 410, true, "Dual Vanity & Rain Shower", listOf("City Skyline View", "Espresso Machine", "Breakfast", "Late Check-out"), "Free cancellation till 12h before check-in", 4899, 6999, 4)
            ),
            reviews = listOf(
                GuestReview("rev3", "Kabir Verma", 4.8f, "4 days ago", "Business Travel", "Fastest Wi-Fi I've had in Mumbai and the sunset skyline view from the 12th floor is unbeatable.", "City Sunset", 14)
            ),
            nearbyAttractions = listOf(
                NearbyAttraction("Jio World Drive", "800 m"),
                NearbyAttraction("Bandra Bandstand", "4.5 km"),
                NearbyAttraction("CSMIA Airport T2", "6.2 km")
            ),
            isRecommended = true,
            isNearUser = true,
            isBestDeal = false,
            popularityScore = 94
        ),
        Hotel(
            id = "h3",
            name = "Coral Cove Private Villas",
            city = "Goa",
            area = "Morjim Coastline",
            fullAddress = "Beach Lane 7, Morjim, North Goa 403512",
            starRating = 5,
            guestRating = 4.9f,
            reviewCount = 512,
            startingPrice = 8999,
            originalPrice = 12999,
            discountPercent = 31,
            category = HotelCategory.VILLA,
            tags = listOf(HotelCategory.VILLA, HotelCategory.LUXURY, HotelCategory.COUPLE, HotelCategory.RESORT),
            amenities = listOf("Private Pool", "Ocean Deck", "Free Wi-Fi", "Breakfast", "AC", "Airport Pickup", "Kitchenette"),
            hasAc = true,
            hasFreeWifi = true,
            hasPool = true,
            hasParking = true,
            hasBreakfast = true,
            isCoupleFriendly = true,
            isFamilyFriendly = true,
            hasFreeCancellation = true,
            distanceFromCenter = "150 m from Morjim Beach",
            checkInTime = "2:00 PM",
            checkOutTime = "11:30 AM",
            description = "Intimate coastal villas crafted from teak wood and local stone, each featuring a private turquoise plunge pool and panoramic Arabian Sea sunsets.",
            highlights = listOf("Private temperature-controlled plunge pool", "Floating breakfast option", "Direct turtle-nesting beach trail"),
            rules = listOf("Valid ID for all adult guests", "Pool deck safe for families", "No loud outdoor music post 10 PM"),
            cancellationPolicy = "Free cancellation up to 48 hours before arrival.",
            contactPhone = "+91 832 224 8900",
            contactEmail = "stay@coralcove.in",
            mapXFraction = 0.45f,
            mapYFraction = 0.56f,
            galleryImages = listOf(imgVilla, imgResort, imgSuite),
            rooms = listOf(
                RoomOption("r3_1", "Lagoon Pool 1BHK Villa", imgVilla, "1 King Bed", 2, 680, true, "Indoor-Outdoor Rain Bath", listOf("Private Pool", "Sun Loungers", "Free Wi-Fi", "Breakfast"), "Free cancellation till 48h prior", 8999, 12999, 2),
                RoomOption("r3_2", "Grand Horizon 2BHK Villa", imgResort, "2 King Beds", 5, 1150, true, "2 Ensuite Spa Baths", listOf("Infinity Plunge Pool", "Private Dining", "Kitchenette", "Parking"), "Free cancellation till 48h prior", 14999, 21000, 1)
            ),
            reviews = listOf(
                GuestReview("rev4", "Ananya & Dev", 5.0f, "Yesterday", "Honeymoon", "Waking up to the ocean breeze right off our private deck felt like a dream.", "Plunge Pool", 23)
            ),
            nearbyAttractions = listOf(
                NearbyAttraction("Morjim Beach", "150 m"),
                NearbyAttraction("Chapora Fort", "4.1 km"),
                NearbyAttraction("Vagator Hilltop", "5.3 km")
            ),
            isRecommended = true,
            isNearUser = false,
            isBestDeal = true,
            popularityScore = 96
        ),
        Hotel(
            id = "h4",
            name = "Oakwood Urban Boutique",
            city = "Bengaluru",
            area = "Indiranagar 100 Feet Rd",
            fullAddress = "42, 100 Feet Road, HAL 2nd Stage, Indiranagar, Bengaluru 560038",
            starRating = 3,
            guestRating = 4.4f,
            reviewCount = 1420,
            startingPrice = 1899,
            originalPrice = 2999,
            discountPercent = 37,
            category = HotelCategory.BUDGET,
            tags = listOf(HotelCategory.BUDGET, HotelCategory.COUPLE, HotelCategory.BUSINESS),
            amenities = listOf("Free Wi-Fi", "AC", "Smart TV", "24h Check-in", "Cafe", "Parking"),
            hasAc = true,
            hasFreeWifi = true,
            hasPool = false,
            hasParking = true,
            hasBreakfast = false,
            isCoupleFriendly = true,
            isFamilyFriendly = true,
            hasFreeCancellation = true,
            distanceFromCenter = "300 m from Indiranagar Metro",
            checkInTime = "12:00 PM",
            checkOutTime = "11:00 AM",
            description = "Warm oak-paneled boutique rooms in Bengaluru's liveliest dining neighborhood—thoughtfully priced with OYO-grade cleanliness and instant check-in.",
            highlights = listOf("Walkable to top cafes & breweries", "100% couple friendly", "Sanitized linen guarantee"),
            rules = listOf("Government ID mandatory", "Early check-in subject to availability"),
            cancellationPolicy = "Free cancellation until 6 hours before check-in.",
            contactPhone = "+91 80 4123 7788",
            contactEmail = "hello@oakwoodurban.in",
            mapXFraction = 0.72f,
            mapYFraction = 0.64f,
            galleryImages = listOf(imgUrban, imgSuite),
            rooms = listOf(
                RoomOption("r4_1", "Cozy Oak Standard", imgUrban, "1 Queen Bed", 2, 220, true, "Modern Attached Bath", listOf("Free Wi-Fi", "AC", "Study Desk"), "Free cancellation till 6h prior", 1899, 2999, 9),
                RoomOption("r4_2", "Oak Deluxe Balcony", imgSuite, "1 King Bed", 3, 290, true, "Glass Partition Bath", listOf("Balcony", "Coffee Maker", "Free Wi-Fi", "AC"), "Free cancellation till 6h prior", 2499, 3699, 4)
            ),
            reviews = listOf(
                GuestReview("rev5", "Pranav Joshi", 4.5f, "5 days ago", "Solo Stay", "Super clean, great warm lighting, and right next to Indiranagar Metro.", null, 7)
            ),
            nearbyAttractions = listOf(
                NearbyAttraction("Indiranagar Metro", "300 m"),
                NearbyAttraction("12th Main Cafes", "500 m"),
                NearbyAttraction("Cubbon Park", "5.8 km")
            ),
            isRecommended = false,
            isNearUser = true,
            isBestDeal = true,
            popularityScore = 91
        ),
        Hotel(
            id = "h5",
            name = "Heritage Courtyard Palace",
            city = "Jaipur",
            area = "C-Scheme, Jaipur",
            fullAddress = "18 Sardar Patel Marg, C-Scheme, Jaipur 302001",
            starRating = 5,
            guestRating = 4.7f,
            reviewCount = 930,
            startingPrice = 4799,
            originalPrice = 7499,
            discountPercent = 36,
            category = HotelCategory.FAMILY,
            tags = listOf(HotelCategory.FAMILY, HotelCategory.LUXURY, HotelCategory.RESORT),
            amenities = listOf("Swimming Pool", "Breakfast Included", "Free Wi-Fi", "Family Suites", "Parking", "AC", "Heritage Dining"),
            hasAc = true,
            hasFreeWifi = true,
            hasPool = true,
            hasParking = true,
            hasBreakfast = true,
            isCoupleFriendly = true,
            isFamilyFriendly = true,
            hasFreeCancellation = true,
            distanceFromCenter = "2.1 km from Hawa Mahal",
            checkInTime = "2:00 PM",
            checkOutTime = "11:00 AM",
            description = "Regal Rajasthani hospitality meets contemporary luxury with heated courtyard pools, kids' activity lawns, and spacious connecting family suites.",
            highlights = listOf("Kids stay & dine perks", "Evening folk music courtyard", "Heated outdoor pool"),
            rules = listOf("Valid ID required", "Family friendly property"),
            cancellationPolicy = "Free cancellation up to 24 hours before check-in.",
            contactPhone = "+91 141 510 9900",
            contactEmail = "desk@courtyardpalace.in",
            mapXFraction = 0.22f,
            mapYFraction = 0.70f,
            galleryImages = listOf(imgResort, imgSuite, imgVilla),
            rooms = listOf(
                RoomOption("r5_1", "Royal Heritage Double", imgSuite, "1 King Bed", 3, 390, true, "Marble Bath", listOf("Breakfast", "Pool Access", "Free Wi-Fi", "AC"), "Free cancellation 24h prior", 4799, 7499, 6),
                RoomOption("r5_2", "Maharaja Family Connecting", imgUrban, "2 Queen Beds", 5, 650, true, "2 Ensuite Baths", listOf("Connecting Rooms", "Kids Welcome Kit", "Breakfast", "Parking"), "Free cancellation 24h prior", 7499, 10999, 3)
            ),
            reviews = listOf(
                GuestReview("rev6", "Meera Nair", 4.8f, "1 week ago", "Family Vacation", "Our parents and kids loved the evening courtyard and huge connecting suite.", null, 15)
            ),
            nearbyAttractions = listOf(
                NearbyAttraction("Albert Hall Museum", "1.9 km"),
                NearbyAttraction("Hawa Mahal", "2.1 km"),
                NearbyAttraction("Johari Bazaar", "2.4 km")
            ),
            isRecommended = true,
            isNearUser = false,
            isBestDeal = true,
            popularityScore = 89
        ),
        Hotel(
            id = "h6",
            name = "Haven Loft Serviced Apartments",
            city = "Goa",
            area = "Assagao, North Goa",
            fullAddress = "Casa Verde Lane, Assagao, Goa 403507",
            starRating = 4,
            guestRating = 4.5f,
            reviewCount = 389,
            startingPrice = 2799,
            originalPrice = 3999,
            discountPercent = 30,
            category = HotelCategory.APARTMENT,
            tags = listOf(HotelCategory.APARTMENT, HotelCategory.FAMILY, HotelCategory.COUPLE, HotelCategory.BUDGET),
            amenities = listOf("Full Kitchen", "Free Wi-Fi", "Pool", "Parking", "AC", "Washer"),
            hasAc = true,
            hasFreeWifi = true,
            hasPool = true,
            hasParking = true,
            hasBreakfast = false,
            isCoupleFriendly = true,
            isFamilyFriendly = true,
            hasFreeCancellation = false,
            distanceFromCenter = "2.5 km from Vagator",
            checkInTime = "2:00 PM",
            checkOutTime = "11:00 AM",
            description = "Sun-drenched serviced apartments tucked in lush Assagao—ideal for long workations, families, and boutique café lovers.",
            highlights = listOf("Fully equipped kitchen & washer", "High-speed fiber Wi-Fi", "Quiet village lanes"),
            rules = listOf("Self check-in lockbox available", "Non-refundable on flash deals"),
            cancellationPolicy = "50% refund if cancelled 72 hours prior to check-in.",
            contactPhone = "+91 832 226 3344",
            contactEmail = "stay@havenlofts.in",
            mapXFraction = 0.78f,
            mapYFraction = 0.42f,
            galleryImages = listOf(imgUrban, imgVilla, imgSuite),
            rooms = listOf(
                RoomOption("r6_1", "Studio Sunlit Loft", imgUrban, "1 Queen Bed + Kitchen", 2, 420, true, "Modern Shower", listOf("Kitchenette", "Free Wi-Fi", "AC", "Balcony"), "50% refund till 72h prior", 2799, 3999, 5),
                RoomOption("r6_2", "2BHK Palm Residence", imgVilla, "2 Queen Beds + Living", 4, 860, true, "2 Full Bathrooms", listOf("Full Kitchen", "Washer", "Pool Access", "Parking"), "50% refund till 72h prior", 4999, 6999, 2)
            ),
            reviews = listOf(
                GuestReview("rev7", "Vikram Rao", 4.6f, "2 weeks ago", "Workation", "Worked comfortably for a week—fiber Wi-Fi never dropped and Assagao cafes are 2 mins away.", null, 9)
            ),
            nearbyAttractions = listOf(
                NearbyAttraction("Assagao Boutique Street", "350 m"),
                NearbyAttraction("Anjuna Flea Market", "3.2 km"),
                NearbyAttraction("Vagator Beach", "2.5 km")
            ),
            isRecommended = false,
            isNearUser = true,
            isBestDeal = false,
            popularityScore = 84
        )
    )

    val initialBookings: List<BookingRecord> = listOf(
        BookingRecord(
            bookingId = "STE-904218",
            hotelId = "h1",
            hotelName = "Azure Palms Grand Resort",
            hotelAddress = "Plot 14, Fort Aguada Road, Candolim, North Goa",
            hotelImage = imgResort,
            roomName = "Oceanfront Infinity Suite",
            mealPlan = MealPlan.BREAKFAST,
            checkInDate = "18 Jan 2027",
            checkOutDate = "20 Jan 2027",
            nights = 2,
            roomsCount = 1,
            adults = 2,
            children = 0,
            guestName = "Aarav Sharma",
            guestPhone = "+91 98765 43210",
            guestEmail = "aarav.sharma@blissstays.in",
            arrivalTime = "2:30 PM",
            specialRequests = "High floor room with sunset view",
            roomSubtotal = 17998,
            mealTotal = 998,
            taxes = 2279,
            discountAmount = 2500,
            loyaltyUsed = 0,
            finalPaid = 18775,
            paymentMethod = "Google Pay UPI",
            paymentStatus = "Paid",
            status = BookingStatus.UPCOMING,
            couponCode = "STAYFIRST",
            contactPhone = "+91 832 671 4400"
        ),
        BookingRecord(
            bookingId = "STE-781140",
            hotelId = "h2",
            hotelName = "Bliss Townhouse Skyline",
            hotelAddress = "G Block, Bandra Kurla Complex, Mumbai",
            hotelImage = imgSuite,
            roomName = "Townhouse Signature Queen",
            mealPlan = MealPlan.ROOM_ONLY,
            checkInDate = "05 Dec 2026",
            checkOutDate = "07 Dec 2026",
            nights = 2,
            roomsCount = 1,
            adults = 2,
            children = 0,
            guestName = "Aarav Sharma",
            guestPhone = "+91 98765 43210",
            guestEmail = "aarav.sharma@blissstays.in",
            arrivalTime = "1:00 PM",
            specialRequests = "Early check-in if possible",
            roomSubtotal = 6998,
            mealTotal = 0,
            taxes = 840,
            discountAmount = 1000,
            loyaltyUsed = 0,
            finalPaid = 6838,
            paymentMethod = "HDFC Credit Card",
            paymentStatus = "Paid",
            status = BookingStatus.COMPLETED,
            couponCode = "UPI1000",
            contactPhone = "+91 22 4098 2100"
        ),
        BookingRecord(
            bookingId = "STE-650932",
            hotelId = "h4",
            hotelName = "Oakwood Urban Boutique",
            hotelAddress = "42, 100 Feet Road, Indiranagar, Bengaluru",
            hotelImage = imgUrban,
            roomName = "Cozy Oak Standard",
            mealPlan = MealPlan.ROOM_ONLY,
            checkInDate = "12 Nov 2026",
            checkOutDate = "13 Nov 2026",
            nights = 1,
            roomsCount = 1,
            adults = 1,
            children = 0,
            guestName = "Aarav Sharma",
            guestPhone = "+91 98765 43210",
            guestEmail = "aarav.sharma@blissstays.in",
            arrivalTime = "4:00 PM",
            specialRequests = "Quiet room away from elevator",
            roomSubtotal = 1899,
            mealTotal = 0,
            taxes = 228,
            discountAmount = 0,
            loyaltyUsed = 0,
            finalPaid = 2127,
            paymentMethod = "PhonePe UPI",
            paymentStatus = "Refunded",
            status = BookingStatus.CANCELLED,
            contactPhone = "+91 80 4123 7788"
        )
    )

    val initialNotifications = listOf(
        AppNotification("n1", "Booking Confirmed: Azure Palms", "Your stay #STE-904218 in Candolim, Goa is confirmed for 18 Jan 2027.", "12m ago", NotificationCategory.BOOKING, true, "STE-904218"),
        AppNotification("n2", "Flash Deal: Up to 35% OFF Goa Resorts", "Book before midnight using code WEEKEND25 for extra savings.", "2h ago", NotificationCategory.OFFER, true),
        AppNotification("n3", "Payment Received ₹18,775", "UPI payment via Google Pay succeeded for booking STE-904218.", "5h ago", NotificationCategory.PAYMENT, false, "STE-904218"),
        AppNotification("n4", "Upcoming Check-in Reminder", "Complete express online check-in 24h before arrival at Azure Palms.", "1d ago", NotificationCategory.REMINDER, false, "STE-904218"),
        AppNotification("n5", "Unlock 500 Bonus Bliss Points", "Refer a friend with code AARAV500 and earn instant rewards.", "2d ago", NotificationCategory.PROMO, false),
        AppNotification("n6", "Refund Processed: STE-650932", "₹2,127 has been refunded to your PhonePe UPI account.", "5d ago", NotificationCategory.CANCELLATION, false, "STE-650932")
    )

    val faqs = listOf(
        "How do I cancel or modify my Bliss Stays booking?" to "Open My Bookings, select your upcoming reservation, and tap Modify Booking or Cancel Booking. Free cancellation properties refund 100% within the policy window.",
        "When will I receive my refund after cancellation?" to "Instant refunds via UPI and Wallets settle within 2–4 hours. Credit/Debit card and Net Banking refunds take 3–5 business days.",
        "Are Bliss Stays hotels Couple Friendly?" to "Hotels tagged 'Couple Friendly' welcome all adult couples with valid government photo IDs, including local IDs.",
        "How do I use Loyalty Points and Coupons together?" to "You can apply one promotional coupon code and also toggle Bliss Gold Loyalty Points on the Booking Details summary before payment.",
        "Is early check-in or late check-out available?" to "You can request early check-in in Special Requests on the Booking Details screen. Confirmation depends on hotel room availability."
    )

    val initialSupportTickets = listOf(
        SupportTicket("TCK-3410", "Request airport shuttle for Goa stay", "Booking Support", "Resolved", "2 days ago"),
        SupportTicket("TCK-3588", "GST invoice copy for Mumbai trip", "Payment Support", "In Progress", "4 hours ago")
    )
}
