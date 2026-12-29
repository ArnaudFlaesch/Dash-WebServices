package com.dash.dashboard.application.security

import com.dash.dashboard.application.port.outbound.FollowedUserPersistencePort
import com.dash.dashboard.application.port.outbound.IncidentPersistencePort
import com.dash.dashboard.application.port.outbound.WorkoutPersistencePort
import com.dash.shared.application.port.outbound.CurrentUserPort
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

/**
 * Checks, from @PreAuthorize expressions, that the widget data (incidents, followed users, workouts) a request
 * targets belongs to the authenticated user.
 * A resource that doesn't exist is reported as not owned, so the request is denied instead of failing later.
 */
@Component
@Transactional(readOnly = true)
class WidgetDataOwnershipSecurityService(
    private val currentUserPort: CurrentUserPort,
    private val incidentPersistencePort: IncidentPersistencePort,
    private val followedUserPersistencePort: FollowedUserPersistencePort,
    private val workoutPersistencePort: WorkoutPersistencePort
) {
    fun isIncidentOwner(incidentId: Int): Boolean =
        incidentPersistencePort.isIncidentOwnedBy(incidentId, currentUserId())

    fun isFollowedUserOwner(followedUserId: Int): Boolean =
        followedUserPersistencePort.isFollowedUserOwnedBy(followedUserId, currentUserId())

    fun isWorkoutSessionOwner(workoutSessionId: Int): Boolean =
        workoutPersistencePort.isWorkoutSessionOwnedBy(workoutSessionId, currentUserId())

    fun isWorkoutTypeOwner(workoutTypeId: Int): Boolean =
        workoutPersistencePort.isWorkoutTypeOwnedBy(workoutTypeId, currentUserId())

    private fun currentUserId(): Int = currentUserPort.currentUserId()
}
