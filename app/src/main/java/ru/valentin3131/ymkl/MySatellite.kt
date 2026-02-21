package ru.valentin3131.ymkl

import uk.me.g4dpz.satellite.*
import java.util.Date
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.days
import com.yandex.mapkit.geometry.Point
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.seconds


class MySatellite {
    private val satellite: Satellite
    private val tleRawData: Array<String>
    private val tleData: TLE

    constructor(name: String, line1: String, line2: String) {
        tleRawData = arrayOf(name, line1, line2)
        tleData = TLE(tleRawData)
        satellite = SatelliteFactory.createSatellite(tleData)
    }

    fun getPointsSegments(from: Date, to: Date, s: Long): Array<Array<Point>> {
        val segments = mutableListOf<Array<Point>>()
        val segment = mutableListOf<Point>()
        var prevLongitude: Double? = null
        for (d in from.time..to.time step s) {
            val date = Date(d)
            satellite.calculateSatelliteVectors(date)
            val p = satellite.calculateSatelliteGroundTrack()
            val latDeg = Math.toDegrees(p.latitude)
            var lonDeg = Math.toDegrees(p.longitude)
            if (lonDeg > 180.0) {
                lonDeg -= 360.0
            } else if (lonDeg < -180.0) {
                lonDeg += 360.0
            }

            if ((prevLongitude != null) && (Math.abs(lonDeg - prevLongitude) > 180)) {
                segments.add(segment.toTypedArray())
                segment.clear()
            }

            prevLongitude = lonDeg
            segment.add(Point(latDeg, lonDeg))
        }

        if (segment.isNotEmpty())
            segments.add(segment.toTypedArray())

        return segments.toTypedArray()
    }

    fun getPointsSegments(duration: Duration): Array<Array<Point>> {
        val now = System.currentTimeMillis()
        return getPointsSegments(Date(now - duration.inWholeMilliseconds),
                                 Date(now), 10.seconds.inWholeMilliseconds)
    }

    fun getPointsSegments(): Array<Array<Point>> = getPointsSegments(10.minutes)

    fun getCurrentPoint(): Point {
        val now = System.currentTimeMillis()
        satellite.calculateSatelliteVectors(Date(now))
        val p = satellite.calculateSatelliteGroundTrack()
        return Point(Math.toDegrees(p.latitude), Math.toDegrees(p.longitude))
    }
}
