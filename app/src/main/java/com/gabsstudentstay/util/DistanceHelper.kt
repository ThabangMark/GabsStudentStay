
package com.gabsstudentstay.util

import android.location.Location
import kotlin.math.roundToInt

object DistanceHelper {

    /** Returns distance in km from BAC to a room */
    fun distanceFromBac(roomLat: Double, roomLng: Double): Float {
        val results = FloatArray(1)
        Location.distanceBetween(
            Constants.BAC_LAT, Constants.BAC_LNG,
            roomLat, roomLng,
            results
        )
        return (results[0] / 100f).roundToInt() / 10f
    }

    fun formatDistance(km: Float): String {
        return if (km < 1f) "${(km * 1000).roundToInt()}m"
        else "${km}km"
    }
}
