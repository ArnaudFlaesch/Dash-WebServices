package com.dash.dashboard.adapter.outbound.persistence.tab

import com.dash.dashboard.domain.model.tab.Tab

fun TabEntity.toDomain(): Tab =
    Tab(
        id = id,
        label = label,
        tabOrder = tabOrder,
        userId = user.id
    )
