package app.tailender.account

import kotlinx.coroutines.flow.StateFlow

interface AccountRepository {
    val signedInUserId: StateFlow<String?>
    /** Returns once a stored session has been loaded (or found missing). */
    suspend fun awaitLoaded()
    suspend fun sendEmailCode(email: String)
    suspend fun verifyEmailCode(email: String, code: String)
    suspend fun signInWithGoogleIdToken(idToken: String, rawNonce: String)
    suspend fun signOut()
    suspend fun myProfile(): Profile
    suspend fun updateProfile(p: Profile)
    suspend fun myBike(): Bike?
    suspend fun saveBike(b: Bike)
}
