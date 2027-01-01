package com.dash.dashboard.application.security

import com.dash.shared.application.security.SecurityConditions

/**
 * SpEL expressions for @PreAuthorize/@PostFilter. Ownership checks are implemented in
 * DashboardOwnershipSecurityService and WidgetDataOwnershipSecurityService.
 */
object DashboardSecurityConditions {
    private const val OWNERSHIP = "@dashboardOwnershipSecurityService"
    private const val DATA_OWNERSHIP = "@widgetDataOwnershipSecurityService"

    const val IS_USER_ADMIN = SecurityConditions.IS_USER_ADMIN

    // Tabs
    const val DOES_FILTERED_TAB_BELONG_TO_AUTHENTICATED_USER = "filterObject.userId == authentication.principal.id"
    const val DOES_TAB_BELONG_TO_AUTHENTICATED_USER = "$OWNERSHIP.isTabOwner(#tabId)"
    const val DO_TABS_BELONG_TO_AUTHENTICATED_USER = "$OWNERSHIP.areTabsOwned(#tabList)"
    const val CAN_DELETE_TAB = "$DOES_TAB_BELONG_TO_AUTHENTICATED_USER and $IS_USER_ADMIN"

    // Widgets
    const val DOES_WIDGET_BELONG_TO_AUTHENTICATED_USER = "$OWNERSHIP.isWidgetOwner(#widgetId)"
    const val DO_WIDGETS_BELONG_TO_AUTHENTICATED_USER = "$OWNERSHIP.areWidgetsOwned(#widgetList)"
    const val DOES_MINI_WIDGET_BELONG_TO_AUTHENTICATED_USER = "$OWNERSHIP.isMiniWidgetOwner(#widgetId)"
    const val CAN_DELETE_WIDGET = "$DOES_WIDGET_BELONG_TO_AUTHENTICATED_USER and $IS_USER_ADMIN"
    const val CAN_DELETE_MINI_WIDGET = "$DOES_MINI_WIDGET_BELONG_TO_AUTHENTICATED_USER and $IS_USER_ADMIN"

    // Incident widget
    const val DOES_INCIDENT_BELONG_TO_AUTHENTICATED_USER = "$DATA_OWNERSHIP.isIncidentOwner(#incidentId)"

    // Twitter widget
    const val DOES_FOLLOWED_USER_BELONG_TO_AUTHENTICATED_USER = "$DATA_OWNERSHIP.isFollowedUserOwner(#followedUserId)"

    // Workout widget
    const val DOES_WORKOUT_SESSION_BELONG_TO_AUTHENTICATED_USER =
        "$DATA_OWNERSHIP.isWorkoutSessionOwner(#workoutSessionId)"
    const val DOES_WORKOUT_EXERCISE_BELONG_TO_AUTHENTICATED_USER =
        "$DOES_WORKOUT_SESSION_BELONG_TO_AUTHENTICATED_USER and $DATA_OWNERSHIP.isWorkoutTypeOwner(#workoutTypeId)"
}
