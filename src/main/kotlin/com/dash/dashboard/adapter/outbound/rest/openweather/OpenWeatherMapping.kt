package com.dash.dashboard.adapter.outbound.rest.openweather

import com.dash.dashboard.domain.model.weather.City
import com.dash.dashboard.domain.model.weather.LatLng
import com.dash.dashboard.domain.model.weather.WeatherCondition

fun CityResponse.toDomain(): City =
    City(
        id = this.id,
        name = this.name,
        coord = this.coord.toDomain(),
        country = this.country,
        population = this.population,
        timezone = this.timezone,
        sunrise = this.sunrise,
        sunset = this.sunset
    )

fun LatLngResponse.toDomain(): LatLng = LatLng(lat = this.lat, lon = this.lon)

fun WeatherConditionResponse.toDomain(): WeatherCondition =
    WeatherCondition(
        id = this.id,
        main = this.main,
        description = this.description,
        icon = this.icon
    )
