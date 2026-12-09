package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.firebase.phoneE164ToDocKey
import com.example.data.model.AdminInvite
import com.example.data.model.AppLanguage
import com.example.data.model.BOOTSTRAPPED_ADMIN_EMAIL
import com.example.data.model.DeadDamageType
import com.example.data.model.ImagePreset
import com.example.data.model.InvoiceRecord
import com.example.data.model.ListingCategory
import com.example.data.model.ListingStatus
import com.example.data.model.MarketCountry
import com.example.data.model.MarketplaceOrder
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentMethod
import com.example.data.model.PaymentStatus
import com.example.data.model.PhoneCondition
import com.example.data.model.PhoneListing
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.model.WishlistItem
import com.example.data.model.calculateBillTotals
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class MarketplaceRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in before accessing Firestore.")

    fun isCurrentUserBootstrappedAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        return user.isEmailVerified && user.email == BOOTSTRAPPED_ADMIN_EMAIL
    }

    fun observeAdminDocExists(uid: String): Flow<Boolean> = flow {
        require(uid.isNotBlank()) { "UID must not be blank" }
        val path = "admins/$uid"
        emitAll(
            db.collection("admins").document(uid)
                .snapshots()
                .map { snapshot -> snapshot.exists() }
                .catch { error ->
                    val fsError = unwrapFirestoreException(error)
                    if (fsError == null && error is CancellationException) throw error
                    logIfActiveUser(uid, fsError ?: (error as? Exception), OperationType.GET, path)
                    emit(false)
                }
        )
    }

    /**
     * Checks if the signed-in user's verified phone number has been pre-authorized by an Admin
     * via /admin_invites/{phoneKey}. If valid and not yet claimed, creates /admins/{uid}.
     */
    suspend fun claimAdminInviteIfAuthorized(): Boolean {
        val user = auth.currentUser ?: return false
        val phone = user.phoneNumber ?: return false
        val phoneKey = phoneE164ToDocKey(phone)
        if (phoneKey.isBlank()) return false

        return try {
            val adminRef = db.collection("admins").document(user.uid)
            val existingAdmin = adminRef.get().await()
            if (existingAdmin.exists()) return true

            val inviteSnap = db.collection("admin_invites").document(phoneKey).get().await()
            if (inviteSnap.exists() && inviteSnap.getString("phoneNumber") == phone) {
                adminRef.set(
                    mapOf(
                        "phoneKey" to phoneKey,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                true
            } else {
                false
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            false
        }
    }

    fun observeAdminInvites(uid: String): Flow<List<AdminInvite>> = flow {
        require(uid.isNotBlank())
        val path = "admin_invites"
        emitAll(
            db.collection("admin_invites")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(AdminInvite::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsError = unwrapFirestoreException(error)
                    if (fsError == null && error is CancellationException) throw error
                    logIfActiveUser(uid, fsError ?: (error as? Exception), OperationType.LIST, path)
                    emit(emptyList())
                }
        )
    }

    suspend fun authorizeAdminByPhone(e164Phone: String, label: String?): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val phoneKey = phoneE164ToDocKey(e164Phone)
        val path = "admin_invites/$phoneKey"
        return try {
            require(phoneKey.length in 8..20) { "Enter a valid Bangladesh or India mobile number." }
            val cleanLabel = label?.trim()?.take(60)?.takeIf { it.isNotEmpty() }
            val payload = mutableMapOf<String, Any>(
                "phoneNumber" to e164Phone,
                "phoneKey" to phoneKey,
                "authorizedBy" to uid,
                "createdAt" to FieldValue.serverTimestamp()
            )
            if (cleanLabel != null) payload["label"] = cleanLabel
            db.collection("admin_invites").document(phoneKey).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun revokeAdminInvite(phoneKey: String): Result<Unit> {
        val path = "admin_invites/$phoneKey"
        return try {
            requireUserId()
            db.collection("admin_invites").document(phoneKey).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeUserProfile(uid: String): Flow<UserProfile?> = flow {
        require(uid.isNotBlank()) { "UID must not be blank" }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsError = unwrapFirestoreException(error)
                    if (fsError == null && error is CancellationException) throw error
                    logIfActiveUser(uid, fsError ?: (error as? Exception), OperationType.GET, path)
                    throw error
                }
        )
    }

    suspend fun createUserProfile(
        displayName: String,
        role: UserRole,
        country: MarketCountry,
        city: String,
        phoneNumber: String?,
        shopName: String?,
        preferredLanguage: AppLanguage = AppLanguage.BN
    ): Result<Unit> {
        val currentUser = auth.currentUser
        val uid = currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val cleanName = displayName.trim()
            val cleanCity = city.trim()
            val verifiedAuthPhone = currentUser.phoneNumber?.trim()?.takeIf { it.isNotEmpty() }
            val cleanPhone = verifiedAuthPhone ?: phoneNumber?.trim()?.takeIf { it.isNotEmpty() }
            val cleanShop = shopName?.trim()?.takeIf { it.isNotEmpty() }
            val cleanEmail = currentUser.email?.trim()?.takeIf { it.isNotEmpty() }

            require(cleanName.length in 1..60) { "Display name must be 1 to 60 characters." }
            require(cleanCity.length in 1..60) { "City must be 1 to 60 characters." }
            if (cleanPhone != null) require(cleanPhone.length <= 24) { "Phone number is too long." }
            if (cleanShop != null) require(cleanShop.length <= 60) { "Shop name must be 60 characters or less." }

            // Check & lock unique verified phone number in /phone_accounts/{phoneKey}
            val phoneKey = verifiedAuthPhone?.let { phoneE164ToDocKey(it) }?.takeIf { it.isNotBlank() }
            if (phoneKey != null) {
                val phoneRef = db.collection("phone_accounts").document(phoneKey)
                val phoneSnap = phoneRef.get().await()
                if (phoneSnap.exists()) {
                    val existingOwner = phoneSnap.getString("uid")
                    if (existingOwner != null && existingOwner != uid) {
                        return Result.failure(
                            IllegalStateException("This verified mobile number is already registered to another account.")
                        )
                    }
                } else {
                    phoneRef.set(
                        mapOf(
                            "uid" to uid,
                            "phoneNumber" to verifiedAuthPhone,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }

            // Ensure non-admins cannot publicly self-assign ADMIN role
            val isAuthorizedAdmin = isCurrentUserBootstrappedAdmin() || claimAdminInviteIfAuthorized()
            val effectiveRole = if (role == UserRole.ADMIN && !isAuthorizedAdmin) {
                UserRole.BUYER
            } else {
                role
            }

            val payload = mapOf(
                "userId" to uid,
                "displayName" to cleanName,
                "email" to cleanEmail,
                "phoneNumber" to cleanPhone,
                "role" to effectiveRole.name,
                "country" to country.code,
                "currency" to country.currency.code,
                "city" to cleanCity,
                "shopName" to cleanShop,
                "preferredLanguage" to preferredLanguage.code,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>

            db.collection("users").document(uid).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateUserProfile(
        displayName: String,
        country: MarketCountry,
        city: String,
        phoneNumber: String?,
        shopName: String?,
        preferredLanguage: AppLanguage? = null
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val cleanName = displayName.trim()
            val cleanCity = city.trim()
            val cleanPhone = phoneNumber?.trim()?.takeIf { it.isNotEmpty() }
            val cleanShop = shopName?.trim()?.takeIf { it.isNotEmpty() }

            require(cleanName.length in 1..60) { "Display name must be 1 to 60 characters." }
            require(cleanCity.length in 1..60) { "City must be 1 to 60 characters." }
            if (cleanPhone != null) require(cleanPhone.length <= 24) { "Phone number is too long." }
            if (cleanShop != null) require(cleanShop.length <= 60) { "Shop name must be 60 characters or less." }

            val updates = mutableMapOf<String, Any>(
                "displayName" to cleanName,
                "country" to country.code,
                "currency" to country.currency.code,
                "city" to cleanCity,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (cleanPhone != null) updates["phoneNumber"] = cleanPhone
            if (cleanShop != null) updates["shopName"] = cleanShop
            if (preferredLanguage != null) updates["preferredLanguage"] = preferredLanguage.code

            db.collection("users").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePreferredLanguage(language: AppLanguage): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.success(Unit)
        val path = "users/$uid"
        return try {
            db.collection("users").document(uid).update(
                mapOf(
                    "preferredLanguage" to language.code,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeApprovedListings(uid: String): Flow<List<PhoneListing>> = flow {
        require(uid.isNotBlank()) { "UID must not be blank" }
        val path = "listings?status=APPROVED"
        emitAll(
            db.collection("listings")
                .whereEqualTo("status", ListingStatus.APPROVED.name)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(PhoneListing::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsError = unwrapFirestoreException(error)
                    if (fsError == null && error is CancellationException) throw error
                    logIfActiveUser(uid, fsError ?: (error as? Exception), OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeSellerListings(sellerId: String): Flow<List<PhoneListing>> = flow {
        require(sellerId.isNotBlank()) { "Seller ID must not be blank" }
        val path = "listings?sellerId=$sellerId"
        emitAll(
            db.collection("listings")
                .whereEqualTo("sellerId", sellerId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(PhoneListing::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsError = unwrapFirestoreException(error)
                    if (fsError == null && error is CancellationException) throw error
                    logIfActiveUser(sellerId, fsError ?: (error as? Exception), OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeAllListingsForAdmin(uid: String): Flow<List<PhoneListing>> = flow {
        require(uid.isNotBlank()) { "UID must not be blank" }
        val path = "listings"
        emitAll(
            db.collection("listings")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(PhoneListing::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsError = unwrapFirestoreException(error)
                    if (fsError == null && error is CancellationException) throw error
                    logIfActiveUser(uid, fsError ?: (error as? Exception), OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeListingById(uid: String, listingId: String): Flow<PhoneListing?> = flow {
        require(uid.isNotBlank() && listingId.isNotBlank())
        val path = "listings/$listingId"
        emitAll(
            db.collection("listings").document(listingId)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(PhoneListing::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsError = unwrapFirestoreException(error)
                    if (fsError == null && error is CancellationException) throw error
                    logIfActiveUser(uid, fsError ?: (error as? Exception), OperationType.GET, path)
                    throw error
                }
        )
    }

    suspend fun submitListing(
        sellerName: String,
        brand: String,
        model: String,
        condition: PhoneCondition,
        listingCategory: ListingCategory,
        damageType: DeadDamageType?,
        imei: String?,
        country: MarketCountry,
        price: Long,
        purchasePrice: Long,
        discountAmount: Long,
        gstRatePct: Long,
        stockQty: Long,
        lowStockThreshold: Long,
        storageGb: Long,
        ramGb: Long,
        color: String,
        city: String,
        batteryHealthPct: Long?,
        warrantyMonths: Long,
        boxIncluded: Boolean,
        negotiable: Boolean,
        description: String,
        imagePreset: ImagePreset,
        photosBase64: List<String>
    ): Result<String> {
        var docPath = "listings"
        return try {
            val uid = requireUserId()
            val cleanPhotos = photosBase64.filter { it.isNotBlank() }.take(4)
            val cleanImei = imei?.trim()?.filter { it.isDigit() }?.takeIf { it.isNotEmpty() }

            validateListingInputs(
                sellerName, brand, model, listingCategory, damageType, cleanImei,
                price, purchasePrice, discountAmount, gstRatePct, stockQty,
                storageGb, ramGb, color, city, batteryHealthPct, warrantyMonths,
                description, cleanPhotos
            )

            val docRef = db.collection("listings").document()
            docPath = docRef.path

            val payload = mapOf(
                "sellerId" to uid,
                "sellerName" to sellerName.trim(),
                "brand" to brand.trim(),
                "model" to model.trim(),
                "condition" to condition.name,
                "listingCategory" to listingCategory.name,
                "damageType" to (if (listingCategory == ListingCategory.DEAD_PHONE) damageType?.name else null),
                "imei" to cleanImei,
                "country" to country.code,
                "currency" to country.currency.code,
                "price" to price,
                "purchasePrice" to purchasePrice.coerceIn(0L, 50_000_000L),
                "discountAmount" to discountAmount.coerceIn(0L, price),
                "gstRatePct" to gstRatePct.coerceIn(0L, 28L),
                "stockQty" to stockQty.coerceIn(0L, 10_000L),
                "lowStockThreshold" to lowStockThreshold.coerceIn(0L, 1_000L),
                "storageGb" to storageGb,
                "ramGb" to ramGb,
                "color" to color.trim(),
                "city" to city.trim(),
                "batteryHealthPct" to batteryHealthPct,
                "warrantyMonths" to warrantyMonths,
                "boxIncluded" to boxIncluded,
                "negotiable" to negotiable,
                "description" to description.trim(),
                "imagePreset" to imagePreset.name,
                "thumbnailBase64" to cleanPhotos.firstOrNull(),
                "photosBase64" to cleanPhotos.takeIf { it.isNotEmpty() },
                "status" to ListingStatus.PENDING.name,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>

            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateSellerListing(
        listingId: String,
        sellerName: String,
        brand: String,
        model: String,
        condition: PhoneCondition,
        listingCategory: ListingCategory,
        damageType: DeadDamageType?,
        imei: String?,
        country: MarketCountry,
        price: Long,
        purchasePrice: Long,
        discountAmount: Long,
        gstRatePct: Long,
        stockQty: Long,
        lowStockThreshold: Long,
        storageGb: Long,
        ramGb: Long,
        color: String,
        city: String,
        batteryHealthPct: Long?,
        warrantyMonths: Long,
        boxIncluded: Boolean,
        negotiable: Boolean,
        description: String,
        imagePreset: ImagePreset,
        photosBase64: List<String>
    ): Result<Unit> {
        val docPath = "listings/$listingId"
        return try {
            requireUserId()
            require(listingId.isNotBlank()) { "Listing ID cannot be blank" }
            val cleanPhotos = photosBase64.filter { it.isNotBlank() }.take(4)
            val cleanImei = imei?.trim()?.filter { it.isDigit() }?.takeIf { it.isNotEmpty() }

            validateListingInputs(
                sellerName, brand, model, listingCategory, damageType, cleanImei,
                price, purchasePrice, discountAmount, gstRatePct, stockQty,
                storageGb, ramGb, color, city, batteryHealthPct, warrantyMonths,
                description, cleanPhotos
            )

            val updates = mapOf(
                "brand" to brand.trim(),
                "model" to model.trim(),
                "condition" to condition.name,
                "listingCategory" to listingCategory.name,
                "damageType" to (if (listingCategory == ListingCategory.DEAD_PHONE) damageType?.name else null),
                "imei" to cleanImei,
                "country" to country.code,
                "currency" to country.currency.code,
                "price" to price,
                "purchasePrice" to purchasePrice.coerceIn(0L, 50_000_000L),
                "discountAmount" to discountAmount.coerceIn(0L, price),
                "gstRatePct" to gstRatePct.coerceIn(0L, 28L),
                "stockQty" to stockQty.coerceIn(0L, 10_000L),
                "lowStockThreshold" to lowStockThreshold.coerceIn(0L, 1_000L),
                "storageGb" to storageGb,
                "ramGb" to ramGb,
                "color" to color.trim(),
                "city" to city.trim(),
                "batteryHealthPct" to batteryHealthPct,
                "warrantyMonths" to warrantyMonths,
                "boxIncluded" to boxIncluded,
                "negotiable" to negotiable,
                "description" to description.trim(),
                "imagePreset" to imagePreset.name,
                "thumbnailBase64" to cleanPhotos.firstOrNull(),
                "photosBase64" to cleanPhotos.takeIf { it.isNotEmpty() },
                "status" to ListingStatus.PENDING.name,
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>

            db.collection("listings").document(listingId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateListingStockAndPricing(
        listingId: String,
        stockQty: Long,
        purchasePrice: Long,
        sellingPrice: Long,
        discountAmount: Long,
        gstRatePct: Long,
        lowStockThreshold: Long
    ): Result<Unit> {
        val docPath = "listings/$listingId"
        return try {
            requireUserId()
            require(listingId.isNotBlank()) { "Listing ID cannot be blank" }
            require(sellingPrice in 1L..50_000_000L) { "Selling price must be positive." }
            require(purchasePrice in 0L..50_000_000L) { "Purchase price must be 0 or more." }
            require(discountAmount in 0L..sellingPrice) { "Discount cannot exceed selling price." }
            require(gstRatePct in 0L..28L) { "GST must be between 0% and 28%." }
            require(stockQty in 0L..10_000L) { "Stock must be between 0 and 10,000." }
            require(lowStockThreshold in 0L..1_000L) { "Low stock threshold must be 0 to 1,000." }

            db.collection("listings").document(listingId).update(
                mapOf(
                    "stockQty" to stockQty,
                    "purchasePrice" to purchasePrice,
                    "price" to sellingPrice,
                    "discountAmount" to discountAmount,
                    "gstRatePct" to gstRatePct,
                    "lowStockThreshold" to lowStockThreshold,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveAdminInspectionAndPricing(
        listingId: String,
        physicalReceived: Boolean,
        ownershipVerified: Boolean,
        imeiVerified: Boolean,
        featured: Boolean,
        inspectionNotes: String?,
        geminiSuggestedPrice: Long?,
        geminiPriceNote: String?,
        chatgptSuggestedPrice: Long?,
        chatgptPriceNote: String?,
        finalApprovedPrice: Long,
        approve: Boolean,
        rejectionReason: String?
    ): Result<Unit> {
        val docPath = "listings/$listingId"
        return try {
            val adminUid = requireUserId()
            require(listingId.isNotBlank())
            require(finalApprovedPrice in 1L..50_000_000L) { "Approved price must be between 1 and 50,000,000." }
            val cleanNotes = inspectionNotes?.trim()?.take(500)?.takeIf { it.isNotEmpty() }
            val cleanReason = rejectionReason?.trim()?.take(300)?.takeIf { it.isNotEmpty() }
            if (!approve) {
                require(cleanReason != null) { "Please enter a rejection reason." }
            }

            val updates = mutableMapOf<String, Any>(
                "physicalReceived" to physicalReceived,
                "ownershipVerified" to ownershipVerified,
                "imeiVerified" to imeiVerified,
                "featured" to featured,
                "price" to finalApprovedPrice,
                "adminApprovedPrice" to finalApprovedPrice,
                "status" to if (approve) ListingStatus.APPROVED.name else ListingStatus.REJECTED.name,
                "reviewedBy" to adminUid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (cleanNotes != null) updates["inspectionNotes"] = cleanNotes
            if (geminiSuggestedPrice != null && geminiSuggestedPrice >= 0L) {
                updates["geminiSuggestedPrice"] = geminiSuggestedPrice
            }
            if (!geminiPriceNote.isNullOrBlank()) {
                updates["geminiPriceNote"] = geminiPriceNote.trim().take(500)
            }
            if (chatgptSuggestedPrice != null && chatgptSuggestedPrice >= 0L) {
                updates["chatgptSuggestedPrice"] = chatgptSuggestedPrice
            }
            if (!chatgptPriceNote.isNullOrBlank()) {
                updates["chatgptPriceNote"] = chatgptPriceNote.trim().take(500)
            }
            if (!approve && cleanReason != null) {
                updates["rejectionReason"] = cleanReason
            }

            db.collection("listings").document(listingId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun markListingSold(listingId: String): Result<Unit> {
        val docPath = "listings/$listingId"
        return try {
            requireUserId()
            require(listingId.isNotBlank())
            db.collection("listings").document(listingId).update(
                mapOf(
                    "status" to ListingStatus.SOLD.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteListing(listingId: String): Result<Unit> {
        val docPath = "listings/$listingId"
        return try {
            requireUserId()
            require(listingId.isNotBlank())
            db.collection("listings").document(listingId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun reviewListing(
        listingId: String,
        approve: Boolean,
        rejectionReason: String?
    ): Result<Unit> {
        val docPath = "listings/$listingId"
        return try {
            val adminUid = requireUserId()
            require(listingId.isNotBlank())
            val cleanReason = rejectionReason?.trim()?.takeIf { it.isNotEmpty() }
            if (!approve) {
                require(cleanReason != null && cleanReason.length in 1..300) {
                    "Please enter a rejection reason (1-300 chars)."
                }
            }
            val updates = mutableMapOf<String, Any>(
                "status" to if (approve) ListingStatus.APPROVED.name else ListingStatus.REJECTED.name,
                "reviewedBy" to adminUid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!approve && cleanReason != null) {
                updates["rejectionReason"] = cleanReason
            }
            db.collection("listings").document(listingId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observeWishlist(uid: String): Flow<List<WishlistItem>> = flow {
        require(uid.isNotBlank())
        val path = "users/$uid/wishlist"
        emitAll(
            db.collection("users").document(uid).collection("wishlist")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(WishlistItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsError = unwrapFirestoreException(error)
                    if (fsError == null && error is CancellationException) throw error
                    logIfActiveUser(uid, fsError ?: (error as? Exception), OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun toggleWishlist(listing: PhoneListing, currentlySaved: Boolean): Result<Boolean> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docPath = "users/$uid/wishlist/${listing.id}"
        return try {
            require(listing.id.isNotBlank())
            val ref = db.collection("users").document(uid).collection("wishlist").document(listing.id)
            if (currentlySaved) {
                ref.delete().await()
                Result.success(false)
            } else {
                val payload = mapOf(
                    "listingId" to listing.id,
                    "brand" to listing.brand,
                    "model" to listing.model,
                    "price" to listing.displayPrice,
                    "currency" to listing.currency,
                    "country" to listing.country,
                    "condition" to listing.condition,
                    "listingCategory" to listing.listingCategory,
                    "imagePreset" to listing.imagePreset,
                    "thumbnailBase64" to listing.primaryThumbnail,
                    "createdAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null } as Map<String, Any>
                ref.set(payload).await()
                Result.success(true)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observeBuyerOrders(buyerId: String): Flow<List<MarketplaceOrder>> = flow {
        require(buyerId.isNotBlank())
        val path = "orders?buyerId=$buyerId"
        emitAll(
            db.collection("orders")
                .whereEqualTo("buyerId", buyerId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(MarketplaceOrder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsError = unwrapFirestoreException(error)
                    if (fsError == null && error is CancellationException) throw error
                    logIfActiveUser(buyerId, fsError ?: (error as? Exception), OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeSellerOrders(sellerId: String): Flow<List<MarketplaceOrder>> = flow {
        require(sellerId.isNotBlank())
        val path = "orders?sellerId=$sellerId"
        emitAll(
            db.collection("orders")
                .whereEqualTo("sellerId", sellerId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(MarketplaceOrder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsError = unwrapFirestoreException(error)
                    if (fsError == null && error is CancellationException) throw error
                    logIfActiveUser(sellerId, fsError ?: (error as? Exception), OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeAllOrdersForAdmin(uid: String): Flow<List<MarketplaceOrder>> = flow {
        require(uid.isNotBlank())
        val path = "orders"
        emitAll(
            db.collection("orders")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(MarketplaceOrder::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsError = unwrapFirestoreException(error)
                    if (fsError == null && error is CancellationException) throw error
                    logIfActiveUser(uid, fsError ?: (error as? Exception), OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun placeOrder(
        listing: PhoneListing,
        buyerName: String,
        deliveryCity: String,
        deliveryAddress: String,
        contactPhone: String,
        quantity: Long,
        discountAmount: Long,
        gstRatePct: Long,
        paymentMethod: PaymentMethod,
        paymentReference: String?,
        buyerNote: String?
    ): Result<String> {
        var docPath = "orders"
        return try {
            val uid = requireUserId()
            require(listing.id.isNotBlank()) { "Invalid listing." }
            require(listing.parsedStatus == ListingStatus.APPROVED) { "Only approved phones can be ordered." }
            require(!listing.isOutOfStock) { "This phone is currently out of stock." }
            val cleanBuyerName = buyerName.trim()
            val cleanCity = deliveryCity.trim()
            val cleanAddress = deliveryAddress.trim()
            val cleanPhone = contactPhone.trim()
            val cleanNote = buyerNote?.trim()?.takeIf { it.isNotEmpty() }
            val cleanRef = paymentReference?.trim()?.takeIf { it.isNotEmpty() }

            require(cleanBuyerName.length in 1..60) { "Buyer name must be 1 to 60 characters." }
            require(cleanCity.length in 1..60) { "Delivery city is required." }
            require(cleanAddress.length in 3..200) { "Full delivery address is required." }
            require(cleanPhone.length in 6..24) { "Enter a valid phone number (6-24 chars)." }
            val maxQty = listing.stockQty.coerceIn(1L, 100L)
            require(quantity in 1L..maxQty) { "Quantity exceeds available stock ($maxQty)." }
            if (paymentMethod != PaymentMethod.COD) {
                require(cleanRef != null && cleanRef.length in 4..80) { "Enter valid payment reference." }
            }
            if (cleanNote != null) require(cleanNote.length <= 300) { "Note must be 300 characters or less." }

            val bill = calculateBillTotals(
                unitPrice = listing.displayPrice,
                quantity = quantity,
                discountAmount = discountAmount,
                gstRatePct = gstRatePct
            )
            val safeOrderPrice = bill.finalTotal.coerceIn(1L, 50_000_000L)

            val paymentStatus = if (paymentMethod == PaymentMethod.COD) {
                PaymentStatus.PENDING
            } else {
                PaymentStatus.PAID
            }

            val docRef = db.collection("orders").document()
            docPath = docRef.path
            val invoiceNumber = "MB-${System.currentTimeMillis().toString().takeLast(6)}-${docRef.id.take(4).uppercase()}"

            val payload = mapOf(
                "listingId" to listing.id,
                "listingTitle" to listing.fullTitle.take(120),
                "listingCategory" to listing.listingCategory,
                "buyerId" to uid,
                "buyerName" to cleanBuyerName,
                "sellerId" to listing.sellerId,
                "sellerName" to listing.sellerName.take(60),
                "price" to safeOrderPrice,
                "quantity" to bill.quantity,
                "unitPrice" to bill.unitPrice,
                "discountAmount" to bill.discountAmount,
                "gstRatePct" to bill.gstRatePct,
                "gstAmount" to bill.gstAmount,
                "finalTotal" to bill.finalTotal,
                "invoiceNumber" to invoiceNumber,
                "currency" to listing.currency,
                "country" to listing.country,
                "deliveryCity" to cleanCity,
                "deliveryAddress" to cleanAddress,
                "contactPhone" to cleanPhone,
                "buyerNote" to cleanNote,
                "paymentMethod" to paymentMethod.name,
                "paymentStatus" to paymentStatus.name,
                "paymentReference" to cleanRef,
                "status" to OrderStatus.REQUESTED.name,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>

            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    fun observeUserInvoices(uid: String): Flow<List<InvoiceRecord>> = flow {
        require(uid.isNotBlank())
        val issuerFlow = db.collection("invoices")
            .whereEqualTo("issuerId", uid)
            .snapshots()
            .map { it.toObjects(InvoiceRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
        val buyerFlow = db.collection("invoices")
            .whereEqualTo("buyerId", uid)
            .snapshots()
            .map { it.toObjects(InvoiceRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }

        emitAll(
            combine(issuerFlow, buyerFlow) { issued, bought ->
                (issued + bought)
                    .distinctBy { it.id }
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }.catch { error ->
                val fsError = unwrapFirestoreException(error)
                if (fsError == null && error is CancellationException) throw error
                logIfActiveUser(uid, fsError ?: (error as? Exception), OperationType.LIST, "invoices")
                throw error
            }
        )
    }

    fun observeAllInvoicesForAdmin(uid: String): Flow<List<InvoiceRecord>> = flow {
        require(uid.isNotBlank())
        emitAll(
            db.collection("invoices")
                .snapshots()
                .map { snap ->
                    snap.toObjects(InvoiceRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsError = unwrapFirestoreException(error)
                    if (fsError == null && error is CancellationException) throw error
                    logIfActiveUser(uid, fsError ?: (error as? Exception), OperationType.LIST, "invoices")
                    throw error
                }
        )
    }

    suspend fun createInvoiceAndAdjustStock(
        issuerName: String,
        shopName: String?,
        listing: PhoneListing?,
        brand: String,
        model: String,
        imei: String?,
        customerName: String,
        customerPhone: String,
        customerAddress: String?,
        country: MarketCountry,
        quantity: Long,
        purchasePrice: Long,
        unitPrice: Long,
        discountAmount: Long,
        gstRatePct: Long,
        paymentMethod: PaymentMethod,
        paymentStatus: PaymentStatus,
        paymentReference: String?,
        notes: String?,
        orderId: String? = null,
        buyerId: String? = null
    ): Result<InvoiceRecord> {
        var docPath = "invoices"
        return try {
            val uid = requireUserId()
            val cleanIssuer = issuerName.trim().take(80)
            val cleanShop = shopName?.trim()?.take(80)?.takeIf { it.isNotEmpty() }
            val cleanBrand = brand.trim()
            val cleanModel = model.trim()
            val cleanImei = imei?.trim()?.filter { it.isDigit() }?.take(20)?.takeIf { it.isNotEmpty() }
            val cleanCustomerName = customerName.trim()
            val cleanCustomerPhone = customerPhone.trim()
            val cleanCustomerAddr = customerAddress?.trim()?.take(200)?.takeIf { it.isNotEmpty() }
            val cleanRef = paymentReference?.trim()?.take(80)?.takeIf { it.isNotEmpty() }
            val cleanNotes = notes?.trim()?.take(300)?.takeIf { it.isNotEmpty() }

            require(cleanIssuer.isNotEmpty()) { "Issuer name is required." }
            require(cleanBrand.length in 1..40) { "Brand must be 1 to 40 characters." }
            require(cleanModel.length in 1..80) { "Phone model must be 1 to 80 characters." }
            require(cleanCustomerName.length in 1..60) { "Customer name must be 1 to 60 characters." }
            require(cleanCustomerPhone.length in 6..24) { "Customer phone must be 6 to 24 characters." }
            require(quantity in 1L..100L) { "Quantity must be between 1 and 100." }
            require(unitPrice in 1L..50_000_000L) { "Selling price must be positive." }
            require(purchasePrice in 0L..50_000_000L) { "Purchase price cannot be negative." }

            val bill = calculateBillTotals(
                unitPrice = unitPrice,
                quantity = quantity,
                discountAmount = discountAmount,
                gstRatePct = gstRatePct
            )

            val docRef = db.collection("invoices").document()
            docPath = docRef.path
            val invoiceNumber = "INV-${System.currentTimeMillis().toString().takeLast(6)}-${docRef.id.take(4).uppercase()}"

            val payload = mapOf(
                "invoiceNumber" to invoiceNumber,
                "issuerId" to uid,
                "issuerName" to cleanIssuer,
                "shopName" to cleanShop,
                "orderId" to orderId?.take(128),
                "listingId" to listing?.id?.take(128),
                "buyerId" to buyerId?.take(128),
                "brand" to cleanBrand,
                "model" to cleanModel,
                "imei" to cleanImei,
                "customerName" to cleanCustomerName,
                "customerPhone" to cleanCustomerPhone,
                "customerAddress" to cleanCustomerAddr,
                "country" to country.code,
                "currency" to country.currency.code,
                "quantity" to bill.quantity,
                "purchasePrice" to purchasePrice,
                "unitPrice" to bill.unitPrice,
                "subtotal" to bill.subtotal,
                "discountAmount" to bill.discountAmount,
                "gstRatePct" to bill.gstRatePct,
                "gstAmount" to bill.gstAmount,
                "finalTotal" to bill.finalTotal,
                "paymentMethod" to paymentMethod.name,
                "paymentStatus" to paymentStatus.name,
                "paymentReference" to cleanRef,
                "notes" to cleanNotes,
                "createdAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>

            docRef.set(payload).await()

            // Auto-deduct inventory stock when issuer owns the linked listing
            if (listing != null && listing.id.isNotBlank() &&
                listing.sellerId == uid &&
                listing.parsedStatus == ListingStatus.APPROVED
            ) {
                val nextStock = (listing.stockQty - bill.quantity).coerceAtLeast(0L)
                db.collection("listings").document(listing.id).update(
                    mapOf(
                        "stockQty" to nextStock,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            Result.success(
                InvoiceRecord(
                    id = docRef.id,
                    invoiceNumber = invoiceNumber,
                    issuerId = uid,
                    issuerName = cleanIssuer,
                    shopName = cleanShop,
                    orderId = orderId,
                    listingId = listing?.id,
                    buyerId = buyerId,
                    brand = cleanBrand,
                    model = cleanModel,
                    imei = cleanImei,
                    customerName = cleanCustomerName,
                    customerPhone = cleanCustomerPhone,
                    customerAddress = cleanCustomerAddr,
                    country = country.code,
                    currency = country.currency.code,
                    quantity = bill.quantity,
                    purchasePrice = purchasePrice,
                    unitPrice = bill.unitPrice,
                    subtotal = bill.subtotal,
                    discountAmount = bill.discountAmount,
                    gstRatePct = bill.gstRatePct,
                    gstAmount = bill.gstAmount,
                    finalTotal = bill.finalTotal,
                    paymentMethod = paymentMethod.name,
                    paymentStatus = paymentStatus.name,
                    paymentReference = cleanRef,
                    notes = cleanNotes
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteInvoice(invoiceId: String): Result<Unit> {
        val docPath = "invoices/$invoiceId"
        return try {
            requireUserId()
            require(invoiceId.isNotBlank())
            db.collection("invoices").document(invoiceId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateOrderStatus(
        orderId: String,
        newStatus: OrderStatus,
        trackingNote: String? = null
    ): Result<Unit> {
        val docPath = "orders/$orderId"
        return try {
            requireUserId()
            require(orderId.isNotBlank())
            val updates = mutableMapOf<String, Any>(
                "status" to newStatus.name,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val cleanTracking = trackingNote?.trim()?.take(200)?.takeIf { it.isNotEmpty() }
            if (cleanTracking != null) {
                updates["trackingNote"] = cleanTracking
            }
            db.collection("orders").document(orderId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun requestOrderReturn(orderId: String, reason: String): Result<Unit> {
        val docPath = "orders/$orderId"
        return try {
            requireUserId()
            require(orderId.isNotBlank())
            val cleanReason = reason.trim()
            require(cleanReason.length in 3..300) { "Return reason must be 3 to 300 characters." }
            db.collection("orders").document(orderId).update(
                mapOf(
                    "status" to OrderStatus.RETURN_REQUESTED.name,
                    "returnReason" to cleanReason,
                    "paymentStatus" to PaymentStatus.REFUND_PENDING.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun issueOrderRefund(
        orderId: String,
        refundAmount: Long,
        refundNote: String
    ): Result<Unit> {
        val docPath = "orders/$orderId"
        return try {
            requireUserId()
            require(orderId.isNotBlank())
            require(refundAmount in 1L..50_000_000L) { "Invalid refund amount." }
            val cleanNote = refundNote.trim()
            require(cleanNote.length in 2..300) { "Refund reference note is required." }

            db.collection("orders").document(orderId).update(
                mapOf(
                    "status" to OrderStatus.REFUNDED.name,
                    "paymentStatus" to PaymentStatus.REFUNDED.name,
                    "refundAmount" to refundAmount,
                    "refundNote" to cleanNote,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    private fun validateListingInputs(
        sellerName: String,
        brand: String,
        model: String,
        listingCategory: ListingCategory,
        damageType: DeadDamageType?,
        imei: String?,
        price: Long,
        purchasePrice: Long,
        discountAmount: Long,
        gstRatePct: Long,
        stockQty: Long,
        storageGb: Long,
        ramGb: Long,
        color: String,
        city: String,
        batteryHealthPct: Long?,
        warrantyMonths: Long,
        description: String,
        photosBase64: List<String>
    ) {
        require(sellerName.trim().length in 1..60) { "Seller name must be 1 to 60 characters." }
        require(brand.trim().length in 1..40) { "Brand must be 1 to 40 characters." }
        require(model.trim().length in 1..80) { "Model must be 1 to 80 characters." }
        require(price in 1L..50_000_000L) { "Price must be between 1 and 50,000,000." }
        require(purchasePrice in 0L..50_000_000L) { "Purchase price must be 0 or more." }
        require(discountAmount in 0L..price) { "Discount cannot exceed selling price." }
        require(gstRatePct in 0L..28L) { "GST rate must be 0% to 28%." }
        require(stockQty in 0L..10_000L) { "Stock quantity must be 0 to 10,000." }
        require(storageGb in 16L..2048L) { "Storage must be between 16 GB and 2048 GB." }
        require(ramGb in 1L..64L) { "RAM must be between 1 GB and 64 GB." }
        require(color.trim().length in 1..40) { "Color must be 1 to 40 characters." }
        require(city.trim().length in 1..60) { "City must be 1 to 60 characters." }
        if (batteryHealthPct != null) {
            require(batteryHealthPct in 1L..100L) { "Battery health must be 1% to 100%." }
        }
        require(warrantyMonths in 0L..60L) { "Warranty must be 0 to 60 months." }
        require(description.trim().length in 10..1000) { "Description must be 10 to 1000 characters." }
        if (listingCategory == ListingCategory.DEAD_PHONE) {
            require(damageType != null) { "Select a dead phone damage type." }
            require(imei != null && imei.length in 8..20) { "Valid 8-20 digit IMEI is required." }
            require(photosBase64.isNotEmpty()) { "At least 1 device photo is required for Dead Phone inspection." }
        }
        if (imei != null) {
            require(imei.length in 8..20) { "IMEI must be 8 to 20 digits." }
        }
        require(photosBase64.size <= 4) { "Up to 4 photos allowed." }
        photosBase64.forEach { encoded ->
            require(encoded.length <= 45_000) { "Selected image is too large; please pick another photo." }
        }
    }

    private fun unwrapFirestoreException(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()

    private fun logIfActiveUser(
        uid: String,
        exception: Exception?,
        operationType: OperationType,
        path: String
    ) {
        if (exception != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exception, operationType, path)
        }
    }
}
