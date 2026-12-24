package com.asemlab.quakes.ui.models

import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.clustering.ClusterItem


data class MarkerItem(
    val lat: Double,
    val lng: Double,
    override val title: String?,
    override val snippet: String?,
    override val zIndex: Float? = 0f
) : ClusterItem {

    override val position: LatLng = LatLng(lat, lng)

}

