package com.dash.dashboard.adapter.outbound.rest.openweather

import com.dash.dashboard.domain.model.weather.CurrentWeather

fun OpenWeatherWeatherResponse.toDomain(): CurrentWeather =
    CurrentWeather(
        coord = this.coord.toDomain(),
        weather = this.weather.map(WeatherConditionResponse::toDomain),
        base = this.base,
        main = this.main.toDomain(),
        visibility = this.visibility,
        wind = this.wind.toDomain(),
        clouds = this.clouds.toDomain(),
        dt = this.dt,
        sys = this.sys.toDomain(),
        timezone = this.timezone,
        id = this.id,
        name = this.name,
        cod = this.cod
    )

fun OpenWeatherWeatherResponse.WeatherMain.toDomain(): CurrentWeather.WeatherMain =
    CurrentWeather.WeatherMain(
        temp = this.temp,
        feelsLike = this.feelsLike,
        tempMin = this.tempMin,
        tempMax = this.tempMax,
        pressure = this.pressure,
        humidity = this.humidity
    )

fun OpenWeatherWeatherResponse.WeatherWind.toDomain(): CurrentWeather.WeatherWind =
    CurrentWeather.WeatherWind(
        speed = this.speed,
        deg = this.deg,
        gust = this.gust
    )

fun OpenWeatherWeatherResponse.WeatherSys.toDomain(): CurrentWeather.WeatherSys =
    CurrentWeather.WeatherSys(
        id = this.id,
        type = this.type,
        country = this.country,
        sunrise = this.sunrise,
        sunset = this.sunset
    )

fun OpenWeatherWeatherResponse.WeatherCloud.toDomain(): CurrentWeather.WeatherCloud =
    CurrentWeather.WeatherCloud(all = this.all)
