package com.example.drioddesk.data.remote.firebase.models

data class FeatureModel(
    var id: String = "",
    var title: String = "",
    var description: String = "",
    var category: String = "",
    var status: String = "testing", // testing/approved/rejected/implemented
    var submittedBy: String = "",
    var submittedByName: String = "",
    var submittedAt: Long = System.currentTimeMillis(),
    var implementedIn: String? = null,
    var upvotes: Int = 0,
    var downvotes: Int = 0,
    var totalScore: Int = 0,
    var testingStartDate: Long? = null,
    var testingEndDate: Long? = null,
    var minVotesRequired: Int = 0,
    var requiredPermissions: List<String> = emptyList(),
    var estimatedImpact: String = "",
    var complexity: String = "",
    var tags: List<String> = emptyList(),
    var screenshots: List<String> = emptyList(),
    var demoApkUrl: String? = null
)

data class VoteModel(
    var id: String = "",
    var userId: String = "",
    var featureId: String = "",
    var voteType: String = "up", // up/down
    var votedAt: Long = System.currentTimeMillis(),
    var comment: String? = null,
    var androidVersion: String = "",
    var appVersion: String = ""
)

data class CommentModel(
    var id: String = "",
    var featureId: String = "",
    var userId: String = "",
    var userName: String = "",
    var userPhoto: String? = null,
    var text: String = "",
    var createdAt: Long = System.currentTimeMillis(),
    var updatedAt: Long = System.currentTimeMillis(),
    var isEdited: Boolean = false,
    var likes: Int = 0,
    var likedBy: List<String> = emptyList(),
    var parentCommentId: String? = null
)

data class FeatureVersionModel(
    var id: String = "",
    var featureId: String = "",
    var variantName: String = "",
    var description: String = "",
    var config: String = "", // JSON string
    var assignedUsers: List<String> = emptyList(),
    var adoptionRate: Double = 0.0,
    var satisfactionScore: Double = 0.0,
    var crashRate: Double = 0.0,
    var isActive: Boolean = true,
    var createdAt: Long = System.currentTimeMillis()
)

data class PetShowcaseModel(
    var id: String = "",
    var userId: String = "",
    var userName: String = "",
    var petName: String = "",
    var color: String = "green",
    var optimizationScore: Int = 0,
    var securityScore: Int = 0,
    var activityLevel: Int = 0,
    var imageUrl: String? = null,
    var likes: Int = 0,
    var likedBy: List<String> = emptyList(),
    var createdAt: Long = System.currentTimeMillis(),
    var description: String = ""
)

data class LeaderboardModel(
    var id: String = "",
    var userId: String = "",
    var displayName: String = "",
    var photoUrl: String? = null,
    var score: Int = 0,
    var rank: Int = 0,
    var category: String = "overall", // optimization/security/community/overall
    var period: String = "all-time", // weekly/monthly/all-time
    var lastUpdated: Long = System.currentTimeMillis()
)

data class AchievementModel(
    var id: String = "",
    var userId: String = "",
    var achievementType: String = "",
    var title: String = "",
    var description: String = "",
    var iconUrl: String? = null,
    var points: Int = 0,
    var rarity: String = "common", // common/rare/epic/legendary
    var unlockedAt: Long = System.currentTimeMillis()
)
