package com.dash.dashboard.adapter.outbound.rest.openweather

import com.dash.dashboard.domain.model.weather.Forecast
import com.dash.dashboard.domain.model.weather.WeatherForecast

fun OpenWeatherForecastResponse.toDomain(): WeatherForecast =
    WeatherForecast(
        cod = this.cod,
        message = this.message,
        cnt = this.cnt,
        list = this.list.map(ForecastResponse::toDomain),
        city = this.city.toDomain()
    )

fun ForecastResponse.toDomain(): Forecast =
    Forecast(
        dt = this.dt,
        dtText = this.dtText,
        main = this.main.toDomain(),
        weather = this.weather.map(WeatherConditionResponse::toDomain),
        clouds = this.clouds.toDomain(),
        wind = this.wind.toDomain(),
        city = this.city.toDomain(),
        sys = this.sys.toDomain()
    )

fun ForecastResponse.ForecastDataMain.toDomain(): Forecast.ForecastDataMain =
    Forecast.ForecastDataMain(
        temp = this.temp,
        feelsLike = this.feelsLike,
        tempMin = this.tempMin,
        tempMax = this.tempMax,
        pressure = this.pressure,
        seaLevel = this.seaLevel,
        grndLevel = this.grndLevel,
        humidity = this.humidity,
        tempKf = this.tempKf
    )

fun ForecastResponse.ForecastDataClouds.toDomain(): Forecast.ForecastDataClouds =
    Forecast.ForecastDataClouds(all = this.all)

fun ForecastResponse.ForecastDataWind.toDomain(): Forecast.ForecastDataWind =
    Forecast.ForecastDataWind(
        speed = this.speed,
        deg = this.deg
    )

fun ForecastResponse.ForecastDataSys.toDomain(): Forecast.ForecastDataSys = Forecast.ForecastDataSys(pod = this.pod)
